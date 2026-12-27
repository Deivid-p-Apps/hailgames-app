import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  AccessibilityInfo,
  Animated,
  AppState,
  StyleSheet,
  useWindowDimensions,
  View,
} from 'react-native';
import { Season } from '../lib/format';

// pseudo-aleatório determinístico: mesma cena a cada render/screenshot
function rand(seed: number): number {
  const x = Math.sin(seed * 127.1 + 311.7) * 43758.5453;
  return x - Math.floor(x);
}

const PARTICLE_COLORS: Record<Season, string[]> = {
  inverno: ['#ffffff', '#eaf3fd'],
  outono: ['#e08a3c', '#c96a2c', '#d9a441'],
  primavera: ['#f7c3d6', '#f2a9c4', '#ffffff'],
  verao: ['#ffe600', '#f6d365'],
};

function Particle({
  season,
  index,
  width,
  height,
  running,
}: {
  season: Season;
  index: number;
  width: number;
  height: number;
  running: boolean;
}) {
  const progress = useRef(new Animated.Value(rand(index + 1))).current;
  const x = rand(index * 3 + 2) * width;
  const leafLike = season === 'outono' || season === 'primavera';
  const size = season === 'verao' ? 2.6 + rand(index) * 2.4 : 3.2 + rand(index) * 3.6;
  const duration = 6500 + rand(index * 7) * 5500;
  const sway = 8 + rand(index * 11) * 16;
  const color = PARTICLE_COLORS[season][index % PARTICLE_COLORS[season].length];

  useEffect(() => {
    if (!running) return;
    const loop = Animated.loop(
      Animated.timing(progress, { toValue: 1, duration, useNativeDriver: true }),
    );
    loop.start();
    return () => loop.stop();
  }, [progress, duration, running]);

  return (
    <Animated.View
      pointerEvents="none"
      style={{
        position: 'absolute',
        left: x,
        top: 0,
        width: size,
        height: leafLike ? size * 0.6 : size,
        borderRadius: size,
        backgroundColor: color,
        opacity: progress.interpolate({
          inputRange: [0, 0.15, 0.85, 1],
          outputRange: [0, 0.72, 0.72, 0],
        }),
        transform: [
          {
            translateY: progress.interpolate({
              inputRange: [0, 1],
              outputRange: [-16, height],
            }),
          },
          {
            translateX: progress.interpolate({
              inputRange: [0, 0.25, 0.5, 0.75, 1],
              outputRange: [0, sway, -sway * 0.6, sway * 0.8, 0],
            }),
          },
          {
            rotate: progress.interpolate({
              inputRange: [0, 1],
              outputRange: ['0deg', leafLike ? '300deg' : '0deg'],
            }),
          },
        ],
      }}
    />
  );
}

