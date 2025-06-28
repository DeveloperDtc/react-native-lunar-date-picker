import { MOCK_API_CONFIG } from '../constants';
import { generateRandomPrice } from '../utils';
import type { PriceData } from '../types';

export const fetchPricesForMonth = async (
  month: string
): Promise<PriceData[]> => {
  console.log(`🔄 Fetching prices for month: ${month}`);

  // Simulate network delay
  const delay =
    MOCK_API_CONFIG.MIN_DELAY +
    Math.random() * (MOCK_API_CONFIG.MAX_DELAY - MOCK_API_CONFIG.MIN_DELAY);
  await new Promise((resolve) => setTimeout(resolve, delay));

  const [year, monthNum] = month.split('-').map(Number);

  if (!year || !monthNum) {
    throw new Error(`Invalid month format: ${month}`);
  }

  const daysInMonth = new Date(year, monthNum, 0).getDate();
  const numberOfPrices =
    Math.floor(
      Math.random() *
        (MOCK_API_CONFIG.MAX_PRICES_PER_MONTH -
          MOCK_API_CONFIG.MIN_PRICES_PER_MONTH +
          1)
    ) + MOCK_API_CONFIG.MIN_PRICES_PER_MONTH;

  const prices: PriceData[] = [];

  for (let i = 0; i < numberOfPrices; i++) {
    const day = Math.floor(Math.random() * daysInMonth) + 1;
    const date = `${year}-${monthNum.toString().padStart(2, '0')}-${day
      .toString()
      .padStart(2, '0')}`;

    prices.push({
      date,
      price: generateRandomPrice(),
      isCheapest: false, // Will be updated after finding the cheapest
    });
  }

  // Find the cheapest price and mark it
  if (prices.length > 0) {
    const cheapestPrice = Math.min(...prices.map((p) => p.price));
    const cheapestIndex = prices.findIndex((p) => p.price === cheapestPrice);
    if (cheapestIndex !== -1) {
      prices[cheapestIndex]!.isCheapest = true;
    }
  }

  console.log(`✅ Loaded ${prices.length} prices for month: ${month}`, prices);
  return prices;
};
