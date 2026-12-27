import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import React, { useMemo, useState } from 'react';
import {
  Linking,
  Pressable,
  ScrollView,
  Share,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { GameRow } from '../components/cards';
import { CoverImage, EmptyState, IconButton, SectionTitle } from '../components/ui';
import { BodyBlock, categoryLabel } from '../data/repository';
import { formatDate, formatViews, readingLabel, youtubeUrl } from '../lib/format';
import { Nav } from '../navigation';
import { useApp } from '../state/AppContext';
import { colors, radius, space } from '../theme';

function openUrl(url: string) {
  Linking.openURL(url).catch(() => undefined);
}

function HeroShell({
  videoId,
  label,
  onBack,
  right,
  children,
}: {
  videoId: string | null | undefined;
  label: string;
  onBack: () => void;
  right?: React.ReactNode;
  children: React.ReactNode;
}) {
  const insets = useSafeAreaInsets();
  return (
    <View style={styles.hero}>
      <CoverImage videoId={videoId} label={label} />
      <LinearGradient
        colors={['rgba(5,5,6,0.5)', 'transparent', 'rgba(5,5,6,0.6)', 'rgba(10,10,11,0.97)']}
        locations={[0, 0.3, 0.56, 1]}
        style={StyleSheet.absoluteFill}
      />
      <View style={[styles.heroTop, { top: insets.top + 10 }]}>
        <IconButton icon="arrow-back" label="Voltar" onPress={onBack} />
        <View style={styles.heroActions}>{right}</View>
      </View>
      <View style={styles.heroText}>{children}</View>
    </View>
  );
}

function Cta({
  icon,
  label,
  primary,
  onPress,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  label: string;
  primary?: boolean;
  onPress: () => void;
}) {
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={label}
      style={({ pressed }) => [
        styles.cta,
        primary ? styles.ctaPrimary : styles.ctaSecondary,
        pressed && styles.pressed,
      ]}
    >
      <Ionicons name={icon} size={19} color={primary ? colors.onAccent : colors.text} />
      <Text style={[styles.ctaText, primary && { color: colors.onAccent }]}>{label}</Text>
    </Pressable>
  );
}

