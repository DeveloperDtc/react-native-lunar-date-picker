import React from 'react';
import { Button, StyleSheet, View } from 'react-native';
import type { PriceConfig } from '../types';

interface ButtonGroupProps {
  onPress: (config: PriceConfig) => void;
}

export const ButtonGroup: React.FC<ButtonGroupProps> = ({ onPress }) => (
  <View style={styles.container}>
    <Button
      title="No Prices (ẩn price labels)"
      onPress={() => onPress('none')}
    />
    <Button
      title="Empty Prices (hiện labels, text rỗng)"
      onPress={() => onPress('empty')}
    />
    <Button
      title="With Prices (hiện labels với data)"
      onPress={() => onPress('with-data')}
    />
    <Button
      title="🚀 NEW: Lazy Loading (load on scroll)"
      onPress={() => onPress('lazy-loading')}
      color="#4CAF50"
    />
  </View>
);

const styles = StyleSheet.create({
  container: {
    gap: 10,
    width: '100%',
    marginVertical: 20,
  },
});
