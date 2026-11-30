package service;

import model.Student;

import java.util.*;

/**
 * Servicio de analítica de estudio y cálculo de métricas avanzadas (Seguridad, Dominio por Módulo y Cobertura).
 * Ubicación: src/service/StudyAnalytics.java
 */
public class StudyAnalytics {

    public static final String[] MODULE_IDS = {
        "SI", "ED", "BD", "PR", "LM", "IPE", "ING", "AD", "DI", "PMDM", "SGE", "IPE2", "PROY"
    };

    public static final String[] MODULE_NAMES = {
        "Sistemas Informáticos",
        "Entornos de Desarrollo",
        "Bases de Datos",
        "Programación",
        "Lenguajes de Marcas",
        "Itinerario Emp. I",
        "Inglés Técnico",
        "Acceso a Datos",
        "Desarrollo Interfaces",
        "Prog. Multimedia y Móvil",
        "Sist. Gestión Empresarial",
        "Itinerario Emp. II",
        "Proyecto DAM"
    };

    /**
     * Calcula los puntos de seguridad acumulados en un test.
     * C1 (+3.0 acierto / -2.0 fallo), C2 (+2.0 acierto / -1.0 fallo), C3 (+1.0 acierto / 0.0 fallo).
     */
    public static double calculateCbmPoints(Map<String, Boolean> userResults, Map<String, String> userCbmLevels) {
        if (userResults == null || userResults.isEmpty()) return 0.0;
        double pts = 0.0;
        for (Map.Entry<String, Boolean> entry : userResults.entrySet()) {
            String qId = entry.getKey();
            boolean isCorrect = entry.getValue();
            String cbm = (userCbmLevels != null) ? userCbmLevels.getOrDefault(qId, "C1") : "C1";

            if ("C1".equalsIgnoreCase(cbm)) {
                pts += isCorrect ? 3.0 : -2.0;
            } else if ("C2".equalsIgnoreCase(cbm)) {
                pts += isCorrect ? 2.0 : -1.0;
            } else { // C3
                pts += isCorrect ? 1.0 : 0.0;
            }
        }
        return pts;
    }

    /**
     * Calcula el Conocimiento Real escalado a 0.0 - 10.0 penalizando la falsa confianza.
     */
    public static double calculateCbmRealKnowledgeScore(Map<String, Boolean> userResults, Map<String, String> userCbmLevels) {
        int total = (userResults != null) ? userResults.size() : 0;
        if (total == 0) return 0.0;
        
        double maxPts = total * 3.0;
        double rawPts = calculateCbmPoints(userResults, userCbmLevels);
        
        double normalized = (rawPts / maxPts) * 10.0;
        return Math.max(0.0, normalized);
    }

    /**
     * Calcula la cobertura real del ciclo basada en el número de preguntas únicas respondidas.
     */
    public static double calculateRealCycleCoverage(Student student) {
        if (student == null || student.getUserAnswers() == null) return 0.0;
        int uniqueAnswered = student.getUserAnswers().size();
        int totalEstimatedQuestions = 300;
        double percentage = ((double) uniqueAnswered / totalEstimatedQuestions) * 100.0;
        return Math.min(100.0, percentage);
    }

    /**
     * Devuelve una barra de progreso ASCII de 20 segmentos.
     */
    public static String getProgressBar20Segments(double percentage) {
        int bars = (int) Math.round((percentage / 100.0) * 20.0);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            if (i < bars) sb.append("#");
            else sb.append("-");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Calcula la puntuación del radar para cada módulo (0.0 a 10.0).
     */
    public static Map<String, Double> calculateRadarScores(Student student) {
        Map<String, Double> scores = new HashMap<>();
        if (student == null) return scores;

        for (String modId : MODULE_IDS) {
            double avg = student.getModuleAverage(modId);
            scores.put(modId, avg);
        }
        return scores;
    }

    /**
     * Devuelve el título de rango del estudiante según su nota media global.
     */
    public static String getStudentRankTitle(double globalAverage) {
        if (globalAverage >= 9.0) return "Maestro Multiplataforma (Senior DAM)";
        if (globalAverage >= 7.5) return "Desarrollador Avanzado";
        if (globalAverage >= 5.0) return "Técnico en Formación (Aprobado)";
        return "Aspirante DAM";
    }
}
