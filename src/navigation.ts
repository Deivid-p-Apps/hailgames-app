import type { NativeStackNavigationProp } from '@react-navigation/native-stack';

export type RootStackParamList = {
  Tabs: { screen?: string } | undefined;
  PostDetail: { slug: string };
  GameDetail: { videoId: string };
  SeasonSettings: undefined;
  AppearanceSettings: undefined;
  DataSettings: undefined;
  About: undefined;
};

export type Nav = NativeStackNavigationProp<RootStackParamList>;

export type TabParamList = {
  'Início': undefined;
  'Catálogo': undefined;
  Busca: undefined;
  Ajustes: undefined;
};
