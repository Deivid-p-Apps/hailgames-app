import { Ionicons } from '@expo/vector-icons';
import React, { useMemo, useState } from 'react';
import {
  FlatList,
  Pressable,
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { GameCard, GameRow, PostCard } from '../components/cards';
import { Chips, EmptyState, FadeIn, SectionTitle, SkeletonCard } from '../components/ui';
import { categoryLabel } from '../data/repository';
import { matchesQuery } from '../lib/format';
import { Nav } from '../navigation';
import { useApp } from '../state/AppContext';
import { colors, radius, space } from '../theme';

const METHOD_FILTERS = [
  { key: 'todos', label: 'Todos', icon: 'apps-outline' as const },
  { key: 'port-nativo', label: 'Port nativo' },
  { key: 'machlator', label: 'Machlator' },
  { key: 'lemon-native', label: 'Lemon Native' },
  { key: 'bachata', label: 'Bachata' },
  { key: 'hakux', label: 'hakuX' },
  { key: 'navegador', label: 'Navegador' },
  { key: 'nao-informado', label: 'Não informado' },
];

export function CatalogScreen({ navigation }: { navigation: Nav }) {
  const { catalog, loading, refreshing, refresh } = useApp();
  const insets = useSafeAreaInsets();
  const [method, setMethod] = useState('todos');
  const games = useMemo(
    () =>
      (method === 'todos' ? catalog.games : catalog.games.filter((g) => g.methodKey === method))
        .slice()
        .sort((a, b) => b.views - a.views),
    [catalog.games, method],
  );
  return (
    <FlatList
      style={styles.root}
      contentContainerStyle={{ paddingTop: insets.top + 14, paddingBottom: 28 }}
      data={loading && catalog.games.length === 0 ? [] : games}
      keyExtractor={(g) => g.videoId}
      initialNumToRender={6}
      windowSize={7}
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={colors.accent} />
      }
      ListHeaderComponent={
        <>
          <Text style={styles.screenTitle}>Catálogo</Text>
          <Text style={styles.screenSub}>
            {catalog.games.length} jogos testados no canal, do mais assistido ao menos.
          </Text>
          <View style={{ height: space.sm }} />
          <Chips chips={METHOD_FILTERS} active={method} onSelect={setMethod} />
          <View style={{ height: space.md }} />
        </>
      }
      ListEmptyComponent={
        loading && catalog.games.length === 0 ? (
          <>
            <SkeletonCard />
            <SkeletonCard />
          </>
        ) : (
          <EmptyState
            icon="game-controller-outline"
            title="Nenhum jogo neste método"
            subtitle="Troque o filtro para ver os outros testes do canal."
          />
        )
      }
      renderItem={({ item, index }) => (
        <FadeIn delay={Math.min(index, 5) * 50}>
          <GameCard
            game={item}
            onPress={() => navigation.navigate('GameDetail', { videoId: item.videoId })}
          />
        </FadeIn>
      )}
    />
  );
}

