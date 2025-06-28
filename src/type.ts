export interface Range {
  from: number;
  to?: number;
}

export type PickerMode = 'range' | 'single';

export type PriceData = {
  /**
   * Format: YYYY-MM-DD
   */
  date: string;
  price: number;
  isCheapest?: boolean;
};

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
  /**
   * Prices data for calendar dates
   * - undefined/not provided: Price labels will be completely hidden
   * - empty array []: Price labels will be shown but with empty text for dates without data
   * - array with data: Price labels will be shown with actual price data
   */
  prices?: PriceData[];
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
  priceLabelColor: string;
  cheapestPriceLabelColor: string;

  monthLabelColor: string;

  backgroundColor: string;
  weekViewBackgroundColor: string;
  selectedBackgroundColor: string;
  rangeBackgroundColor: string;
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
