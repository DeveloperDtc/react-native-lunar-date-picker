export type DateRange = {
  from: Date;
  to?: Date;
};

export type PriceConfig = 'none' | 'empty' | 'with-data' | 'lazy-loading';

export type DatePickerMode = 'range' | 'single';

export type PriceData = {
  date: string;
  price: number;
  isCheapest?: boolean;
};
