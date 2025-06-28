# @datacomvn/lunar-date-picker

[![npm version](https://badge.fury.io/js/@datacomvn%2Flunar-date-picker.svg)](https://www.npmjs.com/package/@datacomvn/lunar-date-picker)
[![npm downloads](https://img.shields.io/npm/dm/@datacomvn/lunar-date-picker.svg)](https://www.npmjs.com/package/@datacomvn/lunar-date-picker)
[![MIT License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A powerful and feature-rich React Native lunar date picker component built with Nitro Modules, providing native performance for both iOS and Android platforms.

## ✨ Features

- 🌙 **Lunar calendar support** - Display both solar and lunar dates
- 📱 **Cross-platform** - Works seamlessly on iOS and Android
- ⚡ **High performance** - Built with Nitro Modules for native performance
- 🎨 **Customizable themes** - Light/dark themes with full customization
- 🌍 **Multi-language support** - Vietnamese, English, and extensible for other languages
- 📅 **Flexible date selection** - Single date or date range selection
- 💰 **Price integration** - Display prices for specific dates with highlighting
- 🔄 **Lazy loading** - Efficient price loading with month visibility callbacks
- 🎯 **Smart updates** - Replace or merge price data without full re-render

## 📦 Installation

```sh
npm install @datacomvn/lunar-date-picker react-native-nitro-modules
# or
yarn add @datacomvn/lunar-date-picker react-native-nitro-modules
```

> **Note:** `react-native-nitro-modules` is required as this library relies on [Nitro Modules](https://nitro.margelo.com/) for native performance.

## 🚀 Quick Start

### 1. Configure the picker (Required)

```javascript
import { configure } from '@datacomvn/lunar-date-picker';

const pickerConfig = {
  languages: {
    vi: {
      monthNames: ['Tháng 1', 'Tháng 2', /* ... */],
      weekdayNames: ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'],
    },
    en: {
      monthNames: ['January', 'February', /* ... */],
      weekdayNames: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    },
  },
  themes: {
    light: {
      backgroundColor: '#ffffff',
      titleColor: '#000000',
      dateLabelColor: '#030712',
      selectedBackgroundColor: '#3B82F6',
      // ... other theme colors
    },
  },
  yearRangeOffset: 2,
  timeZoneOffset: 7,
};

// Configure once in your app initialization
configure(pickerConfig);
```

### 2. Basic usage

```javascript
import { pickDate } from '@datacomvn/lunar-date-picker';

const openDatePicker = () => {
  pickDate({
    theme: 'light',
    language: 'vi',
    title: 'Chọn ngày',
    textCancel: 'Hủy',
    mode: 'range', // or 'single'
    onDone: (result) => {
      console.log('Selected range:', result);
      // result: { from: timestamp, to?: timestamp }
    },
  });
};
```

## 📚 API Reference

### Functions

#### `configure(config: ConfigParams): void`

Configure the picker with themes, languages, and global settings. **Must be called before using the picker.**

#### `pickDate(params: PresentParams): void`

Display the date picker with specified configuration.

#### `updatePrices(params: PriceUpdateParams): void`

Update price data for the calendar. Supports both full replacement and partial updates.

### Types

#### `PresentParams`

```typescript
interface PresentParams {
  theme: string;                    // Theme key from configuration
  language: string;                 // Language key from configuration
  title: string;                    // Picker title
  textCancel: string;              // Cancel button text
  mode: 'range' | 'single';        // Selection mode
  onDone: (result: Range) => void; // Selection callback
  minimumDate?: number;            // Minimum selectable date (timestamp)
  maximumDate?: number;            // Maximum selectable date (timestamp)
  initialValue?: Range;            // Initial selected range
  prices?: PriceData[];            // Price data for dates
  onMonthVisible?: (month: string) => void; // Month visibility callback
}
```

#### `PriceData`

```typescript
interface PriceData {
  date: string;        // Date in YYYY-MM-DD format
  price: number;       // Price value
  isCheapest?: boolean; // Highlight as cheapest price
}
```

#### `PriceUpdateParams`

```typescript
interface PriceUpdateParams {
  mode: 'replace' | 'merge';     // Update mode
  monthData?: MonthPriceData;    // For partial month updates
  allPrices?: PriceData[];       // For full replacement
}

interface MonthPriceData {
  month: string;        // Month in YYYY-MM format
  prices: PriceData[];  // Price data for the month
}
```

## 🎯 Advanced Usage

### Price Integration

Display prices for specific dates with special highlighting:

```javascript
const priceData = [
  { date: '2024-01-15', price: 1500000, isCheapest: true },
  { date: '2024-01-16', price: 2000000 },
  { date: '2024-01-17', price: 1800000 },
];

pickDate({
  // ... other config
  prices: priceData,
});
```

### Lazy Loading with `onMonthVisible`

Efficiently load prices only when months become visible:

```javascript
const handleMonthVisible = async (month) => {
  console.log(`Loading prices for ${month}`); // e.g., "2024-01"
  
  // Fetch prices from your API
  const prices = await fetchPricesForMonth(month);
  
  // Update prices for this specific month
  updatePrices({
    mode: 'merge',
    monthData: { month, prices }
  });
};

pickDate({
  // ... other config
  prices: [], // Start with empty prices
  onMonthVisible: handleMonthVisible,
});
```

### Dynamic Price Updates

Update prices without closing the picker:

```javascript
// Replace all prices
updatePrices({
  mode: 'replace',
  allPrices: newPriceData,
});

// Add/update prices for specific month
updatePrices({
  mode: 'merge',
  monthData: {
    month: '2024-01',
    prices: monthPrices,
  },
});
```

### Theme Customization

```javascript
const customTheme = {
  backgroundColor: '#ffffff',
  cancelColor: '#2563EB',
  titleColor: '#000000',
  dateLabelColor: '#030712',
  lunarDateLabelColor: '#6B7280',
  selectedTextColor: '#FFFFFF',
  weekendLabelColor: '#E27B00',
  specialDayLabelColor: '#ff3300',
  rangeBackgroundColor: '#EFF6FF',
  monthLabelColor: '#030712',
  weekViewBackgroundColor: '#F3F4F6',
  selectedBackgroundColor: '#3B82F6',
  priceLabelColor: '#ff9933',
  cheapestPriceLabelColor: '#00b300',
};

configure({
  themes: {
    custom: customTheme,
  },
  // ... other config
});
```

## 🏃‍♂️ Running the Example

The example app demonstrates all features including lazy loading:

```sh
cd example
npm install
# iOS
npx react-native run-ios
# Android
npx react-native run-android
```

## 🛠️ Development

```sh
# Install dependencies
yarn install

# Generate native code
yarn nitrogen

# Build the library
yarn prepare

# Run tests
yarn test

# Lint code
yarn lint

# Run example app
yarn example ios
yarn example android
```

## 🤝 Contributing

See the [contributing guide](CONTRIBUTING.md) to learn how to contribute to the repository and the development workflow.

## 📄 License

MIT © [Datacom Vietnam](https://github.com/DeveloperDtc)

---

Built with ❤️ by [Datacom Vietnam](https://github.com/DeveloperDtc) using [Nitro Modules](https://nitro.margelo.com/)
