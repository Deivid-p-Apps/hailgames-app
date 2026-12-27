import { Ionicons } from '@expo/vector-icons';
import { Image } from 'expo-image';
import React, { useState } from 'react';
import { Linking, Pressable, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { SeasonalLayer } from '../components/SeasonalLayer';
import { AVATAR } from '../components/ui';
import { clearCache } from '../data/repository';
import { resolveSeason, SEASON_LABEL, Season, SeasonPref } from '../lib/format';
import { Nav } from '../navigation';
import { useApp } from '../state/AppContext';
import { colors, radius, space } from '../theme';

function Row({
  icon,
  title,
  subtitle,
  onPress,
  divider,
  right,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  subtitle?: string;
  onPress?: () => void;
  divider?: boolean;
  right?: React.ReactNode;
}) {
  const content = (
    <>
      <Ionicons name={icon} size={21} color={colors.muted} />
      <View style={{ flex: 1 }}>
        <Text style={styles.rowTitle}>{title}</Text>
        {subtitle ? <Text style={styles.rowSub}>{subtitle}</Text> : null}
      </View>
      {right ?? (onPress ? <Ionicons name="chevron-forward" size={18} color={colors.muted} /> : null)}
    </>
  );
  const style = [styles.row, divider && styles.divider];
  return onPress ? (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={title}
      style={({ pressed }) => [...style, pressed && styles.pressed]}
    >
      {content}
    </Pressable>
  ) : (
    <View style={style}>{content}</View>
  );
}

function Group({ children }: { children: React.ReactNode }) {
  return <View style={styles.group}>{children}</View>;
}

function SubHeader({ title, navigation }: { title: string; navigation: Nav }) {
  const insets = useSafeAreaInsets();
  return (
    <View style={[styles.subHeader, { paddingTop: insets.top + 10 }]}>
      <Pressable
        onPress={() => navigation.goBack()}
        accessibilityRole="button"
        accessibilityLabel="Voltar"
        hitSlop={8}
        style={({ pressed }) => [styles.backBtn, pressed && styles.pressed]}
      >
        <Ionicons name="arrow-back" size={21} color={colors.text} />
      </Pressable>
      <Text style={styles.subTitle}>{title}</Text>
    </View>
  );
}

export function SettingsScreen({ navigation }: { navigation: Nav }) {
  const { seasonPref, catalog } = useApp();
  const insets = useSafeAreaInsets();
  const season = resolveSeason(seasonPref);
  const seasonLabel =
    seasonPref === 'off'
      ? 'Desativado'
      : seasonPref === 'auto'
        ? `Automático · ${season ? SEASON_LABEL[season] : ''}`
        : SEASON_LABEL[seasonPref];
  return (
    <ScrollView
      style={styles.root}
      contentContainerStyle={{ paddingTop: insets.top + 14, paddingBottom: 28 }}
    >
      <Text style={styles.screenTitle}>Ajustes</Text>
      <View style={styles.profile}>
        <Image source={AVATAR} style={styles.profileAvatar} contentFit="cover" />
        <View style={{ flex: 1 }}>
          <Text style={styles.profileName}>Hailgames</Text>
          <Text style={styles.profileSub}>Jogos de PC e console rodando no Android</Text>
        </View>
      </View>

      <Group>
        <Row
          icon="color-palette-outline"
          title="Aparência"
          subtitle="Tema escuro da marca, preto e amarelo neon"
          onPress={() => navigation.navigate('AppearanceSettings')}
        />
        <Row
          icon="snow-outline"
          title="Estações"
          subtitle={`Acúmulo sobre a barra inferior · ${seasonLabel}`}
          onPress={() => navigation.navigate('SeasonSettings')}
          divider
        />
      </Group>
      <Group>
        <Row
          icon="server-outline"
          title="Dados e cache"
          subtitle={`${catalog.posts.length} artigos · ${catalog.games.length} jogos · fonte: ${catalog.source}`}
          onPress={() => navigation.navigate('DataSettings')}
        />
        <Row
          icon="information-circle-outline"
          title="Sobre o app"
          subtitle="Versão 2.0.0 · React Native"
          onPress={() => navigation.navigate('About')}
          divider
        />
      </Group>
      <Text style={styles.groupTitle}>Comunidade</Text>
      <Group>
        <Row
          icon="logo-whatsapp"
          title="Comunidade no WhatsApp"
          subtitle="Grupo da comunidade Hail Games"
          onPress={() =>
            Linking.openURL('https://chat.whatsapp.com/E5KxPyTx827LjjDykO2hkZ').catch(() => undefined)
          }
        />
        <Row
          icon="globe-outline"
          title="Site Hail Games"
          subtitle="hailgames.pages.dev"
          divider
          onPress={() => Linking.openURL('https://hailgames.pages.dev/').catch(() => undefined)}
        />
        <Row
          icon="logo-youtube"
          title="Canal no YouTube"
          subtitle="@hail-games1"
          divider
          onPress={() => Linking.openURL('https://youtube.com/@hail-games1').catch(() => undefined)}
        />
      </Group>
    </ScrollView>
  );
}

const SEASON_OPTIONS: { key: SeasonPref; title: string; subtitle: string; icon: keyof typeof Ionicons.glyphMap }[] = [
  { key: 'auto', title: 'Automático', subtitle: 'Segue a estação do hemisfério sul', icon: 'sync-outline' },
  { key: 'inverno', title: 'Inverno', subtitle: 'Neve acumulada e flocos caindo', icon: 'snow-outline' },
  { key: 'verao', title: 'Verão', subtitle: 'Areia acumulada e brilhos dourados', icon: 'sunny-outline' },
  { key: 'outono', title: 'Outono', subtitle: 'Folhas acumuladas e caindo', icon: 'leaf-outline' },
  { key: 'primavera', title: 'Primavera', subtitle: 'Pétalas acumuladas e caindo', icon: 'flower-outline' },
  { key: 'off', title: 'Desativado', subtitle: 'Sem camada sazonal', icon: 'ban-outline' },
];

export function SeasonSettingsScreen({ navigation }: { navigation: Nav }) {
  const { seasonPref, setSeasonPref, particles, setParticles } = useApp();
  const previewSeason: Season = resolveSeason(seasonPref) ?? 'inverno';
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 28 }}>
      <SubHeader title="Estações" navigation={navigation} />
      <Text style={styles.intro}>
        A estação se acumula sobre a barra inferior e partículas caem por cima dela, sem bloquear
        o toque. No automático: dez–mar verão, mar–jun outono, jun–set inverno, set–dez primavera.
      </Text>

      {/* Prévia ao vivo */}
      <View style={styles.preview}>
        <View style={styles.previewBar}>
          {(['home', 'albums-outline', 'search-outline', 'settings'] as const).map((icon, i) => (
            <View key={icon} style={[styles.previewTab, i === 3 && styles.previewTabActive]}>
              <Ionicons name={icon} size={21} color={i === 3 ? colors.text : colors.faint} />
            </View>
          ))}
        </View>
        {seasonPref !== 'off' ? (
          <View style={styles.previewLayer}>
            <SeasonalLayer
              season={previewSeason}
              particlesEnabled={particles}
              barHeight={58}
              particleHeight={86}
              preview
            />
          </View>
        ) : (
          <Text style={styles.previewOff}>Camada desativada</Text>
        )}
      </View>

      <Group>
        {SEASON_OPTIONS.map((opt, i) => (
          <Row
            key={opt.key}
            icon={opt.icon}
            title={opt.title}
            subtitle={opt.subtitle}
            divider={i > 0}
            onPress={() => setSeasonPref(opt.key)}
            right={
              seasonPref === opt.key ? (
                <Ionicons name="checkmark-circle" size={23} color={colors.accent} />
              ) : (
                <Ionicons name="ellipse-outline" size={23} color={colors.border} />
              )
            }
          />
        ))}
      </Group>
      <Group>
        <Row
          icon="sparkles-outline"
          title="Partículas caindo"
          subtitle="Desligue para manter só o acúmulo (economiza bateria)"
          right={
            <Switch
              value={particles}
              onValueChange={setParticles}
              trackColor={{ true: colors.accent, false: colors.surface2 }}
              thumbColor={particles ? colors.onAccent : colors.muted}
              accessibilityLabel="Partículas caindo"
            />
          }
        />
      </Group>
    </ScrollView>
  );
}

