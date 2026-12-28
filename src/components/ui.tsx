import { Ionicons } from '@expo/vector-icons';
import { Image } from 'expo-image';
import { LinearGradient } from 'expo-linear-gradient';
import React, { useEffect, useRef, useState } from 'react';
import {
  Animated,
  ImageStyle,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TextInputProps,
  View,
  StyleProp,
  TextStyle,
  ViewStyle,
} from 'react-native';
import { youtubeThumb } from '../lib/format';
import { durations, easing, useReducedMotion } from '../lib/motion';
import {
  colors,
  elevation,
  fonts,
  gradientPlaceholder,
  motion,
  radius,
  space,
  touch,
  type,
} from '../theme';

export const AVATAR = require('../../assets/avatar-hg.jpg') as number;

// Capas do seed embutidas (offline + screenshot fiel); vídeo novo cai na URL remota.
const coverContext = require.context('../../assets/covers', false, /\.jpg$/);
const LOCAL_COVERS: Record<string, number> = {};
for (const key of coverContext.keys()) {
  LOCAL_COVERS[key.replace('./', '').replace('.jpg', '')] = coverContext(key) as number;
}

/** Capa do vídeo (maxres com fallback hq) ou placeholder da marca. */
export function CoverImage({
  videoId,
  style,
  label,
}: {
  videoId: string | null | undefined;
  style?: ImageStyle;
  label?: string;
}) {
  const [failed, setFailed] = useState(false);
  const [quality, setQuality] = useState<'maxres' | 'sd' | 'hq'>('maxres');
  const local = videoId ? LOCAL_COVERS[videoId] : undefined;
  const uri = youtubeThumb(videoId, quality);
  if ((!uri && !local) || failed) {
    return (
      <LinearGradient colors={gradientPlaceholder} style={[styles.cover, style]}>
        <Image source={AVATAR} style={styles.coverAvatar} contentFit="cover" />
        {label ? <Text style={styles.coverLabel}>{label}</Text> : null}
      </LinearGradient>
    );
  }
  return (
    <View style={[styles.coverWrap, style]}>
      <Image
        source={local ?? { uri: uri as string }}
        // amplia p/ cortar barras/texto das bordas da thumb; o wrapper corta o excesso
        style={styles.coverCrop}
      contentFit="cover"
      transition={250}
      cachePolicy="memory-disk"
      onError={() =>
        quality === 'maxres' ? setQuality('sd') : quality === 'sd' ? setQuality('hq') : setFailed(true)
      }
      onLoad={(e) => {
        // maxres inexistente volta placeholder 120x90: desce a cadeia
        if (!local && e.source.width <= 120) {
          if (quality === 'maxres') setQuality('sd');
          else if (quality === 'sd') setQuality('hq');
        }
      }}
        accessibilityLabel={label}
      />
    </View>
  );
}

/** Controle circular sobre imagem — 48dp (§4), fundo/borda tokenizados (§2). */
export function IconButton({
  icon,
  label,
  onPress,
  active,
  size = touch.min,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  label: string;
  onPress: () => void;
  active?: boolean;
  size?: number;
}) {
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={label}
      style={({ pressed }) => [
        styles.iconBtn,
        { width: size, height: size, borderRadius: size / 2 },
        pressed && styles.pressedTouch,
      ]}
    >
      <Ionicons name={icon} size={20} color={active ? colors.accent : colors.text} />
    </Pressable>
  );
}

export interface ChipDef {
  key: string;
  label: string;
  icon?: keyof typeof Ionicons.glyphMap;
}

