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
    // en: {
    //   monthNames: [
    //     'January',
    //     'February',
    //     'March',
    //     'April',
    //     'May',
    //     'June',
    //     'July',
    //     'August',
    //     'September',
    //     'October',
    //     'November',
    //     'December',
    //   ],
    //   weekdayNames: ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'],
    // },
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
    },
    // dark: {
    //   backgroundColor: '#000000',
    //   cancelColor: '#ffffff',
    //   titleColor: '#ffffff',
    //   dateLabelColor: '#ffffff',
    //   lunarDateLabelColor: '#ffffff',
    //   weekendLabelColor: '#ffffff',
    //   rangeBackgroundColor: '#ffffff',
    //   monthLabelColor: '#ffffff',
    //   selectedTextColor: '#ffffff',
    //   specialDayLabelColor: '#ff3300',
    //   weekViewBackgroundColor: '#f2f2f2',
    //   selectedBackgroundColor: '#ffffff',
    // },
  },
  yearRangeOffset: 10,
  timeZoneOffset: 7,
});

export default function App() {
  const [range, setRange] = useState<{ from: Date; to?: Date } | undefined>(
    undefined
  );

  return (
    <View style={styles.container}>
      <Text>
        {!range
          ? 'Chọn ngày đi'
          : `${range?.from.toLocaleDateString()} => ${range?.to?.toLocaleDateString()}`}
      </Text>
      <Button
        title="Pick Date"
        onPress={() => {
          pickDate({
            theme: 'light',
            language: 'vi',
            title: 'Chọn ngày',
            textCancel: 'Hủy',
            mode: 'range',
            minimumDate: new Date().getTime(),
            maximumDate: new Date(
              Date.now() + 365 * 24 * 60 * 60 * 1000
            ).getTime(),
            initialValue: range
              ? {
                  from: range.from.getTime(),
                  to: range.to?.getTime(),
                }
              : undefined,
            onDone: (a) => {
              setRange({
                from: new Date(a.from),
                to: a.to ? new Date(a.to) : undefined,
              });
            },
          });
        }}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
