import type { LDP_Range } from '@datacomvn/lunar-date-picker';
import { pickDate } from '@datacomvn/lunar-date-picker';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useCallback, useState } from 'react';
import { StyleSheet, Text } from 'react-native';
import { ButtonGroup } from '../components/ButtonGroup';
import type { DateRange } from '../types';
import type { RootStackParamList } from '../types/navigation';
import { addYearsToDateString, formatDateDDMMYYYY } from '../utils';

export type FormSheetScreenProps = NativeStackScreenProps<
  RootStackParamList,
  'FormSheet'
>;

export function FormSheetScreen({ route }: FormSheetScreenProps) {
  const { currentTheme, currentLanguage, selectedTimeZoneOffset } =
    route.params;
  const [range, setRange] = useState<DateRange | undefined>(undefined);

  const openRangePicker = useCallback(() => {
    const now = new Date();
    const minDateStr = formatDateDDMMYYYY(now, selectedTimeZoneOffset);

    const maxDateStr = addYearsToDateString(minDateStr, 1);

    const initialValue: LDP_Range | undefined = range
      ? ({
          from: range.from,
          ...(range.to ? { to: range.to } : {}),
        } as LDP_Range)
      : undefined;

    pickDate({
      theme: currentTheme,
      language: currentLanguage,
      title:
        currentLanguage === 'vi' ? 'Chọn ngày (Range)' : 'Select date (Range)',
      fromText: currentLanguage === 'vi' ? 'Ngày đi' : 'From',
      toText: currentLanguage === 'vi' ? 'Ngày về' : 'To',
      submitText: currentLanguage === 'vi' ? 'Xác nhận' : 'Confirm',
      notSelectedText: currentLanguage === 'vi' ? 'Chưa chọn' : 'Not selected',
      showHeader: true,
      mode: 'range',
      minimumDate: minDateStr,
      maximumDate: maxDateStr,
      initialValue,
      onDone: (result) => {
        console.log('🚀 ~ FormSheetScreen ~ result:', result);
        setRange({ from: result.from, to: result.to ?? undefined });
      },
    });
  }, [range, currentTheme, currentLanguage, selectedTimeZoneOffset]);

  const formatDateRange = useCallback(() => {
    if (!range) {
      return currentLanguage === 'vi' ? 'Chưa chọn ngày' : 'No date selected';
    }
    const fromDate = range.from;
    const toDate = range.to;
    return `📅 ${fromDate} → ${toDate ?? '?'}`;
  }, [range, currentLanguage]);

  return (
    <>
      <Text style={styles.sheetTitle}>FormSheet Screen</Text>
      <Text style={styles.result}>{formatDateRange()}</Text>
      <ButtonGroup onPress={openRangePicker} textColor="black" />
    </>
  );
}

const styles = StyleSheet.create({
  sheetTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    marginTop: 20,
    marginBottom: 8,
    textAlign: 'center',
    color: 'black',
  },
  result: {
    fontSize: 16,
    marginTop: 12,
    textAlign: 'center',
    color: 'black',
  },
});
