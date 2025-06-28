export interface Range {
  from: string; // YYYY-MM-DD
  to?: string; // YYYY-MM-DD
}

export type PickerMode = 'range' | 'single';

export type UpdateMode = 'replace' | 'merge';

export type PriceData = {
  date: string; // YYYY-MM-DD
  price: number;
  isCheapest?: boolean;
};

export type MonthPriceData = {
  month: string; // YYYY-MM
  prices: PriceData[];
};

export type PriceUpdateParams = {
  mode: UpdateMode;
  monthData?: MonthPriceData;
  allPrices?: PriceData[];
};

export type PresentParams = {
  theme: string;
  language: string;
  title: string;
  textCancel: string;
  mode: PickerMode;
  onDone: (result: Range) => void;
  minimumDate?: string; // YYYY-MM-DD
  maximumDate?: string; // YYYY-MM-DD
  initialValue?: Range;
  /**
   * Prices data for calendar dates
   * - undefined/not provided: Price labels will be completely hidden
   * - empty array []: Price labels will be shown but with empty text for dates without data
   * - array with data: Price labels will be shown with actual price data
   */
  prices?: PriceData[];

  /**
   * Callback được gọi khi một tháng mới được hiển thị trên màn hình
   * @param month - Tháng theo format "YYYY-MM" (ví dụ: "2024-01")
   *
   * Use case: Dùng để lazy load prices cho tháng đó khi user scroll
   *
   * @example
   * ```typescript
   * onMonthVisible: async (month) => {
   *   const prices = await fetchPricesForMonth(month);
   *   updatePrices({
   *     mode: 'merge',
   *     monthData: { month, prices }
   *   });
   * }
   * ```
   */
  onMonthVisible?: (month: string) => void;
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
