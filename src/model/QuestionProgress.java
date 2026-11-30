package model;

/**
 * Registro de progreso individual por pregunta.
 * Guarda únicamente la Puntuación de Madurez (0 a 10) y las Veces Expuesta.
 * Ubicación: src/model/QuestionProgress.java
 */
public class QuestionProgress {
    private String questionId;
    private int puntuacionMadurez; // 0 a 10
    private int timesExposed;

    public QuestionProgress() {
        this.puntuacionMadurez = 0;
        this.timesExposed = 0;
    }

    public QuestionProgress(String questionId) {
        this.questionId = questionId;
        this.puntuacionMadurez = 0;
        this.timesExposed = 0;
    }

    public QuestionProgress(String questionId, int puntuacionMadurez, int timesExposed) {
        this.questionId = questionId;
        this.puntuacionMadurez = Math.max(0, Math.min(10, puntuacionMadurez));
        this.timesExposed = timesExposed;
    }

    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public int getPuntuacionMadurez() { return puntuacionMadurez; }
    public void setPuntuacionMadurez(int puntuacionMadurez) {
        this.puntuacionMadurez = Math.max(0, Math.min(10, puntuacionMadurez));
    }

    public int getTimesExposed() { return timesExposed; }
    public void setTimesExposed(int timesExposed) { this.timesExposed = timesExposed; }

    public void incrementTimesExposed() { this.timesExposed++; }

    /**
     * Aplica la regla simplificada de puntuación:
     * - Acierto con seguridad (C1/C2): +2
     * - Acierto con duda (C3): +1
     * - Fallo con duda (C3): -1 (mínimo 0)
     * - Fallo con seguridad (C1/C2): -3 (mínimo 0)
     */
    public void updateScore(boolean isCorrect, String cbmLevel) {
        boolean isHighSafety = "C1".equalsIgnoreCase(cbmLevel) || "C2".equalsIgnoreCase(cbmLevel);
        
        if (isCorrect) {
            if (isHighSafety) {
                this.puntuacionMadurez = Math.min(10, this.puntuacionMadurez + 2);
            } else {
                this.puntuacionMadurez = Math.min(10, this.puntuacionMadurez + 1);
            }
        } else {
            if (isHighSafety) {
                this.puntuacionMadurez = Math.max(0, this.puntuacionMadurez - 3);
            } else {
                this.puntuacionMadurez = Math.max(0, this.puntuacionMadurez - 1);
            }
        }
    }
}
