import type { LDP_Range } from '@datacomvn/lunar-date-picker';
import { configure, pickDate } from '@datacomvn/lunar-date-picker';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useCallback, useEffect, useState } from 'react';
import { StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { ButtonGroup } from '../components/ButtonGroup';
import { PICKER_CONFIG } from '../constants';
import type { DateRange } from '../types';
import type { RootStackParamList } from '../types/navigation';
import {
  addYearsToDateString,
  formatDateDDMMYYYY,
  getDatePartsInTimeZone,
} from '../utils';

export type HomeScreenProps = NativeStackScreenProps<
  RootStackParamList,
  'Home'
>;

export function HomeScreen({ navigation }: HomeScreenProps) {
  const [currentTheme, setCurrentTheme] = useState<'light' | 'dark'>('light');
  const [currentLanguage, setCurrentLanguage] = useState<'vi' | 'en'>('vi');
  const [range, setRange] = useState<DateRange | undefined>(undefined);
  const [selectedTimeZoneOffset, setSelectedTimeZoneOffset] = useState<
    number | undefined
  >(PICKER_CONFIG.timeZoneOffset ?? 7);

  const applyConfigWithTimeZone = useCallback((offset?: number) => {
    setSelectedTimeZoneOffset(offset);
    const config = { ...PICKER_CONFIG };
    if (offset === undefined) {
      delete config.timeZoneOffset;
    } else {
      config.timeZoneOffset = offset;
    }
    configure(config);
  }, []);

  useEffect(() => {
    applyConfigWithTimeZone(7); // Mặc định múi giờ Việt Nam GMT+7
  }, [applyConfigWithTimeZone]);

  const toggleTheme = useCallback(() => {
    setCurrentTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
  }, []);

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
        currentLanguage === 'vi' ? 'Chọn ngày (Home)' : 'Select date (Home)',
      fromText: currentLanguage === 'vi' ? 'Ngày đi' : 'From',
      toText: currentLanguage === 'vi' ? 'Ngày về' : 'To',
      submitText: currentLanguage === 'vi' ? 'Xác nhận' : 'Confirm',
      notSelectedText: currentLanguage === 'vi' ? 'Chưa chọn' : 'Not selected',
      showHeader: true,
      mode: 'single',
      minimumDate: minDateStr,
      maximumDate: maxDateStr,
      initialValue,
      onDone: (result) => {
        console.log('🚀 ~ HomeScreen ~ result:', result);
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

  const textColor = currentTheme === 'light' ? '#000' : '#fff';
  const backgroundColor = currentTheme === 'light' ? '#fff' : '#000';
  const cardBg = currentTheme === 'light' ? '#f3f4f6' : '#1f2937';

  // Lấy giờ hiện tại để hiển thị so sánh
  const now = new Date();
  const vnParts = getDatePartsInTimeZone(now, 7);
  const vnTimeStr = `${vnParts.hours
    .toString()
    .padStart(2, '0')}:${vnParts.minutes
    .toString()
    .padStart(2, '0')} ngày ${formatDateDDMMYYYY(now, 7)}`;

  const targetParts = getDatePartsInTimeZone(now, selectedTimeZoneOffset);
  const targetTimeStr = `${targetParts.hours
    .toString()
    .padStart(2, '0')}:${targetParts.minutes
    .toString()
    .padStart(2, '0')} ngày ${formatDateDDMMYYYY(now, selectedTimeZoneOffset)}`;

  return (
    <SafeAreaView style={[styles.container, { backgroundColor }]}>
      <View style={styles.header}>
        <View style={styles.placeholder} />
        <Text style={[styles.title, { color: textColor }]}>
          Lunar Date Picker
        </Text>
        <TouchableOpacity style={styles.themeButton} onPress={toggleTheme}>
          <Text style={styles.themeButtonText}>
            {currentTheme === 'light' ? '🌙' : '☀️'}
          </Text>
        </TouchableOpacity>
      </View>

      {/* Box thông tin múi giờ */}
      <View style={[styles.timezoneCard, { backgroundColor: cardBg }]}>
        <Text style={[styles.cardTitle, { color: textColor }]}>
          🌍 Cấu hình Múi giờ Test
        </Text>
        <Text style={[styles.pickerLabel, { color: textColor }]}>
          Chọn ngôn ngữ để test:
        </Text>
        <View style={styles.timezoneButtonsRow}>
          {[
            { label: 'Tiếng Việt', language: 'vi' as const },
            { label: 'English', language: 'en' as const },
          ].map((option) => (
            <TouchableOpacity
              key={option.language}
              style={[
                styles.tzBadge,
                currentLanguage === option.language && styles.tzBadgeActive,
              ]}
              onPress={() => setCurrentLanguage(option.language)}
            >
              <Text
                style={[
                  styles.tzBadgeText,
                  currentLanguage === option.language &&
                    styles.tzBadgeTextActive,
                ]}
              >
                {option.label}
              </Text>
            </TouchableOpacity>
          ))}
        </View>
        <Text style={[styles.cardText, { color: textColor }]}>
          • Múi giờ đang chọn:{' '}
          {selectedTimeZoneOffset === undefined
            ? 'Thiết bị'
            : `GMT${
                selectedTimeZoneOffset >= 0 ? '+' : ''
              }${selectedTimeZoneOffset}`}
          {selectedTimeZoneOffset === 7
            ? ' (Việt Nam - ICT)'
            : selectedTimeZoneOffset === -7
            ? ' (Mỹ - MST/PDT GMT-7)'
            : selectedTimeZoneOffset === -6
            ? ' (Mỹ - CST GMT-6)'
            : ''}
        </Text>
        <Text style={[styles.cardText, { color: textColor }]}>
          • Giờ VN (GMT+7): {vnTimeStr}
        </Text>
        {selectedTimeZoneOffset !== 7 && (
          <Text
            style={[
              styles.cardText,
              styles.emphasizedCardText,
              { color: textColor },
            ]}
          >
            • Giờ{' '}
            {selectedTimeZoneOffset === undefined
              ? 'thiết bị'
              : `GMT${
                  selectedTimeZoneOffset >= 0 ? '+' : ''
                }${selectedTimeZoneOffset}`}
            : {targetTimeStr}
          </Text>
        )}

        {/* Nút chọn nhanh múi giờ để test */}
        <Text style={[styles.pickerLabel, { color: textColor }]}>
          Chọn múi giờ để test:
        </Text>
        <View style={styles.timezoneButtonsRow}>
          {[
            { label: 'Thiết bị', offset: undefined },
            { label: 'VN (GMT+7)', offset: 7 },
            { label: 'MST (GMT-7)', offset: -7 },
            { label: 'CST (GMT-6)', offset: -6 },
            { label: 'TQ (GMT+8)', offset: 8 },
            { label: 'UTC (GMT+0)', offset: 0 },
            { label: 'NY (GMT-4)', offset: -4 },
          ].map((tz) => (
            <TouchableOpacity
              key={tz.label}
              style={[
                styles.tzBadge,
                selectedTimeZoneOffset === tz.offset && styles.tzBadgeActive,
              ]}
              onPress={() => applyConfigWithTimeZone(tz.offset)}
            >
              <Text
                style={[
                  styles.tzBadgeText,
                  selectedTimeZoneOffset === tz.offset &&
                    styles.tzBadgeTextActive,
                ]}
              >
                {tz.label}
              </Text>
            </TouchableOpacity>
          ))}
        </View>
      </View>

      <TouchableOpacity
        style={styles.navigateButton}
        onPress={() =>
          navigation.navigate('FormSheet', {
            currentTheme,
            currentLanguage,
            selectedTimeZoneOffset,
          })
        }
      >
        <Text style={styles.navigateButtonText}>📋 Mở FormSheet (Range)</Text>
      </TouchableOpacity>

      <Text
        style={[styles.result, styles.resultContainer, { color: textColor }]}
      >
        {formatDateRange()}
      </Text>
      <ButtonGroup onPress={openRangePicker} textColor={textColor} />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    width: '100%',
  },
  placeholder: {
    width: 40,
    height: 40,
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
  navigateButton: {
    marginTop: 40,
    paddingHorizontal: 24,
    paddingVertical: 12,
    borderRadius: 10,
    backgroundColor: '#007AFF',
  },
  navigateButtonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
  },
  resultContainer: {
    marginTop: 40,
  },
  result: {
    fontSize: 16,
    marginTop: 12,
    textAlign: 'center',
  },
  timezoneCard: {
    marginHorizontal: 16,
    marginTop: 16,
    padding: 16,
    borderRadius: 12,
    width: '92%',
  },
  cardTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    marginBottom: 8,
  },
  cardText: {
    fontSize: 13,
    lineHeight: 20,
    opacity: 0.85,
  },
  emphasizedCardText: {
    fontWeight: 'bold',
  },
  pickerLabel: {
    fontSize: 13,
    fontWeight: '600',
    marginTop: 10,
    marginBottom: 6,
  },
  timezoneButtonsRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  tzBadge: {
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 8,
    backgroundColor: '#e5e7eb',
  },
  tzBadgeActive: {
    backgroundColor: '#007AFF',
  },
  tzBadgeText: {
    fontSize: 12,
    fontWeight: '600',
    color: '#374151',
  },
  tzBadgeTextActive: {
    color: '#ffffff',
  },
});
