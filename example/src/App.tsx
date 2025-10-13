import type { LDP_Range } from '@datacomvn/lunar-date-picker';
import { configure, pickDate } from '@datacomvn/lunar-date-picker';
import { useCallback, useEffect, useState } from 'react';
import {
  ScrollView,
  StyleSheet,
  Text,
  View,
  TouchableOpacity,
} from 'react-native';
import { ButtonGroup } from './components/ButtonGroup';
import { PICKER_CONFIG } from './constants';
import type { DateRange } from './types';

export default function App() {
  const [range, setRange] = useState<DateRange | undefined>(undefined);
  const [currentTheme, setCurrentTheme] = useState<'light' | 'dark'>('light');

  useEffect(() => {
    configure(PICKER_CONFIG);
  }, []);

  const openRangePicker = useCallback(() => {
    const today = new Date();
    const nextYear = new Date();
    nextYear.setFullYear(today.getFullYear() + 1);

    const formatDate = (date: Date) => {
      const day = date.getDate().toString().padStart(2, '0');
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const year = date.getFullYear();
      return `${day}/${month}/${year}`;
    };

    const initialValue: LDP_Range | undefined = range
      ? ({
          from: formatDate(range.from),
          ...(range.to ? { to: formatDate(range.to) } : {}),
        } as LDP_Range)
      : undefined;

    pickDate({
      theme: currentTheme,
      language: 'vi',
      title: 'Chọn ngày (Range)',
      fromText: 'Ngày đi',
      toText: 'Ngày về',
      submitText: 'Xác nhận',
      notSelectedText: 'Chưa chọn',
      showHeader: true,
      mode: 'range',
      minimumDate: formatDate(today),
      maximumDate: formatDate(nextYear),
      initialValue,
      onDone: (result) => {
        console.log('🚀 ~ App ~ result:', result);
        const parseDate = (dateString: string) => {
          const [day, month, year] = dateString.split('/');
          return new Date(
            parseInt(year!, 10),
            parseInt(month!, 10) - 1,
            parseInt(day!, 10)
          );
        };
        setRange({
          from: parseDate(result.from),
          to: result.to ? parseDate(result.to) : undefined,
        });
      },
    });
  }, [range, currentTheme]);

  const toggleTheme = useCallback(() => {
    setCurrentTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
  }, []);

  const formatDateRange = useCallback(() => {
    if (!range) return 'Chọn ngày đi';
    const fromDate = range.from.toLocaleDateString();
    const toDate = range.to?.toLocaleDateString();
    return `📅 Range: ${fromDate} => ${toDate}`;
  }, [range]);

  return (
    <ScrollView style={styles.root}>
      <View style={styles.container}>
        <View style={styles.header}>
          <Text style={styles.title}>Test Lunar Date Picker</Text>
          <TouchableOpacity style={styles.themeButton} onPress={toggleTheme}>
            <Text style={styles.themeButtonText}>
              {currentTheme === 'light' ? '🌙' : '☀️'}
            </Text>
          </TouchableOpacity>
        </View>
        <Text style={styles.result}>{formatDateRange()}</Text>

        <ButtonGroup onPress={openRangePicker} />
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
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    width: '100%',
    marginBottom: 10,
  },
  title: {
    fontSize: 18,
    fontWeight: 'bold',
    flex: 1,
    textAlign: 'center',
  },
  themeButton: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: '#f0f0f0',
    alignItems: 'center',
    justifyContent: 'center',
    borderWidth: 1,
    borderColor: '#ddd',
  },
  themeButtonText: {
    fontSize: 20,
  },
  result: {
    fontSize: 16,
    marginBottom: 20,
    textAlign: 'center',
  },
});
