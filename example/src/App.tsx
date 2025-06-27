import { useState } from 'react';
import { Button, StyleSheet, Text, View } from 'react-native';
import { configure, pickDate } from 'react-native-lunar-date-picker';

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
      weekendLabelColor: '#ffffff',
      rangeBackgroundColor: '#ffffff',
      monthLabelColor: '#ffffff',
      selectedTextColor: '#ffffff',
      specialDayLabelColor: '#ff3300',
      weekViewBackgroundColor: '#f2f2f2',
      selectedBackgroundColor: '#ffffff',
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
  // const [priceConfig, setPriceConfig] = useState<
  //   'none' | 'empty' | 'with-data'
  // >('none');

  const handleDatePick = (priceConfig: 'none' | 'empty' | 'with-data') => {
    const baseConfig = {
      theme: 'light' as const,
      language: 'en' as const,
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
            date: new Date().getTime(),
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
            isCheapest: true,
          },
          {
            date: new Date().getTime() + 24 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 2 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 7 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 3 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 4 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 5 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 6 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 8 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 9 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 10 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 11 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 12 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 13 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 14 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 15 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 16 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
          {
            date: new Date().getTime() + 24 * 17 * 60 * 60 * 1000,
            price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
          },
        ],
      },
    };

    pickDate(configs[priceConfig]);
    // setPriceConfig(priceConfig);
  };

  // useEffect(() => {
  //   let timeId: NodeJS.Timeout;
  //   if (priceConfig === 'with-data') {
  //     timeId = setInterval(() => {
  //       updatePrices([
  //         // { date: new Date().getTime(), price: 100_000, isCheapest: true },
  //         {
  //           date:
  //             new Date().getTime() +
  //             (24 * Math.floor(Math.random() * 30) + 1) * 60 * 60 * 1000,
  //           price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
  //         },
  //         {
  //           date:
  //             new Date().getTime() +
  //             (24 * Math.floor(Math.random() * 30) + 1) * 60 * 60 * 1000,
  //           price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
  //         },
  //         {
  //           date:
  //             new Date().getTime() +
  //             (24 * Math.floor(Math.random() * 30) + 1) * 60 * 60 * 1000,
  //           price: Math.floor(Math.random() * (10000000 - 100000 + 1)) + 100000,
  //         },
  //       ]);
  //     }, 3000);
  //   }

  //   return () => {
  //     if (timeId !== undefined) clearInterval(timeId);
  //   };
  // }, [priceConfig]);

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
