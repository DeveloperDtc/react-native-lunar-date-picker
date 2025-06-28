import { NitroModules } from 'react-native-nitro-modules';
import type { LunarDatePicker } from './LunarDatePicker.nitro';
import type { ConfigParams, PresentParams, PriceUpdateParams } from './type';

const LunarDatePickerHybridObject =
  NitroModules.createHybridObject<LunarDatePicker>('LunarDatePicker');

export function pickDate(params: PresentParams): void {
  LunarDatePickerHybridObject.present(params);
}

/**
 * bắt buộc phải config nhé
 */
export function configure(config: ConfigParams): void {
  LunarDatePickerHybridObject.configure(config);
}

export function updatePrices(params: PriceUpdateParams): void {
  LunarDatePickerHybridObject.updatePrices(params);
}

export * from './type';
