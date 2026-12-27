import { Ionicons } from '@expo/vector-icons';
import { Image } from 'expo-image';
import { LinearGradient } from 'expo-linear-gradient';
import React, { useEffect, useRef, useState } from 'react';
import {
  Animated,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
  ImageStyle,
} from 'react-native';
import { youtubeThumb } from '../lib/format';
import { colors, radius, space } from '../theme';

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
      <LinearGradient colors={['#2a2a12', '#141414', '#0a0a0b']} style={[styles.cover, style]}>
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

export function IconButton({
  icon,
  label,
  onPress,
  active,
  size = 44,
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
      hitSlop={4}
      style={({ pressed }) => [
        styles.iconBtn,
        { width: size, height: size, borderRadius: size / 2 },
        pressed && styles.pressed,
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
              pressed && styles.pressed,
            ]}
          >
            {chip.icon ? (
              <Ionicons
                name={chip.icon}
                size={15}
                color={isActive ? '#111' : colors.muted}
                style={{ marginRight: 5 }}
              />
            ) : null}
            <Text style={[styles.chipText, isActive && styles.chipTextActive]}>{chip.label}</Text>
          </Pressable>
        );
      })}
    </ScrollView>
  );
}

export function SectionTitle({ title, hint }: { title: string; hint?: string }) {
  return (
    <View style={styles.sectionRow}>
      <Text style={styles.sectionTitle}>{title}</Text>
      {hint ? <Text style={styles.sectionHint}>{hint}</Text> : null}
    </View>
  );
}

export function EmptyState({
  icon,
  title,
  subtitle,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  subtitle: string;
}) {
  return (
    <View style={styles.empty}>
      <Ionicons name={icon} size={44} color={colors.faint} />
      <Text style={styles.emptyTitle}>{title}</Text>
      <Text style={styles.emptySub}>{subtitle}</Text>
    </View>
  );
}

export function SkeletonCard() {
  const opacity = useRef(new Animated.Value(0.35)).current;
  useEffect(() => {
    const loop = Animated.loop(
      Animated.sequence([
        Animated.timing(opacity, { toValue: 0.75, duration: 700, useNativeDriver: true }),
        Animated.timing(opacity, { toValue: 0.35, duration: 700, useNativeDriver: true }),
      ]),
    );
    loop.start();
    return () => loop.stop();
  }, [opacity]);
  return (
    <Animated.View style={[styles.skeleton, { opacity }]}>
      <View style={styles.skeletonLineWide} />
      <View style={styles.skeletonLine} />
    </Animated.View>
  );
}

/** Entrada discreta (fade + subida) para cards e seções. */
export function FadeIn({ children, delay = 0 }: { children: React.ReactNode; delay?: number }) {
  const anim = useRef(new Animated.Value(0)).current;
  useEffect(() => {
    Animated.timing(anim, { toValue: 1, duration: 420, delay, useNativeDriver: true }).start();
  }, [anim, delay]);
  return (
    <Animated.View
      style={{
        opacity: anim,
        transform: [{ translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [14, 0] }) }],
      }}
    >
      {children}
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
  coverLabel: { color: colors.muted, fontSize: 13, fontWeight: '600', marginTop: 10 },
  iconBtn: {
    backgroundColor: 'rgba(10,10,11,0.55)',
    alignItems: 'center',
    justifyContent: 'center',
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: 'rgba(255,255,255,0.18)',
  },
  pressed: { opacity: 0.72, transform: [{ scale: 0.97 }] },
  chipsRow: { paddingHorizontal: space.md, gap: 8, paddingVertical: 4 },
  chip: {
    flexDirection: 'row',
    alignItems: 'center',
    minHeight: 48,
    paddingHorizontal: 14,
    borderRadius: radius.pill,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  chipActive: { backgroundColor: '#f5f5f0', borderColor: '#f5f5f0' },
  chipText: { color: colors.muted, fontSize: 14, fontWeight: '600' },
  chipTextActive: { color: '#111' },
  sectionRow: {
    flexDirection: 'row',
    alignItems: 'baseline',
    gap: 8,
    paddingHorizontal: space.md,
    marginTop: space.lg,
    marginBottom: space.sm,
  },
  sectionTitle: { color: colors.text, fontSize: 21, fontWeight: '800', letterSpacing: -0.3 },
  sectionHint: { color: colors.faint, fontSize: 13, fontWeight: '600' },
  empty: { alignItems: 'center', paddingVertical: 56, paddingHorizontal: 32, gap: 8 },
  emptyTitle: { color: colors.text, fontSize: 18, fontWeight: '700', textAlign: 'center' },
  emptySub: { color: colors.muted, fontSize: 14, textAlign: 'center', lineHeight: 20 },
  skeleton: {
    height: 190,
    marginHorizontal: space.md,
    marginBottom: space.md,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    justifyContent: 'flex-end',
    padding: space.md,
    gap: 8,
  },
  skeletonLineWide: { height: 18, width: '72%', borderRadius: 6, backgroundColor: colors.surface2 },
  skeletonLine: { height: 13, width: '44%', borderRadius: 6, backgroundColor: colors.surface2 },
});
