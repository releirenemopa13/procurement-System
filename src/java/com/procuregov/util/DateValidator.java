package com.procuregov.util;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DateValidator {
    public static boolean isDeadlinePassed(Timestamp deadline) {
        if (deadline == null) return true;
        return deadline.toLocalDateTime().isBefore(LocalDateTime.now());
    }
}