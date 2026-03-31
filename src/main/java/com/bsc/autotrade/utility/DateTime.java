package com.bsc.autotrade.utility;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;

import com.bsc.autotrade.constant.CommonConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Setter
@Getter
@Slf4j
public class DateTime {

	public static LocalDate systemDate;

	public static final String DATE_PATTERN = "dd/MM/yyyy";
	public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
	public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
	public static final String DATETIME_PATTERN = "dd/MM/yyyy HH:mm:ss";

	public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_PATTERN);

	// Hàm chuyển LocalDate -> String (30/01/2026)
	public static String format(LocalDate date) {
		return date != null ? date.format(DATE_FORMATTER) : null;
	}

	// Hàm chuyển LocalDateTime -> String
	public static String format(LocalDateTime dateTime) {
		return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : null;
	}

	public static String getToday() {
		return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_PATTERN));
	}

	// Hàm chuyển String -> LocalDate
	public static LocalDate parseDate(String dateStr) {
		try {
			return dateStr != null ? LocalDate.parse(dateStr, DATE_FORMATTER) : null;
		} catch (Exception e) {
			return null;
		}
	}
	public static void setSystemDate(LocalDate systemDate) {
		DateTime.systemDate = systemDate;
	}

	public static boolean isWorkingDay(LocalDate now) {
		return !now.isBefore(systemDate); // tương đương now >= fromDate
	}

	public static String getNowDateTime() {
		return LocalDateTime.now().format(DATETIME_FORMATTER);
	}
	public static boolean isActive(LocalDate fromDate) {
		//log.info("fromDate: "+ fromDate.toString() +"|| systemDate: "+ systemDate);
		if (fromDate == null || systemDate == null) {
			return false;
		}

		if (fromDate.isAfter(systemDate)) {
			return false;
		} else {
			return true;
		}
	}

	public static String normalizeTime(String input) {
		try {
			LocalTime time = LocalTime.parse(input, DateTimeFormatter.ofPattern("H:mm")); // chấp nhận 9:5, 10:7,...
			return time.format(DateTimeFormatter.ofPattern("HH:mm")); // chuẩn hóa về 2 chữ số
		} catch (Exception e) {
			throw new IllegalArgumentException("Giờ không hợp lệ: " + input);
		}
	}

	public static LocalDate parseDateWithFallback(String dateStr) {
		// Ưu tiên dùng format đang có của hệ thống
		try {
			return LocalDate.parse(dateStr, CommonConstants.DATE_FORMAT);
		} catch (Exception ignore) { /* thử fallback */ }

		// Fallback phổ biến theo output cung cấp
		DateTimeFormatter ddMMyyyy = DateTimeFormatter.ofPattern(String.valueOf(CommonConstants.DATE_FORMAT));
		try {
			return LocalDate.parse(dateStr, ddMMyyyy);
		} catch (DateTimeParseException e) {
			// Nếu vẫn lỗi, ném exception để hàm gọi log và xử lý
			throw e;
		}
	}

	public static boolean isOrderOfDay(LocalDate fromDate, LocalDate toDate) {

		if (fromDate == null || systemDate == null || toDate == null) {
			return true;
		}

		if (fromDate.equals(toDate) && toDate.equals(systemDate)) {
			return true;
		} else {
			return false;
		}

	}

	public static int compareDate(Date date, Date otherDate) {
		Calendar cal = Calendar.getInstance();
		Calendar otherCal = Calendar.getInstance();

		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);

		otherCal.setTime(otherDate);
		otherCal.set(Calendar.HOUR_OF_DAY, 0);
		otherCal.set(Calendar.MINUTE, 0);
		otherCal.set(Calendar.SECOND, 0);
		otherCal.set(Calendar.MILLISECOND, 0);

		return cal.compareTo(otherCal);
	}


}
