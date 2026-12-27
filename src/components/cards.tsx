import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { Game, Post, categoryLabel } from '../data/repository';
import { formatDate, formatViews, readingLabel } from '../lib/format';
import { colors, radius, space } from '../theme';
import { CoverImage } from './ui';

/** Card largo imagem-inteira com gradiente e meta sobre a arte (estilo da referência). */
export function PostCard({
  post,
  favorite,
  onPress,
  onToggleFavorite,
}: {
  post: Post;
  favorite: boolean;
  onPress: () => void;
  onToggleFavorite: () => void;
}) {
  const meta = [formatDate(post.date), readingLabel(post.readingTime)].filter(Boolean).join('  ·  ');
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={post.title}
      style={({ pressed }) => [styles.card, pressed && styles.pressed]}
    >
      <CoverImage videoId={post.videoId} label={categoryLabel(post.categories[0] ?? '')} />
      <LinearGradient
        colors={['transparent', 'rgba(5,5,6,0.62)', 'rgba(5,5,6,0.96)']}
        locations={[0.28, 0.62, 1]}
        style={StyleSheet.absoluteFill}
      />
      <Pressable
        onPress={onToggleFavorite}
        accessibilityRole="button"
        accessibilityLabel={favorite ? 'Remover dos favoritos' : 'Favoritar'}
        hitSlop={6}
        style={({ pressed }) => [styles.favBtn, pressed && styles.pressed]}
      >
        <Ionicons
          name={favorite ? 'heart' : 'add'}
          size={20}
          color={favorite ? colors.accent : '#fff'}
        />
      </Pressable>
      <View style={styles.cardText}>
        <View style={styles.kickerPill}>
          <Text style={styles.kicker}>
            {post.categories.map(categoryLabel).join(' · ').toUpperCase()}
          </Text>
        </View>
        <Text style={styles.cardTitle} numberOfLines={2}>
          {post.title}
        </Text>
        {meta ? <Text style={styles.cardMeta}>{meta}</Text> : null}
      </View>
    </Pressable>
  );
}

export function GameCard({ game, onPress }: { game: Game; onPress: () => void }) {
  const views = formatViews(game.views);
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={game.title}
      style={({ pressed }) => [styles.card, pressed && styles.pressed]}
    >
      <CoverImage videoId={game.videoId} label={game.title} />
      <LinearGradient
        colors={['transparent', 'rgba(5,5,6,0.62)', 'rgba(5,5,6,0.96)']}
        locations={[0.28, 0.62, 1]}
        style={StyleSheet.absoluteFill}
      />
      <View style={styles.cardText}>
        <Text style={styles.cardTitle} numberOfLines={1}>
          {game.title}
        </Text>
        <Text style={styles.cardSub} numberOfLines={1}>
          {game.platformOriginal}
        </Text>
        <View style={styles.metaRow}>
          {views ? (
            <View style={styles.metaItem}>
              <Ionicons name="eye-outline" size={14} color={colors.muted} />
              <Text style={styles.cardMeta}>{views} visualizações</Text>
            </View>
          ) : null}
          {game.chipRef && !/não informado/i.test(game.chipRef) ? (
            <View style={styles.metaItem}>
              <Ionicons name="hardware-chip-outline" size={14} color={colors.accent} />
              <Text style={[styles.cardMeta, { color: colors.accent }]}>{game.chipRef}</Text>
            </View>
          ) : null}
        </View>
      </View>
    </Pressable>
  );
}

/** Linha compacta (busca / em alta), como a lista da referência. */
export function GameRow({ game, onPress }: { game: Game; onPress: () => void }) {
  const views = formatViews(game.views);
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={game.title}
      style={({ pressed }) => [styles.row, pressed && styles.pressed]}
    >
      <View style={styles.rowThumb}>
        <CoverImage videoId={game.videoId} />
      </View>
      <View style={styles.rowText}>
        <Text style={styles.rowTitle} numberOfLines={1}>
          {game.title}
        </Text>
        <Text style={styles.rowSub} numberOfLines={1}>
          {[views ? `${views} views` : '', game.platformOriginal].filter(Boolean).join('  ·  ')}
        </Text>
      </View>
      <Ionicons name="chevron-forward" size={18} color={colors.faint} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    height: 196,
    marginHorizontal: space.md,
    marginBottom: space.md,
    borderRadius: radius.lg,
    overflow: 'hidden',
    backgroundColor: colors.surface,
  },
  pressed: { opacity: 0.85, transform: [{ scale: 0.99 }] },
  favBtn: {
    position: 'absolute',
    top: 12,
    right: 12,
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: 'rgba(10,10,11,0.55)',
    alignItems: 'center',
    justifyContent: 'center',
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: 'rgba(255,255,255,0.2)',
  },
  cardText: { position: 'absolute', left: 16, right: 16, bottom: 14, gap: 3 },
  kickerPill: {
    alignSelf: 'flex-start',
    backgroundColor: 'rgba(5,5,6,0.62)',
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 999,
  },
  kicker: { color: colors.accent, fontSize: 11, fontWeight: '800', letterSpacing: 1.1 },
  cardTitle: { color: '#fff', fontSize: 19, fontWeight: '800', letterSpacing: -0.3, lineHeight: 24 },
  cardSub: { color: '#d8d8dc', fontSize: 13.5, fontWeight: '500' },
  metaRow: { flexDirection: 'row', gap: 14, marginTop: 2 },
  metaItem: { flexDirection: 'row', alignItems: 'center', gap: 5 },
  cardMeta: { color: colors.muted, fontSize: 13, fontWeight: '600' },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    paddingVertical: 10,
    paddingHorizontal: space.md,
    minHeight: 68,
  },
  rowThumb: { width: 76, height: 48, borderRadius: radius.sm, overflow: 'hidden', backgroundColor: colors.surface },
  rowText: { flex: 1, gap: 2 },
  rowTitle: { color: colors.text, fontSize: 16, fontWeight: '700' },
  rowSub: { color: colors.muted, fontSize: 13 },
});
