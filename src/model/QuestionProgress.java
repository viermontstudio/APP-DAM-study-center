package model;

/**
 * QuestionProgress.java — Ficha de progreso por pregunta individual.
 * Ubicación en proyecto: src/model/QuestionProgress.java
 */
public class QuestionProgress {

    private String questionId;
    private int timesExposed;
    private int timesCorrect;
    private int timesIncorrect;
    private String lastCbmLevel;
    private double puntuacionMadurez;

    public QuestionProgress() {
        this("", 0, 0, 0, "C1", 0.0);
    }

    public QuestionProgress(String questionId, int timesExposed, int timesCorrect, int timesIncorrect, String lastCbmLevel) {
        this(questionId, timesExposed, timesCorrect, timesIncorrect, lastCbmLevel, 0.0);
    }

    public QuestionProgress(String questionId, int timesExposed, int timesCorrect, int timesIncorrect, String lastCbmLevel, double puntuacionMadurez) {
        this.questionId = questionId;
        this.timesExposed = timesExposed;
        this.timesCorrect = timesCorrect;
        this.timesIncorrect = timesIncorrect;
        this.lastCbmLevel = (lastCbmLevel != null) ? lastCbmLevel : "C1";
        this.puntuacionMadurez = puntuacionMadurez;
    }

    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public int getTimesExposed() { return timesExposed; }
    public void setTimesExposed(int timesExposed) { this.timesExposed = timesExposed; }

    public int getTimesCorrect() { return timesCorrect; }
    public void setTimesCorrect(int timesCorrect) { this.timesCorrect = timesCorrect; }

    public int getTimesIncorrect() { return timesIncorrect; }
    public void setTimesIncorrect(int timesIncorrect) { this.timesIncorrect = timesIncorrect; }

    public String getLastCbmLevel() { return lastCbmLevel; }
    public void setLastCbmLevel(String lastCbmLevel) { this.lastCbmLevel = lastCbmLevel; }

    // Retorna int para compatibilidad unívoca con TestEngine.java
    public int getPuntuacionMadurez() {
        return (int) Math.round(getPuntuacionMadurezDouble());
    }

    public double getPuntuacionMadurezDouble() {
        if (puntuacionMadurez > 0.0) return puntuacionMadurez;
        if (timesExposed == 0) return 0.0;
        return ((double) timesCorrect / timesExposed) * 10.0;
    }

    public void setPuntuacionMadurez(double puntuacionMadurez) { this.puntuacionMadurez = puntuacionMadurez; }
}