export function Chips({
  chips,
  active,
  onSelect,
}: {
  chips: ChipDef[];
  active: string;
  onSelect: (key: string) => void;
}) {
  return (
    <ScrollView
      horizontal
      showsHorizontalScrollIndicator={false}
      contentContainerStyle={styles.chipsRow}
    >
      {chips.map((chip) => {
        const isActive = chip.key === active;
        return (
          <Pressable
            key={chip.key}
            onPress={() => onSelect(chip.key)}
            accessibilityRole="button"
            accessibilityState={{ selected: isActive }}
            style={({ pressed }) => [
              styles.chip,
              isActive && styles.chipActive,
              pressed && styles.pressedTouch,
            ]}
          >
            {chip.icon ? (
              <Ionicons
                name={chip.icon}
                size={20}
                color={isActive ? colors.accent : colors.muted}
                style={styles.chipIcon}
              />
            ) : null}
            <Text
              style={[styles.chipText, isActive && styles.chipTextActive]}
              maxFontSizeMultiplier={type.chipLabel.maxFontSizeMultiplier}
              numberOfLines={1}
            >
              {chip.label}
            </Text>
          </Pressable>
        );
      })}
    </ScrollView>
  );
}

export function SectionTitle({ title, hint }: { title: string; hint?: string }) {
  return (
    <View style={styles.sectionRow} accessibilityRole="header">
      <Text
        style={styles.sectionTitleText}
        maxFontSizeMultiplier={type.section.maxFontSizeMultiplier}
      >
        {title}
      </Text>
      {hint ? (
        <Text style={styles.sectionHint} numberOfLines={1}>
          {hint}
        </Text>
      ) : null}
    </View>
  );
}

export function EmptyState({
  icon,
  title,
  subtitle,
  action,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  subtitle: string;
  action?: { label: string; onPress: () => void };
}) {
  return (
    <View style={styles.empty}>
      <Ionicons name={icon} size={44} color={colors.faint} />
      <Text
        style={styles.emptyTitle}
        maxFontSizeMultiplier={type.cardTitle.maxFontSizeMultiplier}
      >
        {title}
      </Text>
      <Text style={styles.emptySub}>{subtitle}</Text>
      {action ? (
        <Button
          title={action.label}
          onPress={action.onPress}
          variant="secondary"
          style={styles.emptyAction}
        />
      ) : null}
    </View>
  );
}

/** Skeleton com o mesmo layout do card real; pulso desligado em reduced-motion. */
export function SkeletonCard() {
  const reduced = useReducedMotion();
  const opacity = useRef(new Animated.Value(0.35)).current;
  useEffect(() => {
    if (reduced) return;
    const loop = Animated.loop(
      Animated.sequence([
        Animated.timing(opacity, {
          toValue: 0.75,
          duration: motion.skeletonPulse,
          useNativeDriver: true,
        }),
        Animated.timing(opacity, {
          toValue: 0.35,
          duration: motion.skeletonPulse,
          useNativeDriver: true,
        }),
      ]),
    );
    loop.start();
    return () => loop.stop();
  }, [opacity, reduced]);
  return (
    <Animated.View style={[styles.skeleton, { opacity: reduced ? 0.5 : opacity }]}>
      <View style={styles.skeletonLineWide} />
      <View style={styles.skeletonLine} />
    </Animated.View>
  );
}

/**
 * Entrada discreta (fade + subida 12dp, duração base) para cards e seções.
 * Reduced-motion: render imediato, sem animação.
 */
export function FadeIn({ children, delay = 0 }: { children: React.ReactNode; delay?: number }) {
  const reduced = useReducedMotion();
  const anim = useRef(new Animated.Value(0)).current;
  useEffect(() => {
    if (reduced) return;
    const animIn = Animated.timing(anim, {
      toValue: 1,
      duration: durations.base,
      delay,
      easing: easing.enter,
      useNativeDriver: true,
    });
    animIn.start();
    return () => animIn.stop();
  }, [anim, delay, reduced]);
  if (reduced) {
    return <View style={styles.fadeStatic}>{children}</View>;
  }
  return (
    <Animated.View
      style={{
        opacity: anim,
        transform: [{ translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [12, 0] }) }],
      }}
    >
      {children}
    </Animated.View>
  );
}

