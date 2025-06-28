import { useEffect, useState } from 'react';
import { Button, StyleSheet, Text, View } from 'react-native';
import {
  configure,
  pickDate,
  updatePrices,
} from 'react-native-lunar-date-picker';

configure({
  languages: {
    vi: {
      monthNames: [
        'Tháng 1',
        'Tháng 2',
        'Tháng 3',
        'Tháng 4',
        'Tháng 5',
        'Tháng 6',
        'Tháng 7',
        'Tháng 8',
        'Tháng 9',
        'Tháng 10',
        'Tháng 11',
        'Tháng 12',
      ],
      weekdayNames: ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'],
    },
    en: {
      monthNames: [
        'January',
        'February',
        'March',
        'April',
        'May',
        'June',
        'July',
        'August',
        'September',
        'October',
        'November',
        'December',
      ],
      weekdayNames: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    },
  },
  themes: {
    light: {
      backgroundColor: '#ffffff',
      cancelColor: '#2563EB',
      titleColor: '#000000',
      dateLabelColor: '#030712',
      lunarDateLabelColor: '#6B7280',
      weekendLabelColor: '#E27B00',
      rangeBackgroundColor: '#EFF6FF',
      monthLabelColor: '#030712',
      selectedTextColor: '#FFFFFF',
      specialDayLabelColor: '#ff3300',
      weekViewBackgroundColor: '#F3F4F6',
      selectedBackgroundColor: '#3B82F6',
      cheapestPriceLabelColor: '#00b300',
      priceLabelColor: '#ff9933',
    },
    dark: {
      backgroundColor: '#000000',
      cancelColor: '#ffffff',
      titleColor: '#ffffff',
      dateLabelColor: '#ffffff',
      lunarDateLabelColor: '#ffffff',
      weekendLabelColor: '#ff3300',
      rangeBackgroundColor: '#00264d',
      monthLabelColor: '#ffffff',
      selectedTextColor: '#000000',
      specialDayLabelColor: '#ff3300',
      weekViewBackgroundColor: '#000000',
      selectedBackgroundColor: '#3399ff',
      cheapestPriceLabelColor: '#00b300',
      priceLabelColor: '#ff9933',
    },
  },
  yearRangeOffset: 2,
  timeZoneOffset: 7,
});

export default function App() {
  const [range, setRange] = useState<{ from: Date; to?: Date } | undefined>(
    undefined
  );
  const [priceConfig, setPriceConfig] = useState<
    'none' | 'empty' | 'with-data'
  >('none');

  // Helper function to format Date to YYYY-MM-DD string
  const formatDateToString = (date: Date): string => {
    const isoString = date.toISOString();
    const datePart = isoString.split('T')[0];
    return datePart || isoString.substring(0, 10); // Fallback just in case
  };

  const handleDatePick = (priceConfig: 'none' | 'empty' | 'with-data') => {
    const baseConfig = {
      theme: 'light' as const,
      language: 'vi' as const,
      title: 'Chọn ngày',
      textCancel: 'Hủy',
      mode: 'range' as const,
      minimumDate: new Date().getTime(),
      maximumDate: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).getTime(),
      initialValue: range
        ? {
            from: range.from.getTime(),
            to: range.to?.getTime(),
          }
        : undefined,
      onDone: (a: any) => {
        setRange({
          from: new Date(a.from),
          to: a.to ? new Date(a.to) : undefined,
        });
      },
    };

    const configs = {
      // Không truyền prices - ẩn hoàn toàn price labels
      'none': baseConfig,

      // Truyền mảng rỗng - hiển thị price labels nhưng text rỗng
      'empty': {
        ...baseConfig,
        prices: [],
      },

      // Truyền có dữ liệu - hiển thị price labels với data
      'with-data': {
        ...baseConfig,
        prices: [
          {
            date: formatDateToString(new Date()), // Today
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
            isCheapest: true,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 24 * 60 * 60 * 1000)
            ), // Tomorrow
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 2 * 24 * 60 * 60 * 1000)
            ), // Day after tomorrow
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
            ), // Next week
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 3 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 4 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 5 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 6 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 8 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 9 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 10 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 11 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 12 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 13 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 14 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 15 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 16 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(Date.now() + 17 * 24 * 60 * 60 * 1000)
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
        ],
      },
    };

    pickDate(configs[priceConfig]);
    setPriceConfig(priceConfig);
  };

  useEffect(() => {
    let timeId: NodeJS.Timeout;
    if (priceConfig === 'empty') {
      timeId = setInterval(() => {
        updatePrices([
          // { date: new Date().getTime(), price: 100_000, isCheapest: true },
          {
            date: formatDateToString(
              new Date(
                Date.now() +
                  Math.floor(Math.random() * 30) * 24 * 60 * 60 * 1000
              )
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(
                Date.now() +
                  Math.floor(Math.random() * 30) * 24 * 60 * 60 * 1000
              )
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: formatDateToString(
              new Date(
                Date.now() +
                  Math.floor(Math.random() * 30) * 24 * 60 * 60 * 1000
              )
            ),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
        ]);
      }, 3000);
    }

    return () => {
      if (timeId !== undefined) clearInterval(timeId);
    };
  }, [priceConfig]);

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Test Price Display Logic</Text>
      <Text style={styles.result}>
        {!range
          ? 'Chọn ngày đi'
          : `${range?.from.toLocaleDateString()} => ${range?.to?.toLocaleDateString()}`}
      </Text>

      <View style={styles.buttonContainer}>
        <Button
          title="No Prices (ẩn price labels)"
          onPress={() => handleDatePick('none')}
        />

        <Button
          title="Empty Prices (hiện labels, text rỗng)"
          onPress={() => handleDatePick('empty')}
        />

        <Button
          title="With Prices (hiện labels với data)"
          onPress={() => handleDatePick('with-data')}
        />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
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
    marginBottom: 30,
    textAlign: 'center',
  },
  buttonContainer: {
    gap: 15,
    width: '100%',
  },
});
