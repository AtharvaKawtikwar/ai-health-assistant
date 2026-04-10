package com.aihealthassistant.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final SimpleDateFormat API_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private DateUtils() {
    }

    public static String today() {
        return API_DATE.format(new Date());
    }

    public static String daysAgo(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -days);
        return API_DATE.format(calendar.getTime());
    }
}
