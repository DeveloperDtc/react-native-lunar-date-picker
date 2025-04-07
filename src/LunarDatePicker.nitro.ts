import type { HybridObject } from 'react-native-nitro-modules';
import type { Config } from './type';

export interface LunarDatePicker
  extends HybridObject<{ ios: 'swift'; android: 'kotlin' }> {
  present(config: Config): void;
}
