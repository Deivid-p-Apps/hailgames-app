import { Image } from 'expo-image';
import { LinearGradient } from 'expo-linear-gradient';
import React, { useMemo, useState } from 'react';
import { Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { PostCard } from '../components/cards';
import { AVATAR, Chips, CoverImage, EmptyState, FadeIn, IconButton, SectionTitle, SkeletonCard } from '../components/ui';
import { categoryLabel } from '../data/repository';
import { formatDate, readingLabel } from '../lib/format';
import { Nav } from '../navigation';
import { useApp } from '../state/AppContext';
import { colors, space } from '../theme';

const FILTERS = [
  { key: 'destaques', label: 'Destaques', icon: 'flame' as const },
  { key: 'recentes', label: 'Recentes', icon: 'time-outline' as const },
  { key: 'port-nativo', label: 'Port nativo' },
  { key: 'classicos', label: 'Clássicos' },
  { key: 'guias', label: 'Guias' },
  { key: 'favoritos', label: 'Favoritos', icon: 'heart-outline' as const },
];

export function HomeScreen({ navigation }: { navigation: Nav }) {
  const { catalog, loading, refreshing, refresh, favorites, toggleFavorite } = useApp();
  const insets = useSafeAreaInsets();
  const [filter, setFilter] = useState('destaques');

  const hero = useMemo(
    () => catalog.posts.find((p) => p.featured && p.videoId) ?? catalog.posts[0],
    [catalog.posts],
  );
  const list = useMemo(() => {
    const posts = catalog.posts.filter((p) => p.slug !== hero?.slug);
    switch (filter) {
      case 'destaques':
        return [...posts].sort((a, b) => Number(b.featured) - Number(a.featured));
      case 'recentes':
        return [...posts].sort((a, b) => b.date.localeCompare(a.date));
      case 'favoritos':
        return catalog.posts.filter((p) => favorites.has(p.slug));
      default:
        return posts.filter((p) => p.categories.includes(filter));
    }
  }, [catalog.posts, filter, favorites, hero]);

  return (
    <ScrollView
      style={styles.root}
      contentContainerStyle={{ paddingBottom: 28 }}
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={colors.accent} />
      }
    >
      {/* Hero full-bleed */}
      <View style={styles.hero}>
        <CoverImage videoId={hero?.videoId} label="Hailgames" />
        <LinearGradient
          colors={['rgba(5,5,6,0.5)', 'transparent', 'rgba(5,5,6,0.55)', 'rgba(10,10,11,0.97)']}
          locations={[0, 0.3, 0.58, 1]}
          style={StyleSheet.absoluteFill}
        />
        <View style={[styles.heroTop, { top: insets.top + 10 }]}>
          <View style={styles.brand}>
            <Image source={AVATAR} style={styles.brandAvatar} contentFit="cover" />
            <Text style={styles.brandName}>HAILGAMES</Text>
          </View>
          <View style={styles.heroActions}>
            <IconButton
              icon="search"
              label="Buscar"
              onPress={() => navigation.navigate('Tabs', { screen: 'Busca' })}
            />
            <IconButton
              icon="settings-outline"
              label="Ajustes"
              onPress={() => navigation.navigate('Tabs', { screen: 'Ajustes' })}
            />
          </View>
        </View>
        {hero ? (
          <Pressable
            onPress={() => navigation.navigate('PostDetail', { slug: hero.slug })}
            accessibilityRole="button"
            accessibilityLabel={hero.title}
            style={styles.heroText}
          >
            <Text style={styles.heroKicker}>
              {hero.categories.map(categoryLabel).join(' · ').toUpperCase()}
            </Text>
            <Text style={styles.heroTitle}>{hero.title}</Text>
            <Text style={styles.heroSummary} numberOfLines={2}>
              {hero.summary}
            </Text>
            <Text style={styles.heroMeta}>
              {[formatDate(hero.date), readingLabel(hero.readingTime)].filter(Boolean).join('  ·  ')}
            </Text>
          </Pressable>
        ) : null}
      </View>

      <SectionTitle title="Catálogo" hint={`${catalog.posts.length} artigos`} />
      <Chips chips={FILTERS} active={filter} onSelect={setFilter} />
      <View style={{ height: space.sm }} />

      {loading && catalog.posts.length === 0 ? (
        <>
          <SkeletonCard />
          <SkeletonCard />
        </>
      ) : list.length === 0 ? (
        <EmptyState
          icon={filter === 'favoritos' ? 'heart-outline' : 'albums-outline'}
          title={filter === 'favoritos' ? 'Nenhum favorito ainda' : 'Nada por aqui'}
          subtitle={
            filter === 'favoritos'
              ? 'Toque no + de um card para guardar o artigo aqui.'
              : 'Nenhum artigo neste filtro no momento.'
          }
        />
      ) : (
        list.map((post, i) => (
          <FadeIn key={post.slug} delay={Math.min(i, 5) * 60}>
            <PostCard
              post={post}
              favorite={favorites.has(post.slug)}
              onPress={() => navigation.navigate('PostDetail', { slug: post.slug })}
              onToggleFavorite={() => toggleFavorite(post.slug)}
            />
          </FadeIn>
        ))
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: colors.bg },
  hero: { height: 470, backgroundColor: colors.surface, overflow: 'hidden' },
  heroTop: {
    position: 'absolute',
    left: space.md,
    right: space.md,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  brand: { flexDirection: 'row', alignItems: 'center', gap: 9 },
  brandAvatar: { width: 36, height: 36, borderRadius: 10 },
  brandName: { color: '#fff', fontSize: 15, fontWeight: '900', letterSpacing: 2.2 },
  heroActions: { flexDirection: 'row', gap: 10 },
  heroText: { position: 'absolute', left: space.md, right: space.md, bottom: 18, gap: 7 },
  heroKicker: { color: colors.accent, fontSize: 11.5, fontWeight: '800', letterSpacing: 1.4 },
  heroTitle: { color: '#fff', fontSize: 25, fontWeight: '900', letterSpacing: -0.4, lineHeight: 30, textShadowColor: 'rgba(0,0,0,0.85)', textShadowOffset: { width: 0, height: 1 }, textShadowRadius: 6 },
  heroSummary: { color: '#ecece8', fontSize: 15, lineHeight: 21, textShadowColor: 'rgba(0,0,0,0.9)', textShadowOffset: { width: 0, height: 1 }, textShadowRadius: 5 },
  heroMeta: { color: colors.muted, fontSize: 13, fontWeight: '600' },
});
