import { Ionicons } from '@expo/vector-icons';
import { BottomTabBarProps, createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { DarkTheme, NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { useFonts } from 'expo-font';
import { StatusBar } from 'expo-status-bar';
import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { SafeAreaProvider, useSafeAreaInsets } from 'react-native-safe-area-context';
import { SeasonalLayer } from './src/components/SeasonalLayer';
import { resolveSeason } from './src/lib/format';
import { RootStackParamList, TabParamList } from './src/navigation';
import { CatalogScreen, SearchScreen } from './src/screens/CatalogSearchScreens';
import { GameDetailScreen, PostDetailScreen } from './src/screens/DetailScreens';
import { HomeScreen } from './src/screens/HomeScreen';
import {
  AboutScreen,
  AppearanceSettingsScreen,
  DataSettingsScreen,
  SeasonSettingsScreen,
  SettingsScreen,
} from './src/screens/SettingsScreens';
import { AppProvider, queryParam, useApp } from './src/state/AppContext';
import { colors } from './src/theme';

const Tab = createBottomTabNavigator<TabParamList>();
const Stack = createNativeStackNavigator<RootStackParamList>();

const TAB_ICONS: Record<string, { active: keyof typeof Ionicons.glyphMap; idle: keyof typeof Ionicons.glyphMap }> = {
  'Início': { active: 'home', idle: 'home-outline' },
  'Catálogo': { active: 'albums', idle: 'albums-outline' },
  Busca: { active: 'search', idle: 'search-outline' },
  Ajustes: { active: 'settings', idle: 'settings-outline' },
};

const BAR_HEIGHT = 64;

function TabBar({ state, navigation }: BottomTabBarProps) {
  const insets = useSafeAreaInsets();
  const { seasonPref, particles } = useApp();
  const season = resolveSeason(seasonPref);
  const bottomPad = Math.max(insets.bottom, 8);
  return (
    <View style={styles.tabWrap}>
      {season ? (
        <SeasonalLayer season={season} particlesEnabled={particles} barHeight={BAR_HEIGHT + bottomPad} />
      ) : null}
      <View style={[styles.tabBar, { height: BAR_HEIGHT + bottomPad, paddingBottom: bottomPad }]}>
        {state.routes.map((route, i) => {
          const focused = state.index === i;
          const icons = TAB_ICONS[route.name] ?? TAB_ICONS['Início']!;
          return (
            <Pressable
              key={route.key}
              onPress={() => navigation.navigate(route.name as keyof TabParamList)}
              accessibilityRole="tab"
              accessibilityLabel={route.name}
              accessibilityState={{ selected: focused }}
              style={styles.tabItem}
            >
              <View style={[styles.tabPill, focused && styles.tabPillActive]}>
                <Ionicons
                  name={focused ? icons.active : icons.idle}
                  size={22}
                  color={focused ? colors.text : colors.faint}
                />
              </View>
              <Text style={[styles.tabLabel, focused && styles.tabLabelActive]}>{route.name}</Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

function Tabs() {
  const initial = queryParam('tab');
  return (
    <Tab.Navigator
      initialRouteName={initial && TAB_ICONS[initial] ? (initial as keyof TabParamList) : 'Início'}
      screenOptions={{ headerShown: false }}
      tabBar={(props) => <TabBar {...props} />}
    >
      <Tab.Screen name="Início" component={HomeScreen} />
      <Tab.Screen name="Catálogo" component={CatalogScreen} />
      <Tab.Screen name="Busca" component={SearchScreen} />
      <Tab.Screen name="Ajustes" component={SettingsScreen} />
    </Tab.Navigator>
  );
}

export default function App() {
  // Lote 1: carregamento da display Archivo Black (corpo segue a fonte do sistema).
  const [fontsLoaded] = useFonts({
    ArchivoBlack: require('./assets/fonts/ArchivoBlack-Regular.ttf'),
  });
  const post = queryParam('post');
  const game = queryParam('game');
  const settings = queryParam('settings');
  const initialRoute: keyof RootStackParamList = post
    ? 'PostDetail'
    : game
      ? 'GameDetail'
      : settings === 'seasons'
        ? 'SeasonSettings'
        : 'Tabs';
  if (!fontsLoaded) return null; // splash mínimo enquanto a fonte carrega
  return (
    <SafeAreaProvider>
      <AppProvider>
        <StatusBar style="light" />
        <NavigationContainer
          theme={{
            ...DarkTheme,
            colors: { ...DarkTheme.colors, background: colors.bg, card: colors.bg, text: colors.text },
          }}
        >
          <Stack.Navigator
            initialRouteName={initialRoute}
            screenOptions={{ headerShown: false, contentStyle: { backgroundColor: colors.bg } }}
          >
            <Stack.Screen name="Tabs" component={Tabs} />
            <Stack.Screen
              name="PostDetail"
              component={PostDetailScreen}
              initialParams={post ? { slug: post } : undefined}
            />
            <Stack.Screen
              name="GameDetail"
              component={GameDetailScreen}
              initialParams={game ? { videoId: game } : undefined}
            />
            <Stack.Screen name="SeasonSettings" component={SeasonSettingsScreen} />
            <Stack.Screen name="AppearanceSettings" component={AppearanceSettingsScreen} />
            <Stack.Screen name="DataSettings" component={DataSettingsScreen} />
            <Stack.Screen name="About" component={AboutScreen} />
          </Stack.Navigator>
        </NavigationContainer>
      </AppProvider>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  tabWrap: { backgroundColor: 'transparent', position: 'relative' },
  tabBar: {
    flexDirection: 'row',
    backgroundColor: colors.surfaceBar,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.border,
    paddingTop: 7,
  },
  tabItem: { flex: 1, alignItems: 'center', gap: 2, minHeight: 52 },
  // pill ativa já no token surface2 (§7 TabBar — refinamento visual completo é do lote 4)
  tabPill: { paddingHorizontal: 20, paddingVertical: 4, borderRadius: 999 },
  tabPillActive: { backgroundColor: colors.surface2 },
  tabLabel: { color: colors.faint, fontSize: 11.5, fontWeight: '600' },
  tabLabelActive: { color: colors.text },
});
