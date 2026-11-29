package com.nhadat.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Tiện ích định dạng tiền tệ, diện tích, ngày giờ chuẩn Việt Nam.
 */
public final class FormatUtil {

    private static final BigDecimal ONE_BILLION = new BigDecimal("1000000000");
    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");

    private FormatUtil() {
    }

    /**
     * Định dạng giá kiểu Việt Nam (ví dụ: 2,5 tỷ / 15 triệu/tháng).
     */
    public static String formatPrice(BigDecimal price, String type) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return "Thỏa thuận";
        }
        String formatted;
        if (price.compareTo(ONE_BILLION) >= 0) {
            BigDecimal ty = price.divide(ONE_BILLION, 2, RoundingMode.HALF_UP).stripTrailingZeros();
            formatted = formatDecimalVi(ty) + " tỷ";
        } else if (price.compareTo(ONE_MILLION) >= 0) {
            BigDecimal trieu = price.divide(ONE_MILLION, 1, RoundingMode.HALF_UP).stripTrailingZeros();
            formatted = formatDecimalVi(trieu) + " triệu";
        } else {
            formatted = formatIntegerVi(price.longValue()) + " đ";
        }
        if ("RENT".equalsIgnoreCase(type)) {
            formatted += "/tháng";
        }
        return formatted;
    }

    /**
     * Định dạng diện tích (ví dụ: 85,5 m²).
     */
    public static String formatArea(BigDecimal area) {
        if (area == null) {
            return "0 m²";
        }
        return formatDecimalVi(area.stripTrailingZeros()) + " m²";
    }

    public static String formatIntegerVi(long value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(value);
    }

    private static String formatDecimalVi(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setDecimalSeparator(',');
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0.##", symbols);
        return df.format(value);
    }

    public static String formatDateTime(Timestamp ts) {
        if (ts == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(ts);
    }

    public static String formatDate(Timestamp ts) {
        if (ts == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy").format(ts);
    }
}
