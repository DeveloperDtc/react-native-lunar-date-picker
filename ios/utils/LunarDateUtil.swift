//
//  LunarDate.swift
//  Base
//
//  Created by Datacom Vietnam on 27/09/2023.
//

import Foundation

func jdFromDate(day: Int, month: Int, year: Int) -> Int {
    let a = Int(floor(Double(((14 - month)/12))))
    let y = year + 4800 - a
    let m = month + 12*a - 3
    
    var jd = Int(day + (153*m+2)/5 + 365*y + y/4 - y/100 + y/400 - 32045)
    if (jd < 2299161) {
        jd = Int(day + (153*m+2)/5 + 365*y + y/4 - 32083)
    }
    return jd
}

func getNewMoonDay(k: Int, timeZone: Int) -> Int {
    let T: Double = Double(k)/1236.85 // Time in Julian centuries from 1900 January 0.5
    let T2: Double = T * T
    let T3: Double = T2 * T
    let dr: Double = Double.pi/180.0
    let expres1: Double = 29.53058868*Double(k)
    var Jd1: Double = 2415020.75933 + expres1 + 0.0001178*T2 - 0.000000155*T3
    Jd1 = Jd1 + 0.00033*sin((166.56 + 132.87*T - 0.009173*T2)*dr) // Mean new moon
    let M: Double = 359.2242 + 29.10535608*Double(k) - 0.0000333*T2 - 0.00000347*T3 // Sun's mean anomaly
    let Mpr: Double = 306.0253 + 385.81691806*Double(k) + 0.0107306*T2 + 0.00001236*T3 // Moon's mean anomaly
    let F = 21.2964 + 390.67050646*Double(k) - 0.0016528*T2 - 0.00000239*T3 // Moon's argument of latitude
    
    var C1: Double = (0.1734 - 0.000393*T)*sin(M*dr) + 0.0021*sin(2*dr*M)
    C1 = C1 - 0.4068*sin(Mpr*dr) + 0.0161*sin(dr*2*Mpr)
    C1 = C1 - 0.0004*sin(dr*3*Mpr)
    C1 = C1 + 0.0104*sin(dr*2*F) - 0.0051*sin(dr*(M+Mpr))
    C1 = C1 - 0.0074*sin(dr*(M-Mpr)) + 0.0004*sin(dr*(2*F+M))
    C1 = C1 - 0.0004*sin(dr*(2*F-M)) - 0.0006*sin(dr*(2*F+Mpr))
    C1 = C1 + 0.0010*sin(dr*(2*F-Mpr)) + 0.0005*sin(dr*(2*Mpr+M))
    var deltat: Double = 0.0
    if (T < -11) {
        deltat = 0.001 + 0.000839*T + 0.0002261*T2 - 0.00000845*T3 - 0.000000081*T*T3
    } else {
        deltat = -0.000278 + 0.000265*T + 0.000262*T2
    }
    let JdNew = Jd1 + C1 - deltat;
    return Int(floor((JdNew + 0.5 + Double(timeZone)/24.0)))
}

func getSunLongitude(jdn: Int, timeZone: Int) -> Int {
    let T: Double = (Double(jdn) - 2451545.5 - Double(timeZone/24)) / 36525 // Time in Julian centuries from 2000-01-01 12:00:00 GMT
    let T2 = T*T
    let dr = Double.pi/180.0 // degree to radian
    let M: Double = 357.52910 + 35999.05030*T - 0.0001559*T2 - 0.00000048*T*T2 // mean anomaly, degree
    let L0 = 280.46645 + 36000.76983*T + 0.0003032*T2 // mean longitude, degree
    var DL = (1.914600 - 0.004817*T - 0.000014*T2)*sin(dr*M)
    DL = DL + (0.019993 - 0.000101*T)*sin(dr*2*M) + 0.000290*sin(dr*3*M);
    var L = L0 + DL // true longitude, degree
    L = L*dr
    L = L - Double.pi*2*Double((Int((L/(Double.pi*2))))) // Normalize to (0, 2*PI)
    return Int(floor((L / Double.pi * 6)))
}

