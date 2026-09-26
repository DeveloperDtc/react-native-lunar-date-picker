export const formatDateToString = (date: Date): string => {
  return date.toISOString().split('T')[0] || '';
};

export const createDateFromDaysOffset = (daysOffset: number): Date => {
  return new Date(Date.now() + daysOffset * 24 * 60 * 60 * 1000);
};

/**
 * Lấy các thông tin ngày giờ theo múi giờ chỉ định (offsetHours: ví dụ 7 cho GMT+7 Việt Nam)
 */
export const getDatePartsInTimeZone = (
  date: Date = new Date(),
  offsetHours?: number
) => {
  const useDeviceTimeZone = offsetHours === undefined;
  const targetDate = useDeviceTimeZone
    ? date
    : new Date(date.getTime() + offsetHours * 60 * 60 * 1000);
  return {
    day: useDeviceTimeZone ? targetDate.getDate() : targetDate.getUTCDate(),
    month:
      (useDeviceTimeZone ? targetDate.getMonth() : targetDate.getUTCMonth()) +
      1,
    year: useDeviceTimeZone
      ? targetDate.getFullYear()
      : targetDate.getUTCFullYear(),
    hours: useDeviceTimeZone ? targetDate.getHours() : targetDate.getUTCHours(),
    minutes: useDeviceTimeZone
      ? targetDate.getMinutes()
      : targetDate.getUTCMinutes(),
    seconds: useDeviceTimeZone
      ? targetDate.getSeconds()
      : targetDate.getUTCSeconds(),
    date: targetDate,
  };
};

/**
 * Format ngày theo định dạng DD/MM/YYYY chuẩn múi giờ chỉ định
 */
export const formatDateDDMMYYYY = (
  date: Date = new Date(),
  offsetHours?: number
): string => {
  const parts = getDatePartsInTimeZone(date, offsetHours);
  const dd = parts.day.toString().padStart(2, '0');
  const mm = parts.month.toString().padStart(2, '0');
  const yyyy = parts.year;
  return `${dd}/${mm}/${yyyy}`;
};

export const addYearsToDateString = (
  dateString: string,
  years: number
): string => {
  const [day = 1, month = 1, year = 1970] = dateString.split('/').map(Number);
  const targetYear = year + years;
  const lastDayOfMonth = new Date(Date.UTC(targetYear, month, 0)).getUTCDate();
  return `${Math.min(day, lastDayOfMonth).toString().padStart(2, '0')}/${month
    .toString()
    .padStart(2, '0')}/${targetYear}`;
};
