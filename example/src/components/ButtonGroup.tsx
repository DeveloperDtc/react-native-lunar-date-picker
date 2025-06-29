import React from 'react';
import { Button, StyleSheet, Text, View } from 'react-native';
import type { PriceConfig } from '../types';

interface ButtonGroupProps {
  onPress: (config: PriceConfig) => void;
  onSinglePress: (config: PriceConfig) => void;
}

export const ButtonGroup: React.FC<ButtonGroupProps> = ({
  onPress,
  onSinglePress,
}) => (
  <View style={styles.container}>
    <Text style={styles.sectionTitle}>📅 Range Picker (Multiple Days)</Text>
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

    <Text style={styles.sectionTitle}>📍 Single Date Picker (One Day)</Text>
    <Button
      title="Single - No Prices"
      onPress={() => onSinglePress('none')}
      color="#FF6B35"
    />
    <Button
      title="Single - With Prices"
      onPress={() => onSinglePress('with-data')}
      color="#FF6B35"
    />
    <Button
      title="Single - Lazy Loading"
      onPress={() => onSinglePress('lazy-loading')}
      color="#FF6B35"
    />
  </View>
);

const styles = StyleSheet.create({
  container: {
    gap: 10,
    width: '100%',
    marginVertical: 20,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    marginTop: 15,
    marginBottom: 5,
    color: '#333',
    textAlign: 'center',
  },
});