// ---------------------------------------------------------------------------
// Button (§7) — unifica CTA primário/secundário/ghost com estado disabled.
// ---------------------------------------------------------------------------

export function Button({
  title,
  onPress,
  variant = 'primary',
  icon,
  disabled,
  style,
}: {
  title: string;
  onPress: () => void;
  variant?: 'primary' | 'secondary' | 'ghost';
  icon?: keyof typeof Ionicons.glyphMap;
  disabled?: boolean;
  style?: StyleProp<ViewStyle>;
}) {
  const labelColor =
    variant === 'primary'
      ? colors.onAccent
      : variant === 'ghost'
        ? colors.accent
        : colors.text;
  return (
    <Pressable
      onPress={onPress}
      disabled={disabled}
      accessibilityRole="button"
      accessibilityLabel={title}
      accessibilityState={{ disabled: !!disabled }}
      style={({ pressed }) => [
        styles.button,
        variant === 'primary' && styles.buttonPrimary,
        variant === 'secondary' && styles.buttonSecondary,
        variant === 'ghost' && styles.buttonGhost,
        pressed && !disabled && variant === 'primary' && styles.buttonPrimaryPressed,
        pressed && !disabled && variant !== 'primary' && styles.pressedTouch,
        disabled && styles.buttonDisabled,
        style,
      ]}
    >
      {icon ? <Ionicons name={icon} size={20} color={labelColor} /> : null}
      <Text style={[styles.buttonLabel, { color: labelColor }]}>{title}</Text>
    </Pressable>
  );
}

// ---------------------------------------------------------------------------
// Input (§7) — campo de busca com foco em duas pistas, limpar 48dp e ícone
// info opcional para estado offline. Defaults de teclado §7
// (returnKeyType/autoCorrect/autoCapitalize/spellCheck) embutidos e
// sobreponíveis via props do chamador.
// ---------------------------------------------------------------------------

export function Input({
  value,
  onChangeText,
  placeholder,
  offlineHint,
  style,
  ...rest
}: {
  value: string;
  onChangeText: (text: string) => void;
  placeholder?: string;
  /** Mostra o ícone `info` (estado offline — busca segue no cache). */
  offlineHint?: boolean;
  style?: StyleProp<TextStyle>;
} & Omit<TextInputProps, 'value' | 'onChangeText' | 'style'>) {
  const [focused, setFocused] = useState(false);
  const canClear = value.length > 0;
  return (
    <View
      style={[
        styles.input,
        focused && styles.inputFocused,
      ]}
    >
      {focused ? <View style={styles.inputRing} pointerEvents="none" /> : null}
      <TextInput
        // Defaults §7 antes do spread: o chamador sobrepõe via ...rest.
        returnKeyType="search"
        autoCorrect={false}
        autoCapitalize="none"
        spellCheck={false}
        {...rest}
        value={value}
        onChangeText={onChangeText}
        accessibilityRole="search"
        placeholderTextColor={colors.faint}
        style={[styles.inputText, style]}
        onFocus={(e) => {
          setFocused(true);
          rest.onFocus?.(e);
        }}
        onBlur={(e) => {
          setFocused(false);
          rest.onBlur?.(e);
        }}
      />
      {canClear ? (
        <Pressable
          onPress={() => onChangeText('')}
          accessibilityRole="button"
          accessibilityLabel="Limpar busca"
          style={styles.inputClear}
        >
          <Ionicons name="close-circle-outline" size={20} color={colors.faint} />
        </Pressable>
      ) : offlineHint ? (
        <View style={styles.inputInfo}>
          <Ionicons name="information-circle-outline" size={20} color={colors.info} />
        </View>
      ) : null}
    </View>
  );
}

// ---------------------------------------------------------------------------
// OfflineBanner (§7) — alimentado pela flag `refreshFailed` do AppContext
// (ligado às tabs no lote 2).
// ---------------------------------------------------------------------------

