import { I18nKeys } from '@translations/locales';
import { translate } from '@translations/translate';
import { load } from '@utils/storage';
import { StorageKey } from '@utils/storage/constants';
import dayjs from 'dayjs';
import { NativeModules, Platform } from 'react-native';
import { UnistylesRuntime } from 'react-native-unistyles';

export type LunarDatePickerConfig = {
  t18nTitle: I18nKeys;
  allowToChooseNilDate?: boolean;
  minimumDate?: Date;
  maximumDate?: Date;
  t18nDone?: I18nKeys;
  t18nCancel?: I18nKeys;
} & (RangePickerConfig | DatePickerConfig);

type RangePickerConfig = {
  mode: LunarDatePickerMode.Range;
  allowDateRangeChanges?: boolean;
  selectMonthOnHeaderTap?: boolean;
  initialValue?: RangeDate;
};

type DatePickerConfig = {
  mode: LunarDatePickerMode.Single;
  initialValue?: Date;
};

export enum LunarDatePickerMode {
  Range = 'range',
  Single = 'single',
}

export type RangeDate = {
  from: Date;
  to: Date;
};

export type ConfigNativeModule = Omit<
  LunarDatePickerConfig,
  'minimumDate' | 'maximumDate' | 'initialValue'
> & {
  minimumDate?: number;
  maximumDate?: number;
  initialValue?: number | { from: number; to: number };
};

const LINKING_ERROR =
  `The package 'react-native-lunar-date-picker' doesn't seem to be linked. Make sure: \n\n` +
  Platform.select({ ios: "- You have run 'pod install'\n", default: '' }) +
  '- You rebuilt the app after installing the package\n' +
  '- You are not using Expo Go\n';

const LunarDatePicker = NativeModules.LunarDatePicker
  ? NativeModules.LunarDatePicker
  : new Proxy(
      {},
      {
        get() {
          throw new Error(LINKING_ERROR);
        },
      },
    );

export function presentLunarDatePicker(
  config: LunarDatePickerConfig,
  handleDone?: ((value: RangeDate) => void) | ((value: Date) => void),
) {
  const dark = UnistylesRuntime.themeName === 'dark';

  const minimumDate = config.minimumDate
    ? dayjs(config.minimumDate).valueOf()
    : undefined;

  const maximumDate = config.maximumDate
    ? dayjs(config.maximumDate).valueOf()
    : undefined;

  let initialValue: number | { from: number; to: number } | undefined;
  if (config.initialValue) {
    if (config.mode === LunarDatePickerMode.Range) {
      initialValue = {
        from: dayjs(config.initialValue.from).valueOf(),
        // eslint-disable-next-line no-nested-ternary
        to: config.initialValue.to
          ? dayjs(config.initialValue.to).valueOf()
          : Platform.OS === 'android'
          ? 0
          : dayjs(config.initialValue.from).valueOf(),
      };
    } else {
      initialValue = dayjs(config.initialValue).valueOf();
    }
  }

  const _handleDone = (result: any) => {
    if (result?.from) {
      //@ts-ignore
      handleDone?.({ from: new Date(result.from), to: new Date(result.to) });
    } else {
      //@ts-ignore
      handleDone?.(new Date(result));
    }
  };

  LunarDatePicker.present(
    {
      ...config,
      title: translate(config.t18nTitle),
      textDone: config.t18nDone ? translate(config.t18nDone) : undefined,
      textCancel: translate(config.t18nCancel),
      minimumDate,
      maximumDate,
      initialValue,
      language: load(StorageKey.LANGUAGE),
      dark,
    },
    _handleDone,
    // dismissHandler,
  );
}
