import { Button, StyleSheet, View } from 'react-native';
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
      weekdayNames: ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7'],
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
      weekdayNames: ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'],
    },
  },
  themes: {
    light: {
      backgroundColor: '#fff',
      cancelColor: '#000',
      titleColor: '#000',
      dateLabelColor: '#000',
      lunarDateLabelColor: '#000',
      weekendLabelColor: '#000',
      rangeBackgroundColor: '#000',
      monthLabelColor: '#000',
      selectedTextColor: '#000',
      specialDayLabelColor: '#ff3300',
      weekViewBackgroundColor: '#f2f2f2',
      rangeBackgroundAlpha: 0.2,
      selectedBackgroundColor: '#000',
    },
    dark: {
      backgroundColor: '#000',
      cancelColor: '#fff',
      titleColor: '#fff',
      dateLabelColor: '#fff',
      lunarDateLabelColor: '#fff',
      weekendLabelColor: '#fff',
      rangeBackgroundColor: '#fff',
      monthLabelColor: '#fff',
      selectedTextColor: '#fff',
      specialDayLabelColor: '#ff3300',
      weekViewBackgroundColor: '#f2f2f2',
      rangeBackgroundAlpha: 0.2,
      selectedBackgroundColor: '#fff',
    },
  },
  yearRangeOffset: 10,
  timeZoneOffset: 7,
});

export default function App() {
  return (
    <View style={styles.container}>
      <Button
        title="Pick Date"
        onPress={() => {
          pickDate({
            theme: 'light',
            language: 'vi',
            title: 'Chọn ngày',
            textCancel: 'Hủy',
            mode: 'range',
            initialValue: {
              from: 1750599452000,
              to: 1750611660000,
            },
            onDone: (a) => {
              console.log(a);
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
