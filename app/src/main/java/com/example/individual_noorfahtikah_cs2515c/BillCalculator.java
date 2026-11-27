package com.example.individual_noorfahtikah_cs2515c;

import java.util.Locale;

/**
 * Block-based electricity charge calculation.
 *  First 200 kWh (1 - 200)    : 21.8 sen/kWh
 *  Next  100 kWh (201 - 300)  : 33.4 sen/kWh
 *  Next  300 kWh (301 - 600)  : 51.6 sen/kWh
 *  Next  300 kWh (601 - 1000) : 54.6 sen/kWh
 */
public class BillCalculator {

    public static final int MIN_UNITS = 1;
    public static final int MAX_UNITS = 1000;

    // block sizes (kWh) and rates (RM per kWh)
    private static final int[] BLOCK_SIZE = {200, 100, 300, 300};
    private static final double[] BLOCK_RATE = {0.218, 0.334, 0.516, 0.546};

    /** Total charges in RM before rebate. */
    public static double calculateTotalCharges(int units) {
        double total = 0;
        int remaining = units;
        for (int i = 0; i < BLOCK_SIZE.length && remaining > 0; i++) {
            int used = Math.min(remaining, BLOCK_SIZE[i]);
            total += used * BLOCK_RATE[i];
            remaining -= used;
        }
        return total;
    }

    /** Rebate amount in RM. */
    public static double calculateRebateAmount(double totalCharges, int rebatePercent) {
        return totalCharges * rebatePercent / 100.0;
    }

    /** Final cost = Total charges - (Total charges * rebate %). */
    public static double calculateFinalCost(double totalCharges, int rebatePercent) {
        return totalCharges - calculateRebateAmount(totalCharges, rebatePercent);
    }

    /** Line-by-line breakdown of each block used. */
    public static String getBreakdown(int units) {
        StringBuilder sb = new StringBuilder();
        int remaining = units;
        for (int i = 0; i < BLOCK_SIZE.length && remaining > 0; i++) {
            int used = Math.min(remaining, BLOCK_SIZE[i]);
            if (sb.length() > 0) sb.append("\n");
            sb.append(String.format(Locale.US, "Block %d: %d kWh × RM%.3f = RM%.2f",
                    i + 1, used, BLOCK_RATE[i], used * BLOCK_RATE[i]));
            remaining -= used;
        }
        return sb.toString();
    }

    /** Validates the units text. Returns an error message, or null if valid. */
    public static String validateUnits(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Please enter the electricity units used (kWh)";
        }
        int units;
        try {
            units = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return "Please enter a whole number between 1 and 1000";
        }
        if (units < MIN_UNITS || units > MAX_UNITS) {
            return "Units must be between 1 and 1000 kWh";
        }
        return null;
    }

    /** Formats a value as Ringgit, e.g. RM 163.17 */
    public static String formatRM(double value) {
        return String.format(Locale.US, "RM %.2f", value);
    }
}