function Body({ blocks }: { blocks: BodyBlock[] }) {
  return (
    <View style={styles.body}>
      {blocks.map((block, i) => {
        if (block.t === 'h2')
          return (
            <Text key={i} style={styles.h2}>
              {block.text}
            </Text>
          );
        if (block.t === 'p')
          return (
            <Text key={i} style={styles.p}>
              {block.text}
            </Text>
          );
        if (block.t === 'ul' || block.t === 'ol')
          return (
            <View key={i} style={styles.list}>
              {block.items.map((item, j) => (
                <View key={j} style={styles.listRow}>
                  <Text style={styles.bullet}>{block.t === 'ol' ? `${j + 1}.` : '•'}</Text>
                  <Text style={[styles.p, { flex: 1 }]}>{item}</Text>
                </View>
              ))}
            </View>
          );
        if (block.t !== 'links') return null;
        return (
          <View key={i} style={styles.linkGroup}>
            {block.items
              .filter((item) => /^https?:\/\//.test(item.url))
              .map((item, j) => (
                <Pressable
                  key={j}
                  onPress={() => openUrl(item.url)}
                  accessibilityRole="link"
                  accessibilityLabel={item.label}
                  style={({ pressed }) => [styles.linkRow, pressed && styles.pressed]}
                >
                  <Ionicons name="open-outline" size={18} color={colors.accent} />
                  <View style={{ flex: 1 }}>
                    <Text style={styles.linkLabel}>{item.label}</Text>
                    {item.desc ? <Text style={styles.linkDesc}>{item.desc}</Text> : null}
                  </View>
                  <Ionicons name="chevron-forward" size={17} color={colors.faint} />
                </Pressable>
              ))}
          </View>
        );
      })}
    </View>
  );
}

function Faq({ items }: { items: { q: string; a: string }[] }) {
  const [open, setOpen] = useState<number | null>(0);
  if (!items.length) return null;
  return (
    <>
      <SectionTitle title="Perguntas frequentes" />
      <View style={styles.groupCard}>
        {items.map((item, i) => (
          <View key={i} style={i > 0 ? styles.groupDivider : undefined}>
            <Pressable
              onPress={() => setOpen(open === i ? null : i)}
              accessibilityRole="button"
              accessibilityState={{ expanded: open === i }}
              style={({ pressed }) => [styles.faqHead, pressed && styles.pressed]}
            >
              <Text style={styles.faqQ}>{item.q}</Text>
              <Ionicons
                name={open === i ? 'chevron-up' : 'chevron-down'}
                size={18}
                color={colors.muted}
              />
            </Pressable>
            {open === i ? <Text style={styles.faqA}>{item.a}</Text> : null}
          </View>
        ))}
      </View>
    </>
  );
}

export function PostDetailScreen({
  navigation,
  route,
}: {
  navigation: Nav;
  route: { params: { slug: string } };
}) {
  const { catalog, favorites, toggleFavorite } = useApp();
  const post = catalog.posts.find((p) => p.slug === route.params.slug);
  const related = useMemo(
    () =>
      catalog.games
        .filter((g) => post && (g.videoId === post.videoId || g.tags.some((t) => post.tags.includes(t))))
        .slice(0, 4),
    [catalog.games, post],
  );
  if (!post)
    return (
      <View style={styles.root}>
        <EmptyState icon="document-outline" title="Artigo não encontrado" subtitle="Ele pode ter saído do catálogo." />
      </View>
    );
  const video = youtubeUrl(post.videoId);
  const favorite = favorites.has(post.slug);
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 36 }}>
      <HeroShell
        videoId={post.videoId}
        label={categoryLabel(post.categories[0] ?? '')}
        onBack={() => navigation.goBack()}
        right={
          <>
            <IconButton
              icon={favorite ? 'heart' : 'heart-outline'}
              label={favorite ? 'Remover dos favoritos' : 'Favoritar'}
              active={favorite}
              onPress={() => toggleFavorite(post.slug)}
            />
            <IconButton
              icon="share-outline"
              label="Compartilhar"
              onPress={() =>
                Share.share({
                  title: post.title,
                  message: `${post.title}\nhttps://hailgames.pages.dev/posts/${post.slug}.html`,
                }).catch(() => undefined)
              }
            />
          </>
        }
      >
        <Text style={styles.kicker}>
          {post.categories.map(categoryLabel).join(' · ').toUpperCase()}
        </Text>
        <Text style={styles.title}>{post.title}</Text>
        <Text style={styles.meta}>
          {[formatDate(post.date), readingLabel(post.readingTime)].filter(Boolean).join('  ·  ')}
        </Text>
      </HeroShell>

      <View style={styles.ctaZone}>
        {post.download ? (
          <Cta icon="download-outline" label={post.download.label} primary onPress={() => openUrl(post.download!.url)} />
        ) : null}
        {video ? (
          <Cta
            icon="play-circle-outline"
            label="Assistir ao teste no YouTube"
            primary={!post.download}
            onPress={() => openUrl(video)}
          />
        ) : null}
        {post.download?.version ? <Text style={styles.ctaNote}>{post.download.version}</Text> : null}
        {post.download?.note ? <Text style={styles.ctaNote}>{post.download.note}</Text> : null}
      </View>

      {post.lead ? <Text style={styles.lead}>{post.lead}</Text> : null}
      <Body blocks={post.body} />

      {post.tags.length ? (
        <>
          <SectionTitle title="Tags" />
          <View style={styles.tags}>
            {post.tags.map((tag) => (
              <View key={tag} style={styles.tag}>
                <Text style={styles.tagText}>{tag}</Text>
              </View>
            ))}
          </View>
        </>
      ) : null}

      <Faq items={post.faq} />

      {related.length ? (
        <>
          <SectionTitle title="No catálogo" />
          {related.map((game) => (
            <GameRow
              key={game.videoId}
              game={game}
              onPress={() => navigation.navigate('GameDetail', { videoId: game.videoId })}
            />
          ))}
        </>
      ) : null}
    </ScrollView>
  );
}