export function OfflineBanner({
  visible,
  onRetry,
  onDismiss,
}: {
  visible: boolean;
  onRetry?: () => void;
  onDismiss?: () => void;
}) {
  const reduced = useReducedMotion();
  const anim = useRef(new Animated.Value(0)).current;
  // Entrada §6 (toast/banner: translateY + fade); reduced-motion → só fade.
  useEffect(() => {
    if (!visible) return;
    anim.setValue(0);
    const animIn = Animated.timing(anim, {
      toValue: 1,
      duration: reduced ? durations.fast : durations.base,
      easing: easing.enter,
      useNativeDriver: true,
    });
    animIn.start();
    return () => animIn.stop();
  }, [visible, anim, reduced]);
  if (!visible) return null;
  return (
    <Animated.View
      style={[
        styles.banner,
        reduced
          ? { opacity: anim }
          : {
              opacity: anim,
              transform: [
                { translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [-16, 0] }) },
              ],
            },
      ]}
      accessibilityRole="alert"
      accessibilityLiveRegion="polite"
    >
      <Ionicons name="cloud-offline-outline" size={20} color={colors.warning} />
      <Text style={styles.bannerText}>
        Sem conexão agora — você está vendo o conteúdo salvo (cache/seed).
      </Text>
      {onRetry ? (
        <Pressable
          onPress={onRetry}
          accessibilityRole="button"
          accessibilityLabel="Tentar de novo"
          style={({ pressed }) => [styles.bannerAction, pressed && styles.pressedTouch]}
        >
          <Text style={styles.bannerActionLabel}>Tentar de novo</Text>
        </Pressable>
      ) : null}
      {onDismiss ? (
        <Pressable
          onPress={onDismiss}
          accessibilityRole="button"
          accessibilityLabel="Dispensar aviso de offline"
          style={styles.bannerClose}
        >
          <Ionicons name="close" size={20} color={colors.muted} />
        </Pressable>
      ) : null}
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  cover: { width: '100%', height: '100%', alignItems: 'center', justifyContent: 'center' },
  coverWrap: {
    width: '100%',
    height: '100%',
    overflow: 'hidden',
    backgroundColor: colors.surface,
  },
  coverCrop: { width: '100%', height: '134%', top: '-17%', position: 'relative' },
  coverAvatar: { width: 52, height: 52, borderRadius: 14, opacity: 0.9 },
  coverLabel: { color: colors.muted, fontSize: type.meta.fontSize, fontWeight: type.meta.fontWeight, marginTop: space.sm },
  iconBtn: {
    backgroundColor: colors.controlOnImage,
    alignItems: 'center',
    justifyContent: 'center',
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.controlBorderOnImage,
  },
  pressedTouch: { opacity: 0.8, transform: [{ scale: 0.98 }] },
  chipsRow: { paddingHorizontal: space.md, gap: touch.gap, paddingVertical: space['2xs'] },
  chip: {
    flexDirection: 'row',
    alignItems: 'center',
    minHeight: touch.min,
    paddingHorizontal: 14,
    borderRadius: radius.pill,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  chipActive: { backgroundColor: colors.surface2, borderColor: colors.accentActive },
  chipIcon: { marginRight: 6 },
  chipText: {
    color: colors.muted,
    fontSize: type.chipLabel.fontSize,
    lineHeight: type.chipLabel.lineHeight,
    fontWeight: type.chipLabel.fontWeight,
  },
  chipTextActive: { color: colors.accent },
  sectionRow: {
    flexDirection: 'row',
    alignItems: 'baseline',
    gap: space.xs,
    paddingHorizontal: space.md,
    marginTop: space.lg,
    marginBottom: space.sm,
  },
  sectionTitleText: {
    color: colors.text,
    fontFamily: fonts.display,
    fontSize: type.section.fontSize,
    lineHeight: type.section.lineHeight,
    letterSpacing: type.section.letterSpacing,
    fontWeight: type.section.fontWeight,
  },
  sectionHint: {
    color: colors.faint,
    fontSize: type.meta.fontSize,
    lineHeight: type.meta.lineHeight,
    fontWeight: type.meta.fontWeight,
  },
  empty: {
    alignItems: 'center',
    paddingVertical: space['2xl'],
    paddingHorizontal: space.lg,
    gap: space.xs,
  },
  emptyTitle: {
    color: colors.text,
    fontFamily: fonts.display,
    fontSize: type.cardTitle.fontSize,
    lineHeight: type.cardTitle.lineHeight,
    letterSpacing: type.cardTitle.letterSpacing,
    fontWeight: type.cardTitle.fontWeight,
    textAlign: 'center',
  },
  emptySub: {
    color: colors.muted,
    fontSize: type.meta.fontSize,
    lineHeight: type.meta.lineHeight,
    fontWeight: type.meta.fontWeight,
    textAlign: 'center',
  },
  emptyAction: { alignSelf: 'stretch', marginTop: space.sm },
  // skeleton: mesma altura/radius do card real (cards.tsx)
  skeleton: {
    height: 196,
    marginHorizontal: space.md,
    marginBottom: space.md,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    justifyContent: 'flex-end',
    padding: space.md,
    gap: space.xs,
  },
  skeletonLineWide: { height: 18, width: '72%', borderRadius: 6, backgroundColor: colors.surface2 },
  skeletonLine: { height: 13, width: '44%', borderRadius: 6, backgroundColor: colors.surface2 },
  fadeStatic: { opacity: 1 },
  // Button
  button: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: touch.gap,
    minHeight: 52,
    borderRadius: radius.md,
    paddingHorizontal: space.lg,
  },
  buttonPrimary: { backgroundColor: colors.accent },
  buttonPrimaryPressed: { backgroundColor: colors.accentPressed, transform: [{ scale: 0.98 }] },
  buttonSecondary: {
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  buttonGhost: { backgroundColor: 'transparent' },
  buttonDisabled: { opacity: 0.4 },
  buttonLabel: {
    fontSize: type.label.fontSize,
    lineHeight: type.label.lineHeight,
    fontWeight: type.label.fontWeight,
  },
  // Input
  input: {
    flexDirection: 'row',
    alignItems: 'center',
    minHeight: 52,
    borderRadius: radius.md,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    paddingLeft: space.sm,
  },
  inputFocused: { borderColor: colors.borderStrong },
  inputRing: {
    position: 'absolute',
    top: 2,
    left: 2,
    right: 2,
    bottom: 2,
    borderRadius: radius.md - 2,
    borderWidth: 1,
    borderColor: colors.accent,
  },
  inputText: {
    flex: 1,
    color: colors.text,
    fontSize: type.body.fontSize,
    lineHeight: type.body.lineHeight,
    paddingVertical: space.sm,
    paddingRight: space['2xs'],
  },
  inputClear: {
    width: touch.min,
    height: touch.min,
    alignItems: 'center',
    justifyContent: 'center',
  },
  inputInfo: {
    width: touch.min,
    height: touch.min,
    alignItems: 'center',
    justifyContent: 'center',
  },
  // OfflineBanner
  banner: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: touch.gap,
    minHeight: touch.min,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.warning,
    borderRadius: radius.md,
    paddingHorizontal: space.sm,
    paddingVertical: space['2xs'],
    elevation: elevation.overlay,
  },
  bannerText: {
    flex: 1,
    color: colors.muted,
    fontSize: type.meta.fontSize,
    lineHeight: type.meta.lineHeight,
    fontWeight: type.meta.fontWeight,
  },
  bannerAction: {
    minHeight: touch.min,
    justifyContent: 'center',
    paddingHorizontal: space.xs,
  },
  bannerActionLabel: {
    color: colors.accent,
    fontSize: type.label.fontSize,
    lineHeight: type.label.lineHeight,
    fontWeight: type.label.fontWeight,
  },
  bannerClose: {
    width: touch.min,
    height: touch.min,
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: radius.md,
  },
});