export function SearchScreen({ navigation }: { navigation: Nav }) {
  const { catalog, favorites, toggleFavorite } = useApp();
  const insets = useSafeAreaInsets();
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState('tudo');
  const [method, setMethod] = useState('todos');

  const categories = useMemo(() => {
    const keys = [...new Set(catalog.posts.flatMap((p) => p.categories))];
    return [
      { key: 'tudo', label: 'Tudo' },
      ...keys.map((k) => ({ key: k, label: categoryLabel(k) })),
    ];
  }, [catalog.posts]);

  const searching = query.trim().length > 0 || category !== 'tudo' || method !== 'todos';
  const postResults = useMemo(
    () =>
      catalog.posts.filter(
        (p) =>
          (category === 'tudo' || p.categories.includes(category)) &&
          matchesQuery([p.title, p.summary, ...p.tags, ...p.categories.map(categoryLabel)], query),
      ),
    [catalog.posts, query, category],
  );
  const gameResults = useMemo(
    () =>
      catalog.games.filter(
        (g) =>
          (method === 'todos' || g.methodKey === method) &&
          matchesQuery([g.title, g.platformOriginal, g.methodLabel, ...g.tags], query),
      ),
    [catalog.games, query, method],
  );
  const trending = useMemo(
    () => [...catalog.games].sort((a, b) => b.views - a.views).slice(0, 6),
    [catalog.games],
  );

  return (
    <ScrollView
      style={styles.root}
      contentContainerStyle={{ paddingTop: insets.top + 14, paddingBottom: 28 }}
      keyboardShouldPersistTaps="handled"
    >
      <Text style={styles.screenTitle}>Busca</Text>
      <View style={styles.searchBox}>
        <Ionicons name="search" size={19} color={colors.faint} />
        <TextInput
          value={query}
          onChangeText={setQuery}
          placeholder="Buscar jogo, artigo ou método"
          placeholderTextColor={colors.faint}
          style={styles.searchInput}
          accessibilityLabel="Buscar jogo, artigo ou método"
          returnKeyType="search"
          autoCorrect={false}
        />
        {query ? (
          <Pressable
            onPress={() => setQuery('')}
            accessibilityRole="button"
            accessibilityLabel="Limpar busca"
            hitSlop={8}
          >
            <Ionicons name="close-circle" size={19} color={colors.faint} />
          </Pressable>
        ) : null}
      </View>
      <View style={{ height: space.sm }} />
      <Chips chips={categories} active={category} onSelect={setCategory} />
      <View style={{ height: 6 }} />
      <Chips chips={METHOD_FILTERS} active={method} onSelect={setMethod} />

      {!searching ? (
        <>
          <Pressable
            onPress={() => {
              const game =
                catalog.games[Math.floor(Math.random() * catalog.games.length)];
              if (game) navigation.navigate('GameDetail', { videoId: game.videoId });
            }}
            accessibilityRole="button"
            accessibilityLabel="Surpreenda-me: abrir um jogo aleatório do catálogo"
            style={({ pressed }) => [styles.surprise, pressed && styles.pressed]}
          >
            <View style={styles.surpriseIcon}>
              <Ionicons name="shuffle" size={20} color={colors.onAccent} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.surpriseTitle}>Surpreenda-me</Text>
              <Text style={styles.surpriseSub}>Abrir um jogo aleatório do catálogo</Text>
            </View>
            <Ionicons name="chevron-forward" size={18} color={colors.muted} />
          </Pressable>
          <SectionTitle title="Em alta no catálogo" hint="mais assistidos" />
          {trending.map((game) => (
            <GameRow
              key={game.videoId}
              game={game}
              onPress={() => navigation.navigate('GameDetail', { videoId: game.videoId })}
            />
          ))}
        </>
      ) : postResults.length === 0 && gameResults.length === 0 ? (
        <EmptyState
          icon="search-outline"
          title="Nada encontrado"
          subtitle={`Nenhum resultado para “${query.trim()}”. Tente outro nome ou limpe o filtro.`}
        />
      ) : (
        <>
          {gameResults.length ? (
            <>
              <SectionTitle title="Jogos" hint={`${gameResults.length}`} />
              {gameResults.map((game) => (
                <GameRow
                  key={game.videoId}
                  game={game}
                  onPress={() => navigation.navigate('GameDetail', { videoId: game.videoId })}
                />
              ))}
            </>
          ) : null}
          {postResults.length ? (
            <>
              <SectionTitle title="Artigos" hint={`${postResults.length}`} />
              {postResults.map((post) => (
                <PostCard
                  key={post.slug}
                  post={post}
                  favorite={favorites.has(post.slug)}
                  onPress={() => navigation.navigate('PostDetail', { slug: post.slug })}
                  onToggleFavorite={() => toggleFavorite(post.slug)}
                />
              ))}
            </>
          ) : null}
        </>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: colors.bg },
  screenTitle: {
    color: colors.text,
    fontSize: 30,
    fontWeight: '900',
    letterSpacing: -0.6,
    paddingHorizontal: space.md,
  },
  screenSub: { color: colors.muted, fontSize: 14.5, paddingHorizontal: space.md, marginTop: 4 },
  searchBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    marginHorizontal: space.md,
    marginTop: space.md,
    minHeight: 52,
    paddingHorizontal: 16,
    borderRadius: radius.md,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  searchInput: { flex: 1, color: colors.text, fontSize: 16, paddingVertical: 12 },
  surprise: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 13,
    marginHorizontal: space.md,
    marginTop: space.md,
    padding: 15,
    minHeight: 68,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  surpriseIcon: {
    width: 42,
    height: 42,
    borderRadius: 13,
    backgroundColor: colors.accent,
    alignItems: 'center',
    justifyContent: 'center',
  },
  surpriseTitle: { color: colors.text, fontSize: 16.5, fontWeight: '800' },
  surpriseSub: { color: colors.muted, fontSize: 13.5, marginTop: 1 },
  pressed: { opacity: 0.8 },
});
