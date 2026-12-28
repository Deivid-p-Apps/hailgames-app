import { Ionicons } from '@expo/vector-icons';
import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';
import { Animated, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { durations, easing, useReducedMotion } from '../lib/motion';
import { colors, elevation, radius, space, touch, type } from '../theme';

/**
 * Toast/snackbar leve (DESIGN.md §7): confirmações curtas, um por vez,
 * 2400ms, translateY+fade (reduced-motion → só fade), liveRegion polite.
 * Sem dependência nova — Animated nativo. O consumo (Ajustes/detalhes)
 * entra nos lotes 2–4; o provider já está pronto para envolver o app.
 */

export type ToastTone = 'success' | 'warning' | 'danger';

const TOAST_MS = 2400;

const TOAST_ICONS: Record<ToastTone, keyof typeof Ionicons.glyphMap> = {
  success: 'checkmark-circle-outline',
  warning: 'alert-circle-outline',
  danger: 'close-circle-outline',
};

export interface ToastApi {
  /** Mostra um toast (um por vez); uma chamada nova substitui o anterior. */
  show: (message: string, tone?: ToastTone) => void;
}

const ToastCtx = createContext<ToastApi>({ show: () => undefined });

export function useToast(): ToastApi {
  return useContext(ToastCtx);
}

interface ToastData {
  message: string;
  tone: ToastTone;
  id: number;
}

export function ToastProvider({ children }: { children: React.ReactNode }) {
  const [toast, setToast] = useState<ToastData | null>(null);
  const anim = useRef(new Animated.Value(0)).current;
  const timer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const hiding = useRef(false);
  const reduced = useReducedMotion();
  const insets = useSafeAreaInsets();

  const hide = useCallback(() => {
    if (hiding.current) return;
    hiding.current = true;
    Animated.timing(anim, {
      toValue: 0,
      duration: reduced ? durations.fast : durations.base,
      easing: easing.exit,
      useNativeDriver: true,
    }).start(({ finished }) => {
      hiding.current = false;
      if (finished) setToast(null);
    });
  }, [anim, reduced]);

  const show = useCallback(
    (message: string, tone: ToastTone = 'success') => {
      if (timer.current) clearTimeout(timer.current);
      hiding.current = false;
      anim.stopAnimation();
      anim.setValue(0);
      setToast({ message, tone, id: Date.now() });
    },
    [anim],
  );

  useEffect(() => {
    if (!toast) return;
    anim.setValue(0);
    Animated.timing(anim, {
      toValue: 1,
      duration: reduced ? durations.fast : durations.base,
      easing: easing.enter,
      useNativeDriver: true,
    }).start();
    timer.current = setTimeout(hide, TOAST_MS);
    return () => {
      if (timer.current) {
        clearTimeout(timer.current);
        timer.current = null;
      }
    };
  }, [toast, anim, reduced, hide]);

  const api = useMemo<ToastApi>(() => ({ show }), [show]);

  return (
    <ToastCtx.Provider value={api}>
      {children}
      {toast ? (
        <View
          pointerEvents="none"
          style={[styles.toastLayer, { bottom: 64 + Math.max(insets.bottom, 8) + space.md }]}
        >
          <Animated.View
            key={toast.id}
            accessibilityRole="alert"
            accessibilityLiveRegion="polite"
            style={[
              styles.toast,
              reduced
                ? { opacity: anim }
                : {
                    opacity: anim,
                    transform: [
                      { translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [16, 0] }) },
                    ],
                  },
            ]}
          >
            <Ionicons name={TOAST_ICONS[toast.tone]} size={20} color={colors[toast.tone]} />
            <Text style={styles.toastText}>{toast.message}</Text>
          </Animated.View>
        </View>
      ) : null}
    </ToastCtx.Provider>
  );
}

const styles = StyleSheet.create({
  toastLayer: {
    position: 'absolute',
    left: 0,
    right: 0,
    alignItems: 'center',
    zIndex: 50,
  },
  toast: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: touch.gap,
    maxWidth: '92%',
    backgroundColor: colors.surface2,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    borderRadius: radius.md,
    paddingHorizontal: space.sm,
    paddingVertical: space['2xs'],
    minHeight: touch.min,
    elevation: elevation.raised,
  },
  toastText: {
    flex: 1,
    color: colors.text,
    fontSize: type.label.fontSize,
    lineHeight: type.label.lineHeight,
    fontWeight: type.label.fontWeight,
  },
});
