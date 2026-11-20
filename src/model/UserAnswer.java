package model;

import java.io.Serializable;

public class UserAnswer implements Serializable {
    private String questionId;
    private int timesExposed;
    private int timesCorrect;
    private int timesIncorrect;
    private int streak;             // Racha acumulada (>= 6 es Dominada)
    private String lastCbmLevel;    // "C1" (Alta), "C2" (Media), "C3" (Duda)
    private boolean lastWasCorrect; // Resultado de la última respuesta
    private long lastSeenTimestamp;

    public UserAnswer() {
        this.lastCbmLevel = "C3";
    }

    public UserAnswer(String questionId) {
        this.questionId = questionId;
        this.timesExposed = 0;
        this.timesCorrect = 0;
        this.timesIncorrect = 0;
        this.streak = 0;
        this.lastCbmLevel = "C3";
        this.lastWasCorrect = false;
        this.lastSeenTimestamp = System.currentTimeMillis();
    }

    public void recordAnswer(boolean correct, String cbmLevel) {
        this.timesExposed++;
        this.lastCbmLevel = cbmLevel != null ? cbmLevel : "C1";
        this.lastWasCorrect = correct;
        this.lastSeenTimestamp = System.currentTimeMillis();

        if (correct) {
            this.timesCorrect++;
            switch (this.lastCbmLevel.toUpperCase()) {
                case "C1" -> this.streak += 3;
                case "C2" -> this.streak += 2;
                case "C3" -> this.streak += 1;
                default   -> this.streak += 1;
            }
        } else {
            this.timesIncorrect++;
            switch (this.lastCbmLevel.toUpperCase()) {
                case "C1" -> this.streak = Math.max(0, this.streak - 3);
                case "C2" -> this.streak = Math.max(0, this.streak - 2);
                case "C3" -> this.streak = Math.max(0, this.streak - 1);
                default   -> this.streak = Math.max(0, this.streak - 1);
            }
        }
    }

    // Alias de compatibilidad con llamadas de Main.java
    public void registerAnswer(boolean correct, String cbmLevel) {
        recordAnswer(correct, cbmLevel);
    }

    // Getters
    public String getQuestionId() { return questionId; }
    public int getTimesExposed() { return timesExposed; }
    public int getTimesCorrect() { return timesCorrect; }
    public int getTimesIncorrect() { return timesIncorrect; }
    public int getStreak() { return streak; }
    public String getLastCbmLevel() { return lastCbmLevel; }
    public boolean isLastWasCorrect() { return lastWasCorrect; }
    public long getLastSeenTimestamp() { return lastSeenTimestamp; }
    public boolean isMastered() { return streak >= 6; }
}