package com.vehicle.servicecenter.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class ReferenceCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter YYMM = DateTimeFormatter.ofPattern("yyMM");

    private ReferenceCodeGenerator() {}

    public static String generate(String prefix) {
        String datePart = LocalDate.now().format(YYMM);
        int rand = 1000 + RANDOM.nextInt(9000);
        return prefix + "-" + datePart + "-" + rand;
    }

    public static String generateUnique(String prefix, long sequenceHint) {
        String datePart = LocalDate.now().format(YYMM);
        int rand = 10 + RANDOM.nextInt(90);
        return String.format("%s-%s-%04d%d", prefix, datePart, sequenceHint % 10000, rand);
    }
}
