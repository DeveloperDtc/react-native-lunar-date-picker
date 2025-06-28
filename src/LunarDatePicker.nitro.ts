import type { HybridObject } from 'react-native-nitro-modules';
import type { ConfigParams, PresentParams, PriceUpdateParams } from './type';

export interface LunarDatePicker
  extends HybridObject<{ ios: 'swift'; android: 'kotlin' }> {
  present(params: PresentParams): void;

  configure(config: ConfigParams): void;

  updatePrices(params: PriceUpdateParams): void;
}
