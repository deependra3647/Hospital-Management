package util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateValidator {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    
    static {
        DATE_FORMAT.setLenient(false); // Strict date parsing
    }
    
    public static boolean isValidDate(String dateString) {
        try {
            Date date = DATE_FORMAT.parse(dateString);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
    
    public static boolean isFutureDate(String dateString) {
        try {
            Date inputDate = DATE_FORMAT.parse(dateString);
            Date today = new Date();
            return inputDate.after(today) || isSameDay(inputDate, today);
        } catch (ParseException e) {
            return false;
        }
    }
    
    private static boolean isSameDay(Date date1, Date date2) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(date1).equals(sdf.format(date2));
    }
}