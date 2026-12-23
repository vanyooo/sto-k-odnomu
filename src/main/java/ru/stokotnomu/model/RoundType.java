package ru.stokotnomu.model;

public enum RoundType {
    SIMPLE(1), DOUBLE(2), TRIPLE(3);

    private final int multiplier;

    RoundType(int multiplier) { this.multiplier = multiplier; }
    public int multiplier() { return multiplier; }
}
