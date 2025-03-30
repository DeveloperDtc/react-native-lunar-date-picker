import { useState } from 'react';
import { Button, StyleSheet, Text, View } from 'react-native';
import { pickDate, type Range } from 'react-native-lunar-date-picker';

export default function App() {
  const [result, setResult] = useState<Range | null>(null);

  return (
    <View style={styles.container}>
      <Text>{`${result?.from} - ${result?.to}`}</Text>
      <Button
        title="pick date"
        onPress={() => {
          pickDate({
            language: 'vi',
            mode: 'range',
            textCancel: 'Đóng',
            title: 'Chọn khoảng thời gian',
            onDone: setResult,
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
