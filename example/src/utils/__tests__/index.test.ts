import {
  addYearsToDateString,
  formatDateDDMMYYYY,
  getDatePartsInTimeZone,
} from '../index';

describe('example date helpers', () => {
  it('formats calendar days at fixed offsets around UTC midnight', () => {
    const instant = new Date('2026-09-25T17:30:00.000Z');
    expect(formatDateDDMMYYYY(instant, 0)).toBe('25/09/2026');
    expect(formatDateDDMMYYYY(instant, 5.5)).toBe('25/09/2026');
    expect(formatDateDDMMYYYY(instant, 7)).toBe('26/09/2026');
  });

  it('adds years as calendar arithmetic for a leap day', () => {
    expect(addYearsToDateString('29/02/2024', 1)).toBe('28/02/2025');
  });

  it('uses current device rules across a daylight saving transition', () => {
    const zone = 'America/New_York';
    const zoneOffsetAt = (instant: Date) => {
      const name = new Intl.DateTimeFormat('en-US', {
        timeZone: zone,
        timeZoneName: 'shortOffset',
      })
        .formatToParts(instant)
        .find((part) => part.type === 'timeZoneName')?.value;
      const match = name?.match(/GMT([+-])(\d{1,2})(?::(\d{2}))?/);
      if (!match) throw new Error(`Unexpected timezone offset: ${name}`);
      const hours = Number(match[2]);
      const minutes = Number(match[3] ?? 0) / 60;
      return (match[1] === '-' ? -1 : 1) * (hours + minutes);
    };
    const beforeInstant = new Date('2026-03-08T06:30:00.000Z');
    const afterInstant = new Date('2026-03-08T07:30:00.000Z');
    const before = getDatePartsInTimeZone(
      beforeInstant,
      zoneOffsetAt(beforeInstant)
    );
    const after = getDatePartsInTimeZone(
      afterInstant,
      zoneOffsetAt(afterInstant)
    );

    expect(before.hours).toBe(1);
    expect(after.hours).toBe(3);
    expect(before.day).toBe(8);
    expect(after.day).toBe(8);
  });
});
