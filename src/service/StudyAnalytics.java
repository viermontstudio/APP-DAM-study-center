package service;

import model.Student;

import java.util.*;

/**
 * Servicio de soporte para el cálculo de diagnósticos, cobertura global del ciclo DAM
 * y estadísticas avanzadas para la Diana Radial (100% ASCII).
 * Ubicación: src/service/StudyAnalytics.java
 */
public class StudyAnalytics {

    // Lista oficial de los 13 módulos formativos del ciclo DAM (1º y 2º curso)
    public static final String[] MODULE_IDS = {
        "SI", "ED", "BD", "PR", "LM", "IPE", "ING",
        "AD", "DI", "PMDM", "SGE", "IPE2", "PROY"
    };

    public static final String[] MODULE_NAMES = {
        "Sistemas Informáticos", "Entornos de Desarrollo", "Bases de Datos", "Programación",
        "Lenguajes de Marcas", "Itinerario Emp. I", "Inglés Técnico",
        "Acceso a Datos", "Desarrollo Interfaces", "Prog. Multimedia y Móvil",
        "Sist. Gestión Empresarial", "Itinerario Emp. II", "Proyecto DAM"
    };

    /**
     * Total aproximado de preguntas del banco completo del ciclo DAM (estimación para cobertura).
     */
    public static final int ESTIMATED_TOTAL_CYCLE_QUESTIONS = 300;

    /**
     * Calcula el porcentaje de dominio medio para cada uno de los 13 módulos.
     */
    public static Map<String, Double> calculateRadarScores(Student student) {
        Map<String, Double> scores = new LinkedHashMap<>();
        if (student == null) {
            for (String mod : MODULE_IDS) scores.put(mod, 0.0);
            return scores;
        }

        for (String mod : MODULE_IDS) {
            double avg = student.getModuleAverage(mod);
            scores.put(mod, avg);
        }
        return scores;
    }

    /**
     * Devuelve el título del Perfil de Alumno en función del rendimiento global.
     */
    public static String getStudentRankTitle(double globalAverage) {
        if (globalAverage >= 9.0) return "Tecnico Superior DAM (Excelencia)";
        if (globalAverage >= 8.0) return "Desarrollador Avanzado DAM";
        if (globalAverage >= 6.5) return "Tecnico en Progreso";
        if (globalAverage >= 5.0) return "Iniciado en Desarrollo";
        return "Aspirante DAM";
    }

    /**
     * Calcula el porcentaje real de cobertura del ciclo basado en las preguntas únicas respondidas.
     */
    public static double calculateRealCycleCoverage(Student student) {
        if (student == null || student.getUserAnswers() == null || student.getUserAnswers().isEmpty()) {
            return 0.0;
        }
        int uniqueAnswered = student.getUserAnswers().size();
        double coverage = ((double) uniqueAnswered / ESTIMATED_TOTAL_CYCLE_QUESTIONS) * 100.0;
        return Math.min(100.0, Math.max(0.0, coverage));
    }

    /**
     * Genera la barra visual de 20 segmentos ASCII ([# # - - ...]).
     */
    public static String getProgressBar20Segments(double percentage) {
        int filled = (int) Math.round((percentage / 100.0) * 20);
        filled = Math.max(0, Math.min(20, filled));
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            if (i < filled) {
                sb.append("#");
            } else {
                sb.append("-");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