export function GameDetailScreen({
  navigation,
  route,
}: {
  navigation: Nav;
  route: { params: { videoId: string } };
}) {
  const { catalog } = useApp();
  const game = catalog.games.find((g) => g.videoId === route.params.videoId);
  const post = catalog.posts.find((p) => p.videoId === route.params.videoId);
  if (!game)
    return (
      <View style={styles.root}>
        <EmptyState icon="game-controller-outline" title="Jogo não encontrado" subtitle="Ele pode ter saído do catálogo." />
      </View>
    );
  const video = youtubeUrl(game.videoId);
  const views = formatViews(game.views);
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 36 }}>
      <HeroShell
        videoId={game.videoId}
        label={game.title}
        onBack={() => navigation.goBack()}
        right={
          <IconButton
            icon="share-outline"
            label="Compartilhar"
            onPress={() =>
              Share.share({
                title: game.title,
                message: post
                  ? `${game.title} no Android — Hailgames\nhttps://hailgames.pages.dev/posts/${post.slug}.html`
                  : `${game.title} no Android — Hailgames\nhttps://hailgames.pages.dev/`,
              }).catch(() => undefined)
            }
          />
        }
      >
        <Text style={styles.kicker}>{game.platformOriginal.toUpperCase()}</Text>
        <Text style={styles.title}>{game.title}</Text>
        <Text style={styles.meta}>
          {[views ? `${views} visualizações` : '', /não informado/i.test(game.chipRef) ? '' : game.chipRef].filter(Boolean).join('  ·  ')}
        </Text>
      </HeroShell>

      <View style={styles.ctaZone}>
        {video ? (
          <Cta icon="play-circle-outline" label="Assistir ao teste no YouTube" primary onPress={() => openUrl(video)} />
        ) : null}
        {post ? (
          <Cta
            icon="document-text-outline"
            label="Ler o artigo completo"
            onPress={() => navigation.navigate('PostDetail', { slug: post.slug })}
          />
        ) : null}
      </View>

      <SectionTitle title="Sobre o teste" />
      <View style={styles.groupCard}>
        {game.methodKey !== 'nao-informado' && game.methodLabel ? (
          <InfoRow icon="layers-outline" label="Método" value={game.methodLabel} />
        ) : null}
        {game.chipRef && !/não informado/i.test(game.chipRef) ? (
          <InfoRow icon="hardware-chip-outline" label="Aparelho / chip" value={game.chipRef} divider />
        ) : null}
        <InfoRow icon="game-controller-outline" label="Plataforma original" value={game.platformOriginal} divider />
        {views ? <InfoRow icon="eye-outline" label="Visualizações do vídeo" value={views} divider /> : null}
      </View>
      {game.desc ? <Text style={[styles.p, styles.desc]}>{game.desc}</Text> : null}

      {game.tags.length ? (
        <>
          <SectionTitle title="Tags" />
          <View style={styles.tags}>
            {game.tags.map((tag) => (
              <View key={tag} style={styles.tag}>
                <Text style={styles.tagText}>{tag}</Text>
              </View>
            ))}
          </View>
        </>
      ) : null}
    </ScrollView>
  );
}