func getLunarMonth11(year: Int, timeZone: Int, solarCalendar: Calendar) -> Int {
    var comps = DateComponents()
    comps.day = 31
    comps.month = 12
    comps.year = year
    let date = solarCalendar.date(from: comps) ?? Date()
    
    let components: Set = [Calendar.Component.year, Calendar.Component.month, Calendar.Component.day]
    let calendarComps = solarCalendar.dateComponents(components, from: date)
    
    
    let off = jdFromDate(day: calendarComps.day ?? 0, month: calendarComps.month ?? 0, year: calendarComps.year ?? 0) - 2415021
    let k = Int(floor((Double(off) / 29.530588853)))
    var nm = getNewMoonDay(k: k, timeZone: timeZone)
    let sunLong = getSunLongitude(jdn: nm, timeZone: timeZone) // sun longitude at local midnight
    if (sunLong >= 9) {
        nm = getNewMoonDay(k: k-1, timeZone: timeZone)
    }
    return nm
}

func getLeapMonthOffset(a11: Int, timeZone: Int) -> Int {
    let k = Int(floor(((Double(a11) - 2415021.076998695) / 29.530588853 + 0.5)))
    var last = 0
    var i = 1 // We start with the month following lunar month 11
    var arc = getSunLongitude(jdn: getNewMoonDay(k: k+1, timeZone: timeZone), timeZone: timeZone)
    repeat {
        last = arc
        i += 1
        arc = getSunLongitude(jdn: getNewMoonDay(k: k+i, timeZone: timeZone), timeZone: timeZone)
    } while (arc != last && i < 14)
    return i-1;
}

func calculateLunarDate(dayNumber: Int, timeZone: Int, solarCalendar: Calendar, year: Int) -> (Int, Int, Int) {
    let k = Int(floor((Double(dayNumber) - 2415021.076998695) / 29.530588853))
    var monthStart = getNewMoonDay(k: k + 1, timeZone: timeZone)
    if (monthStart > dayNumber) {
        monthStart = getNewMoonDay(k: k, timeZone: timeZone)
    }
    
    var lunarYear = 0
    var a11 = getLunarMonth11(year: year, timeZone: timeZone, solarCalendar: solarCalendar)
    var b11 = a11
    if (a11 >= monthStart) {
        lunarYear = year
        a11 = getLunarMonth11(year: year - 1, timeZone: timeZone, solarCalendar: solarCalendar)
    } else {
        lunarYear = year + 1
        b11 = getLunarMonth11(year: year + 1, timeZone: timeZone, solarCalendar: solarCalendar)
    }
    
    let lunarDay = dayNumber - monthStart + 1
    let diff = Int(floor((Double(monthStart) - Double(a11)) / 29))
    var lunarMonth = diff + 11
    
    if (b11 - a11 > 365) {
        let leapMonthDiff = getLeapMonthOffset(a11: a11, timeZone: timeZone)
        if (diff >= leapMonthDiff) {
            lunarMonth = diff + 10
        }
    }
    
    if (lunarMonth > 12) {
        lunarMonth = lunarMonth - 12
    }
    
    if (lunarMonth >= 11 && diff < 4) {
        lunarYear -= 1
    }
    
    return (lunarYear, lunarMonth, lunarDay)
}

public func getVietnameseDate(_ date: Date) -> LunarDate {
    let solarCalendar = Calendar(identifier: .gregorian)
    let components: Set<Calendar.Component> = [.year, .month, .day]
    let calendarComps = solarCalendar.dateComponents(components, from: date)
    let day = calendarComps.day ?? 0
    let month = calendarComps.month ?? 0
    let year = calendarComps.year ?? 0
    
    let timeZone = 7
    let dayNumber = jdFromDate(day: day, month: month, year: year)
    let (lunarYear, lunarMonth, lunarDay) = calculateLunarDate(dayNumber: dayNumber, timeZone: timeZone, solarCalendar: solarCalendar, year: year)
    
    return LunarDate(day: lunarDay, month: lunarMonth, year: lunarYear)
}
