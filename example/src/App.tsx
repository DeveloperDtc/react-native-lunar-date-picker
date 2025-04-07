import { Button, StyleSheet, View } from 'react-native';
import { pickDate } from 'react-native-lunar-date-picker';

export default function App() {
  return (
    <View style={styles.container}>
      <Button
        title="Pick Date"
        onPress={() => {
          pickDate({
            language: 'en',
            title: 'Select Date',
            textCancel: 'Cancel',
            mode: 'range',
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
