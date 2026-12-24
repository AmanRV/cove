package dev.amanrv.cove;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

final class DateLabel {
    static String format(long millis) {
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.setTimeInMillis(millis);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        String suffix = "th";
        if (day < 11 || day > 13) {
            switch (day % 10) {
                case 1: suffix = "st"; break;
                case 2: suffix = "nd"; break;
                case 3: suffix = "rd"; break;
            }
        }
        return new SimpleDateFormat("EEEE, MMMM d", Locale.US).format(cal.getTime()) + suffix;
    }
}
