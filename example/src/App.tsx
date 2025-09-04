import type { LDP_Range } from '@datacomvn/lunar-date-picker';
import { configure, pickDate } from '@datacomvn/lunar-date-picker';
import { useCallback, useEffect, useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { ButtonGroup } from './components/ButtonGroup';
import { PICKER_CONFIG } from './constants';
import type { DateRange } from './types';

export default function App() {
  const [range, setRange] = useState<DateRange | undefined>(undefined);

  useEffect(() => {
    configure(PICKER_CONFIG);
  }, []);

  const openRangePicker = useCallback(() => {
    const today = new Date();
    const nextYear = new Date();
    nextYear.setFullYear(today.getFullYear() + 1);

    const formatDate = (date: Date) => date.toISOString().split('T')[0];

    const initialValue: LDP_Range | undefined = range
      ? ({
          from: formatDate(range.from),
          ...(range.to ? { to: formatDate(range.to) } : {}),
        } as LDP_Range)
      : undefined;

    pickDate({
      theme: 'light',
      language: 'vi',
      title: 'Chọn ngày (Range)',
      fromText: 'Ngày đi',
      toText: 'Ngày về',
      submitText: 'Xác nhận',
      notSelectedText: 'Chưa chọn',
      showHeader: true,
      mode: 'single',
      minimumDate: formatDate(today),
      maximumDate: formatDate(nextYear),
      initialValue,
      onDone: (result) => {
        console.log('🚀 ~ App ~ result:', result);
        setRange({
          from: new Date(result.from),
          to: result.to ? new Date(result.to) : undefined,
        });
      },
    });
  }, [range]);

  const formatDateRange = useCallback(() => {
    if (!range) return 'Chọn ngày đi';
    const fromDate = range.from.toLocaleDateString();
    const toDate = range.to?.toLocaleDateString();
    return `📅 Range: ${fromDate} => ${toDate}`;
  }, [range]);

  return (
    <ScrollView style={styles.root}>
      <View style={styles.container}>
        <Text style={styles.title}>Test Lunar Date Picker</Text>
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