export function AppearanceSettingsScreen({ navigation }: { navigation: Nav }) {
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 28 }}>
      <SubHeader title="Aparência" navigation={navigation} />
      <Text style={styles.intro}>
        O visual do Hailgames é o escuro premium da marca: preto profundo, cards de imagem inteira
        e amarelo neon como acento. É o tema principal do app.
      </Text>
      <Group>
        <Row
          icon="moon-outline"
          title="Tema escuro"
          subtitle="Sempre ativo nesta versão"
          right={<Ionicons name="checkmark-circle" size={23} color={colors.accent} />}
        />
        <Row icon="text-outline" title="Fonte do sistema" subtitle="Respeita o tamanho de fonte do aparelho" divider />
      </Group>
    </ScrollView>
  );
}

export function DataSettingsScreen({ navigation }: { navigation: Nav }) {
  const { catalog, refresh, refreshing } = useApp();
  const [cleared, setCleared] = useState(false);
  const fetched = catalog.fetchedAt
    ? new Date(catalog.fetchedAt).toLocaleString('pt-BR')
    : 'ainda não (usando dados embutidos)';
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 28 }}>
      <SubHeader title="Dados e cache" navigation={navigation} />
      <Text style={styles.intro}>
        O app abre com os dados embutidos, usa o cache local e atualiza do Supabase em segundo
        plano. Sem rede, continua útil.
      </Text>
      <Group>
        <Row icon="document-text-outline" title="Artigos" subtitle={`${catalog.posts.length} publicados`} />
        <Row icon="game-controller-outline" title="Jogos no catálogo" subtitle={`${catalog.games.length} testados`} divider />
        <Row icon="cloud-outline" title="Fonte atual" subtitle={`${catalog.source} · ${fetched}`} divider />
      </Group>
      <Group>
        <Row
          icon="refresh-outline"
          title={refreshing ? 'Atualizando…' : 'Atualizar agora'}
          subtitle="Busca artigos e catálogo mais recentes"
          onPress={refreshing ? undefined : () => void refresh()}
        />
        <Row
          icon="trash-outline"
          title="Limpar cache"
          subtitle={cleared ? 'Cache limpo. A próxima abertura busca de novo.' : 'Remove os dados guardados no aparelho'}
          divider
          onPress={() => void clearCache().then(() => setCleared(true))}
        />
      </Group>
    </ScrollView>
  );
}

