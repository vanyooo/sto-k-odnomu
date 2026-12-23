package ru.stokotnomu.model;

import java.util.Arrays;

public final class Round {
    private final Question question;
    private final RoundType type;
    private final boolean[] opened = new boolean[6];
    private int bank;
    private int strikes;
    private Team activeTeam;

    public Round(Question question, RoundType type, Team activeTeam) { this.question = question; this.type = type; this.activeTeam = activeTeam; }
    public Question question() { return question; }
    public RoundType type() { return type; }
    public boolean isOpened(int index) { return opened[index]; }
    public boolean[] opened() { return Arrays.copyOf(opened, opened.length); }
    public int bank() { return bank; }
    public int strikes() { return strikes; }
    public Team activeTeam() { return activeTeam; }
    public void open(int index) { opened[index] = true; bank += question.answers().get(index).people() * type.multiplier(); }
    public void addStrike() { if (strikes < 3) strikes++; }
    public void setActiveTeam(Team team) { activeTeam = team; }
    public void clearBank() { bank = 0; }
    public boolean allAnswersOpened() { for (boolean answerOpened : opened) if (!answerOpened) return false; return true; }
}
