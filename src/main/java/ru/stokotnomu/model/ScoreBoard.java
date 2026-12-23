package ru.stokotnomu.model;

public final class ScoreBoard {
    private final Team first;
    private final Team second;

    public ScoreBoard(Team first, Team second) { this.first = first; this.second = second; }
    public Team first() { return first; }
    public Team second() { return second; }
}
