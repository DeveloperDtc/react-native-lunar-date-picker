jest.mock('react-native', () => ({
  Image: {
    resolveAssetSource: jest.fn((source) => ({ ...source, resolved: true })),
  },
}));

jest.mock('react-native-nitro-modules', () => {
  const hybrid = { present: jest.fn(), configure: jest.fn() };
  return {
    NitroModules: { createHybridObject: jest.fn(() => hybrid) },
    __hybrid: hybrid,
  };
});

import { configure } from '../index';

const { __hybrid: hybrid } = require('react-native-nitro-modules');

const makeConfig = (timeZoneOffset?: number) => ({
  themes: {},
  languages: {},
  yearRangeOffset: 20,
  showSubmitButton: true,
  fromImage: { uri: 'from.png', width: 48, height: 32, scale: 2 },
  toImage: { uri: 'to.png', width: 64, height: 40, scale: 3 },
  closeImage: { uri: 'close.png', width: 20, height: 20, scale: 1 },
  ...(timeZoneOffset === undefined ? {} : { timeZoneOffset }),
});

describe('configure', () => {
  beforeEach(() => {
    hybrid.configure.mockClear();
  });

  it.each([0, -4, 4, 5, 5.5, 5.75, 7])(
    'passes explicit timeZoneOffset %s through unchanged',
    (timeZoneOffset) => {
      configure(makeConfig(timeZoneOffset));
      const resolved = hybrid.configure.mock.calls[0]![0];
      expect(resolved.timeZoneOffset).toBe(timeZoneOffset);
    }
  );

  it('keeps the device-zone choice when timeZoneOffset is omitted or undefined', () => {
    const withoutOffset = makeConfig();
    configure(withoutOffset);
    const omitted = hybrid.configure.mock.calls[0]![0];
    expect(omitted).not.toHaveProperty('timeZoneOffset');

    configure({ ...withoutOffset, timeZoneOffset: undefined });
    const undefinedOffset = hybrid.configure.mock.calls[1]![0];
    expect(undefinedOffset.timeZoneOffset).toBeUndefined();
  });

  it('retains resolved asset dimensions and scale for all native assets', () => {
    configure(makeConfig());
    const resolved = hybrid.configure.mock.calls[0]![0];

    expect(resolved.fromImage).toEqual({
      uri: 'from.png',
      width: 48,
      height: 32,
      scale: 2,
      resolved: true,
    });
    expect(resolved.toImage).toEqual({
      uri: 'to.png',
      width: 64,
      height: 40,
      scale: 3,
      resolved: true,
    });
    expect(resolved.closeImage).toEqual({
      uri: 'close.png',
      width: 20,
      height: 20,
      scale: 1,
      resolved: true,
    });
  });
});
