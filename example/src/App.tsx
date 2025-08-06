import {
  configure,
  pickDate,
  updatePrices,
} from '@datacomvn/lunar-date-picker';
import { useCallback, useEffect, useState } from 'react';
import { Alert, ScrollView, StyleSheet, Text, View } from 'react-native';

// Imports
import { ButtonGroup } from './components/ButtonGroup';
import { InstructionsPanel } from './components/InstructionsPanel';
import { LazyLoadingStatus } from './components/LazyLoadingStatus';
import { PICKER_CONFIG, UPDATE_INTERVAL } from './constants';
import { useMonthLoading } from './hooks/useMonthLoading';
import { fetchPricesForMonth } from './services/mockApi';
import type { DateRange, PriceConfig } from './types';
import {
  createDateFromDaysOffset,
  formatDateToString,
  generateRandomPrice,
  generateSamplePrices,
} from './utils';

export default function App() {
  const [range, setRange] = useState<DateRange | undefined>(undefined);
  const [singleDate, setSingleDate] = useState<Date | undefined>(undefined);
  const [priceConfig, setPriceConfig] = useState<PriceConfig>('none');
  const monthLoading = useMonthLoading();

  // Initialize picker configuration with custom debounce delay
  useEffect(() => {
    configure(PICKER_CONFIG);
  }, []);

  const handleMonthVisible = useCallback(
    async (month: string) => {
      console.log(`👀 Month became visible: ${month}`);

      monthLoading.updateVisibleMonths(month);

      if (monthLoading.isMonthProcessed(month)) {
        console.log(`⏭️ Month ${month} already loaded/loading, skipping...`);
        return;
      }

      monthLoading.addLoadingMonth(month);

      try {
        const prices = await fetchPricesForMonth(month);

        updatePrices({
          month,
          prices,
        });

        monthLoading.addLoadedMonth(month);
        console.log(
          `🎉 Successfully loaded and updated prices for month: ${month}`
        );
      } catch (error) {
        console.error(`❌ Failed to load prices for month ${month}:`, error);
        Alert.alert('Error', `Failed to load prices for ${month}`);
      } finally {
        monthLoading.removeLoadingMonth(month);
      }
    },
    [monthLoading]
  );

  const createBaseConfig = useCallback(
    (mode: 'range' | 'single' = 'range') => {
      const today = new Date();
      const nextYear = new Date();
      nextYear.setFullYear(today.getFullYear() + 1);

      const lastYear = new Date();
      lastYear.setFullYear(today.getFullYear() - 1);

      // Format dates as YYYY-MM-DD
      const formatDate = (date: Date) => {
        return date.toISOString().split('T')[0];
      };

      if (mode === 'single') {
        return {
          theme: 'light' as const,
          language: 'vi' as const,
          title: 'Chọn ngày (Single)',
          textCancel: 'Hủy',
          mode: 'single' as const,
          minimumDate: formatDate(lastYear),
          maximumDate: formatDate(today),
          // minimumDate: formatDate(today),
          // maximumDate: formatDate(nextYear),
          initialValue: singleDate
            ? {
                from: singleDate.toISOString().split('T')[0],
              }
            : undefined,
          onDone: (result: any) => {
            setSingleDate(new Date(result.from));
          },
        };
      }

      return {
        theme: 'light' as const,
        language: 'vi' as const,
        title: 'Chọn ngày (Range)',
        textCancel: 'Hủy',
        mode: 'range' as const,
        minimumDate: formatDate(today),
        maximumDate: formatDate(nextYear),
        initialValue: range
          ? {
              from: range.from.toISOString().split('T')[0],
              to: range.to?.toISOString().split('T')[0],
            }
          : undefined,
        onDone: (result: any) => {
          setRange({
            from: new Date(result.from),
            to: result.to ? new Date(result.to) : undefined,
          });
        },
        onSelectFromDate: (date: string, currentlyVisibleMonths: string[]) => {
          console.log('onSelectFromDate called:', {
            date,
            currentlyVisibleMonths,
          });
        },
      };
    },
    [range, singleDate]
  );

  const createPickerConfigs = useCallback(
    (mode: 'range' | 'single' = 'range') => {
      const baseConfig = createBaseConfig(mode);

      return {
        'none': baseConfig,
        'empty': { ...baseConfig, prices: [] },
        'with-data': { ...baseConfig, prices: generateSamplePrices() },
        'lazy-loading': {
          ...baseConfig,
          prices: [],
          onMonthVisible: handleMonthVisible,
        },
      };
    },
    [createBaseConfig, handleMonthVisible]
  );

  const handleDatePick = useCallback(
    (configType: PriceConfig) => {
      const configs = createPickerConfigs('range');

      if (configType === 'lazy-loading') {
        monthLoading.resetState();
        console.log('🚀 Starting range lazy loading session...');
      }

      // @ts-ignore
      pickDate(configs[configType]);
      setPriceConfig(configType);
    },
    [createPickerConfigs, monthLoading]
  );

  const handleSingleDatePick = useCallback(
    (configType: PriceConfig) => {
      const configs = createPickerConfigs('single');

      if (configType === 'lazy-loading') {
        monthLoading.resetState();
        console.log('🚀 Starting single date lazy loading session...');
      }

      // @ts-ignore
      pickDate(configs[configType]);
      setPriceConfig(configType);
    },
    [createPickerConfigs, monthLoading]
  );

  // Periodic price updates for empty config
  useEffect(() => {
    if (priceConfig !== 'empty') return;

    const interval = setInterval(() => {
      const randomPrices = Array.from({ length: 3 }, () => ({
        date: formatDateToString(
          createDateFromDaysOffset(Math.floor(Math.random() * 30))
        ),
        price: generateRandomPrice(),
      }));

      updatePrices({
        month: '2025-07',
        prices: randomPrices,
      });
    }, UPDATE_INTERVAL);

    return () => clearInterval(interval);
  }, [priceConfig]);

  const formatDateRange = useCallback(() => {
    if (singleDate) {
      return `📍 Single: ${singleDate.toLocaleDateString()}`;
    }
    if (!range) return 'Chọn ngày đi';
    const fromDate = range.from.toLocaleDateString();
    const toDate = range.to?.toLocaleDateString() || fromDate;
    return `📅 Range: ${fromDate} => ${toDate}`;
  }, [range, singleDate]);

  return (
    <ScrollView style={styles.root}>
      <View style={styles.container}>
        <Text style={styles.title}>Test Lunar Date Picker</Text>
        <Text style={styles.result}>{formatDateRange()}</Text>

        {priceConfig === 'lazy-loading' && (
          <LazyLoadingStatus
            loadedMonths={monthLoading.loadedMonths}
            loadingMonths={monthLoading.loadingMonths}
            visibleMonths={monthLoading.visibleMonths}
          />
        )}

        <ButtonGroup
          onPress={handleDatePick}
          onSinglePress={handleSingleDatePick}
        />

        {priceConfig === 'lazy-loading' && <InstructionsPanel />}
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  root: { paddingVertical: 60 },
  container: {
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  title: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
  },
  result: {
    fontSize: 16,
    marginBottom: 20,
    textAlign: 'center',
  },
});
