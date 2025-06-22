export interface Range {
  from: number;
  to?: number;
}

export type PickerMode = 'range' | 'single';

export type PresentParams = {
  theme: string;
  language: string;
  title: string;
  textCancel: string;
  mode: PickerMode;
  onDone: (result: Range) => void;
  minimumDate?: number;
  maximumDate?: number;
  initialValue?: Range;
};

/**
 * màu hex nhé
 */
export type CustomStyle = {
  titleColor: string;
  cancelColor: string;

  dateLabelColor: string;
  lunarDateLabelColor: string;
  selectedTextColor: string;
  weekendLabelColor: string;
  specialDayLabelColor: string;

  monthLabelColor: string;

  backgroundColor: string;
  weekViewBackgroundColor: string;
  selectedBackgroundColor: string;
  rangeBackgroundColor: string;
  /**
   * 0.0 - 1.0
   */
  rangeBackgroundAlpha: number;
};

export type CustomLanguage = {
  weekdayNames: string[];
  monthNames: string[];
};

export type ConfigParams = {
  themes: Record<string, CustomStyle>;
  languages: Record<string, CustomLanguage>;
  yearRangeOffset: number;
  timeZoneOffset: number;
};
