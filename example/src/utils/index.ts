import { MOCK_API_CONFIG } from '../constants';
import type { PriceData } from '../types';

export const formatDateToString = (date: Date): string => {
  return date.toISOString().split('T')[0] || '';
};

export const generateRandomPrice = (): number => {
  return (
    Math.floor(
      Math.random() *
        (MOCK_API_CONFIG.MAX_PRICE - MOCK_API_CONFIG.MIN_PRICE + 1)
    ) + MOCK_API_CONFIG.MIN_PRICE
  );
};

export const createDateFromDaysOffset = (daysOffset: number): Date => {
  return new Date(Date.now() + daysOffset * 24 * 60 * 60 * 1000);
};

export const generateSamplePrices = (): PriceData[] => {
  const sampleDaysOffsets = [
    0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17,
  ];

  return sampleDaysOffsets.map((offset, index) => ({
    date: formatDateToString(createDateFromDaysOffset(offset)),
    price: generateRandomPrice(),
    isCheapest: index === 0, // Make first one cheapest
  }));
};