/** Material acumulado de cada estação — forma e textura próprias, faixa baixa. */
function Pile({ season, width }: { season: Season; width: number }) {
  const items = useMemo(() => {
    if (season === 'inverno') {
      // montinhos de neve com sombra azulada embaixo e brilho no topo
      return Array.from({ length: 10 }, (_, i) => ({
        kind: 'snow' as const,
        left: (i / 9) * width - 30 + rand(i * 13) * 18,
        w: 64 + rand(i * 17) * 52,
        h: 5 + rand(i * 19) * 4,
      }));
    }
    if (season === 'verao') {
      // dunas baixas de areia + grãos
      return Array.from({ length: 8 }, (_, i) => ({
        kind: 'sand' as const,
        left: (i / 7) * width - 36 + rand(i * 13) * 20,
        w: 80 + rand(i * 17) * 60,
        h: 7 + rand(i * 19) * 6,
      }));
    }
    // outono/primavera: peças individuais espalhadas (folhas/pétalas), sem glacê
    return Array.from({ length: 30 }, (_, i) => ({
      kind: season === 'outono' ? ('leaf' as const) : ('petal' as const),
      left: rand(i * 23 + 5) * (width - 14),
      w: 9 + rand(i * 29) * 7,
      h: 5 + rand(i * 31) * 4,
      bottom: rand(i * 37) * 7,
      rotate: `${Math.round(rand(i * 41) * 90 - 45)}deg`,
      color:
        season === 'outono'
          ? ['#c96a2c', '#a84e1d', '#e08a3c', '#d9a441'][i % 4]
          : ['#f6c9d8', '#f2a9c4', '#fbe3ec', '#ffffff'][i % 4],
    }));
  }, [season, width]);

  const grains = useMemo(
    () =>
      season === 'verao' || season === 'inverno'
        ? Array.from({ length: 34 }, (_, i) => ({
            left: rand(i * 43 + 7) * width,
            bottom: rand(i * 47) * 8,
            size: season === 'inverno' ? 1.6 + rand(i) * 1.6 : 1.4 + rand(i) * 1.4,
            color: season === 'inverno' ? '#ffffff' : i % 3 ? '#a97f2f' : '#fff3cf',
          }))
        : [],
    [season, width],
  );

  return (
    <View style={styles.pileZone} pointerEvents="none">
      {items.map((m, i) =>
        m.kind === 'snow' ? (
          <View key={i} style={{ position: 'absolute', bottom: 0, left: m.left, width: m.w }}>
            <View
              style={{
                position: 'absolute',
                bottom: -2,
                left: 3,
                width: m.w - 6,
                height: m.h,
                borderTopLeftRadius: m.w / 2,
                borderTopRightRadius: m.w / 2,
                backgroundColor: '#b9d2ea',
                opacity: 0.85,
              }}
            />
            <View
              style={{
                width: m.w,
                height: m.h + 1,
                borderTopLeftRadius: m.w / 2,
                borderTopRightRadius: m.w / 2,
                backgroundColor: i % 2 ? '#f4f9ff' : '#ffffff',
              }}
            />
          </View>
        ) : m.kind === 'sand' ? (
          <View
            key={i}
            style={{
              position: 'absolute',
              bottom: 0,
              left: m.left,
              width: m.w,
              height: m.h,
              borderTopLeftRadius: m.w / 2,
              borderTopRightRadius: m.w / 2,
              backgroundColor: i % 2 ? '#e6cf92' : '#ecd9a0',
            }}
          />
        ) : (
          <View
            key={i}
            style={{
              position: 'absolute',
              bottom: m.bottom,
              left: m.left,
              width: m.w,
              height: m.h,
              // folha: ponta num lado; pétala: oval simétrica
              borderTopLeftRadius: m.kind === 'leaf' ? 1 : m.w / 2,
              borderBottomRightRadius: m.kind === 'leaf' ? 1 : m.w / 2,
              borderTopRightRadius: m.w / 2,
              borderBottomLeftRadius: m.w / 2,
              backgroundColor: m.color,
              transform: [{ rotate: m.rotate }],
            }}
          />
        ),
      )}
      {grains.map((g, i) => (
        <View
          key={`g${i}`}
          style={{
            position: 'absolute',
            bottom: g.bottom,
            left: g.left,
            width: g.size,
            height: g.size,
            borderRadius: g.size,
            backgroundColor: g.color,
          }}
        />
      ))}
    </View>
  );
}

/**
 * Acúmulo sazonal baixo sobre a navigation bar + partículas discretas.
 * pointerEvents none; pausa em background; respeita reduced-motion.
 */
export function SeasonalLayer({
  season,
  particlesEnabled,
  barHeight = 64,
  particleHeight = 92,
  preview = false,
}: {
  season: Season;
  particlesEnabled: boolean;
  barHeight?: number;
  particleHeight?: number;
  preview?: boolean;
}) {
  const { width } = useWindowDimensions();
  const [foreground, setForeground] = useState(true);
  const [reduceMotion, setReduceMotion] = useState(false);
  useEffect(() => {
    const sub = AppState.addEventListener('change', (s) => setForeground(s === 'active'));
    AccessibilityInfo.isReduceMotionEnabled()
      .then(setReduceMotion)
      .catch(() => undefined);
    const motionSub = AccessibilityInfo.addEventListener('reduceMotionChanged', setReduceMotion);
    return () => {
      sub.remove();
      motionSub.remove();
    };
  }, []);

  const showParticles = particlesEnabled && !reduceMotion;
  return (
    <View
      pointerEvents="none"
      style={[
        styles.root,
        preview
          ? { position: 'relative', height: particleHeight + barHeight }
          : { position: 'absolute', left: 0, right: 0, bottom: 0, height: particleHeight + barHeight },
      ]}
      accessibilityElementsHidden
      importantForAccessibility="no-hide-descendants"
    >
      {showParticles
        ? Array.from({ length: 16 }, (_, i) => (
            <Particle
              key={`${season}-${i}`}
              season={season}
              index={i}
              width={width}
              height={particleHeight}
              running={foreground}
            />
          ))
        : null}
      <View style={[styles.pileAnchor, { bottom: barHeight - 3 }]}>
        <Pile season={season} width={width} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { width: '100%', overflow: 'visible', zIndex: 5 },
  pileAnchor: { position: 'absolute', left: 0, right: 0 },
  pileZone: { height: 16, width: '100%' },
});