function InfoRow({
  icon,
  label,
  value,
  divider,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  label: string;
  value: string;
  divider?: boolean;
}) {
  return (
    <View style={[styles.infoRow, divider && styles.groupDivider]}>
      <Ionicons name={icon} size={19} color={colors.muted} />
      <View style={{ flex: 1 }}>
        <Text style={styles.infoLabel}>{label}</Text>
        <Text style={styles.infoValue}>{value}</Text>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: colors.bg },
  hero: { height: 420, backgroundColor: colors.surface, overflow: 'hidden' },
  heroTop: {
    position: 'absolute',
    left: space.md,
    right: space.md,
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  heroActions: { flexDirection: 'row', gap: 10 },
  heroText: { position: 'absolute', left: space.md, right: space.md, bottom: 16, gap: 6 },
  kicker: { color: colors.accent, fontSize: 11.5, fontWeight: '800', letterSpacing: 1.4 },
  title: { color: '#fff', fontSize: 28, fontWeight: '900', letterSpacing: -0.5, lineHeight: 33, textShadowColor: 'rgba(0,0,0,0.85)', textShadowOffset: { width: 0, height: 1 }, textShadowRadius: 6 },
  meta: { color: colors.muted, fontSize: 13.5, fontWeight: '600' },
  ctaZone: { paddingHorizontal: space.md, paddingTop: space.md, gap: 10 },
  cta: {
    minHeight: 54,
    borderRadius: radius.md,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 9,
    paddingHorizontal: 16,
  },
  ctaPrimary: { backgroundColor: colors.accent },
  ctaSecondary: { backgroundColor: colors.surface, borderWidth: StyleSheet.hairlineWidth, borderColor: colors.border },
  ctaText: { color: colors.text, fontSize: 16, fontWeight: '800', textAlign: 'center' },
  ctaNote: { color: colors.muted, fontSize: 13, lineHeight: 18 },
  pressed: { opacity: 0.8, transform: [{ scale: 0.99 }] },
  lead: {
    color: colors.text,
    fontSize: 17.5,
    lineHeight: 26,
    fontWeight: '500',
    paddingHorizontal: space.md,
    marginTop: space.lg,
  },
  body: { paddingHorizontal: space.md, gap: 12, marginTop: 6 },
  h2: { color: colors.text, fontSize: 20, fontWeight: '800', marginTop: 14, letterSpacing: -0.3 },
  p: { color: '#d9d9d4', fontSize: 16, lineHeight: 24.5 },
  desc: { paddingHorizontal: space.md, marginTop: space.md },
  list: { gap: 8 },
  listRow: { flexDirection: 'row', gap: 10 },
  bullet: { color: colors.accent, fontSize: 16, fontWeight: '800', lineHeight: 24.5, minWidth: 16 },
  linkGroup: {
    backgroundColor: colors.surface,
    borderRadius: radius.lg,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    overflow: 'hidden',
    marginTop: 6,
  },
  linkRow: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 14, minHeight: 56 },
  linkLabel: { color: colors.text, fontSize: 15, fontWeight: '700' },
  linkDesc: { color: colors.muted, fontSize: 13, marginTop: 1 },
  tags: { flexDirection: 'row', flexWrap: 'wrap', gap: 8, paddingHorizontal: space.md },
  tag: {
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: radius.pill,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  tagText: { color: colors.muted, fontSize: 13, fontWeight: '600' },
  groupCard: {
    marginHorizontal: space.md,
    backgroundColor: colors.surface,
    borderRadius: radius.lg,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    overflow: 'hidden',
  },
  groupDivider: { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: colors.border },
  faqHead: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 16, minHeight: 54 },
  faqQ: { flex: 1, color: colors.text, fontSize: 15.5, fontWeight: '700', lineHeight: 21 },
  faqA: { color: colors.muted, fontSize: 14.5, lineHeight: 21.5, paddingHorizontal: 16, paddingBottom: 16 },
  infoRow: { flexDirection: 'row', alignItems: 'center', gap: 13, padding: 15, minHeight: 58 },
  infoLabel: { color: colors.faint, fontSize: 12.5, fontWeight: '700', textTransform: 'uppercase', letterSpacing: 0.6 },
  infoValue: { color: colors.text, fontSize: 15.5, fontWeight: '600', marginTop: 2 },
});
