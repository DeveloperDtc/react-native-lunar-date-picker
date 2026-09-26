import { Image, type ImageSourcePropType } from 'react-native';
import { NitroModules } from 'react-native-nitro-modules';
import type { LunarDatePicker } from './LunarDatePicker.nitro';
import type {
  LDP_ConfigParams,
  LDP_NativeAssetSource,
  LDP_PresentParams,
} from './type';

const LunarDatePickerHybridObject =
  NitroModules.createHybridObject<LunarDatePicker>('LunarDatePicker');

const resolveAsset = (source: ImageSourcePropType): LDP_NativeAssetSource => {
  return Image.resolveAssetSource(source) as LDP_NativeAssetSource;
};

export function pickDate(params: LDP_PresentParams): void {
  LunarDatePickerHybridObject.present(params);
}

/**
 * Optional global configuration. Without it, the picker uses the device time zone.
 */
export function configure(config: LDP_ConfigParams): void {
  const resolvedConfig = {
    ...config,
    fromImage: resolveAsset(config.fromImage),
    toImage: resolveAsset(config.toImage),
    closeImage: resolveAsset(config.closeImage),
  };
  LunarDatePickerHybridObject.configure(resolvedConfig);
}

export * from './type';
