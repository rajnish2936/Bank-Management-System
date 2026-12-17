package com.vbank;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public final class Money {

    private Money() {
    }

    /** Reads an amount typed by the user: positive (or zero if allowed), at most 2 decimals. */
    public static BigDecimal parse(String text, boolean zeroAllowed) {
        String value = text == null ? "" : text.trim();
        if (!value.matches("\\d{1,10}(\\.\\d{1,2})?")) {
            throw new BankException("Enter a valid amount, for example 250.50");
        }
        BigDecimal amount = new BigDecimal(value);
        if (!zeroAllowed && amount.signum() == 0) {
            throw new BankException("Amount must be more than 0.");
        }
        return amount;
    }

    public static String format(BigDecimal amount) {
        return new DecimalFormat("#,##0.00").format(amount);
    }
}
