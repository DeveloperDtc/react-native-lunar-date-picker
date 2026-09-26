export type RootStackParamList = {
  Home: undefined;
  FormSheet: {
    currentTheme: 'light' | 'dark';
    currentLanguage: 'vi' | 'en';
    selectedTimeZoneOffset?: number;
  };
};
