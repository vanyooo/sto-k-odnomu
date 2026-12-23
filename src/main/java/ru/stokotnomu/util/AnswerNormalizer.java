package ru.stokotnomu.util;

import java.util.Locale;

public final class AnswerNormalizer {
    private AnswerNormalizer() { }
    public static String normalize(String value) { return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{Nd}]+", " ").trim().replaceAll("\\s+", " "); }
}
