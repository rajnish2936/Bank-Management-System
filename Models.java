package com.vbank;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Models {

    private Models() {
    }

    /** checking / savings are null when the client does not have that account. */
    public record Client(int id, String firstName, String lastName, String payeeAddress,
            LocalDate created, Account checking, Account savings) {
    }

    /** limit: sends per day for checking, maximum amount per transfer for savings. */
    public record Account(String number, BigDecimal balance, BigDecimal limit, LocalDate created) {
    }

    public record Transaction(String sender, String receiver, BigDecimal amount,
            LocalDate date, String message) {
    }
}
