export interface Range {
  from: number;
  to?: number;
}

export type PickerMode = 'range' | 'single';

export type Language = 'vi' | 'en';

export interface Config {
  title: string;
  textCancel: string;
  language: Language;
  mode: PickerMode;
  onDone: (result: Range) => void;
  darkTheme?: boolean;
  minimumDate?: number;
  maximumDate?: number;
  initialValue?: Range;
}