export function AboutScreen({ navigation }: { navigation: Nav }) {
  return (
    <ScrollView style={styles.root} contentContainerStyle={{ paddingBottom: 28 }}>
      <SubHeader title="Sobre o app" navigation={navigation} />
      <View style={styles.aboutHead}>
        <Image source={AVATAR} style={styles.aboutAvatar} contentFit="cover" />
        <Text style={styles.profileName}>Hailgames</Text>
        <Text style={styles.profileSub}>Versão 2.0.0 · React Native + TypeScript</Text>
      </View>
      <Text style={styles.intro}>
        O site e o canal Hail Games em app nativo: artigos e catálogo de jogos de PC e console
        testados rodando no Android, sem WebView, sem anúncios e sem login. Downloads apontam
        sempre para as releases oficiais dos projetos; o app não distribui jogos, ROMs ou APKs
        modificados.
      </Text>
      <Group>
        <Row
          icon="logo-youtube"
          title="YouTube"
          subtitle="@hail-games1"
          onPress={() => Linking.openURL('https://youtube.com/@hail-games1').catch(() => undefined)}
        />
        <Row
          icon="globe-outline"
          title="Site"
          subtitle="hailgames.pages.dev"
          divider
          onPress={() => Linking.openURL('https://hailgames.pages.dev').catch(() => undefined)}
        />
        <Row
          icon="paper-plane-outline"
          title="Telegram"
          subtitle="@hailGamesCanal"
          divider
          onPress={() => Linking.openURL('https://t.me/hailGamesCanal').catch(() => undefined)}
        />
      </Group>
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
  profile: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
    margin: space.md,
    padding: 16,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
  },
  profileAvatar: { width: 58, height: 58, borderRadius: 16 },
  profileName: { color: colors.text, fontSize: 19, fontWeight: '800' },
  profileSub: { color: colors.muted, fontSize: 13.5, marginTop: 2, lineHeight: 18 },
  groupTitle: {
    color: colors.muted,
    fontSize: 13,
    fontWeight: '800',
    letterSpacing: 1,
    textTransform: 'uppercase',
    paddingHorizontal: space.md,
    marginBottom: 8,
  },
  group: {
    marginHorizontal: space.md,
    marginBottom: space.md,
    backgroundColor: colors.surface,
    borderRadius: radius.lg,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    overflow: 'hidden',
  },
  row: { flexDirection: 'row', alignItems: 'center', gap: 14, padding: 16, minHeight: 62 },
  divider: { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: colors.border },
  rowTitle: { color: colors.text, fontSize: 16, fontWeight: '700' },
  rowSub: { color: colors.muted, fontSize: 13.5, marginTop: 2, lineHeight: 18 },
  pressed: { opacity: 0.75 },
  subHeader: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingHorizontal: space.md, paddingBottom: 8 },
  backBtn: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: colors.surface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subTitle: { color: colors.text, fontSize: 24, fontWeight: '900', letterSpacing: -0.4 },
  intro: {
    color: colors.muted,
    fontSize: 15,
    lineHeight: 22,
    paddingHorizontal: space.md,
    marginVertical: space.md,
  },
  preview: {
    marginHorizontal: space.md,
    marginBottom: space.md,
    height: 170,
    borderRadius: radius.lg,
    backgroundColor: '#101012',
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.border,
    overflow: 'hidden',
    justifyContent: 'flex-end',
  },
  previewBar: {
    height: 58,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-around',
    backgroundColor: '#131315',
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.border,
  },
  previewTab: { paddingHorizontal: 18, paddingVertical: 7, borderRadius: radius.pill },
  previewTabActive: { backgroundColor: '#2c2c30' },
  previewLayer: { position: 'absolute', left: 0, right: 0, bottom: 0 },
  previewOff: { position: 'absolute', alignSelf: 'center', top: 64, color: colors.faint, fontSize: 14, fontWeight: '600' },
  aboutHead: { alignItems: 'center', gap: 6, paddingVertical: space.lg },
  aboutAvatar: { width: 92, height: 92, borderRadius: 24, marginBottom: 6 },
});
