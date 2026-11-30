package service;

import model.QuestionProgress;
import model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gestor de persistencia local para guardar y cargar el progreso en 'progress.json'.
 * Sin dependencias externas, lectura y escritura nativa JSON en UTF-8.
 * Ubicación: src/service/ProgressManager.java
 */
public class ProgressManager {

    private static final String PROGRESS_FILE = "progress.json";

    /**
     * Carga el estado del estudiante desde 'progress.json'.
     */
    public Student loadStudent() {
        Student student = new Student("Estudiante DAM");
        File file = new File(PROGRESS_FILE);
        if (!file.exists()) {
            return student;
        }

        try {
            String content = new String(Files.readAllBytes(Paths.get(PROGRESS_FILE)), StandardCharsets.UTF_8);

            // Extraer nombre
            Pattern namePattern = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
            Matcher nameMatcher = namePattern.matcher(content);
            if (nameMatcher.find()) {
                student.setName(nameMatcher.group(1));
            }

            // Extraer mapa de preguntas: "ID": { ... "puntuacionMadurez": X, "timesExposed": Y }
            Pattern entryPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{\\s*\"questionId\"\\s*:\\s*\"[^\"]*\"\\s*,\\s*\"puntuacionMadurez\"\\s*:\\s*(\\d+)\\s*,\\s*\"timesExposed\"\\s*:\\s*(\\d+)\\s*\\}");
            Matcher matcher = entryPattern.matcher(content);

            while (matcher.find()) {
                String qId = matcher.group(1);
                int score = Integer.parseInt(matcher.group(2));
                int exp = Integer.parseInt(matcher.group(3));
                student.getQuestionProgressMap().put(qId, new QuestionProgress(qId, score, exp));
            }

            // Formato alternativo flexible si las claves difieren en orden
            if (student.getQuestionProgressMap().isEmpty()) {
                Pattern altPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{[^}]*\"puntuacionMadurez\"\\s*:\\s*(\\d+)[^}]*\"timesExposed\"\\s*:\\s*(\\d+)[^}]*\\}");
                Matcher altMatcher = altPattern.matcher(content);
                while (altMatcher.find()) {
                    String qId = altMatcher.group(1);
                    int score = Integer.parseInt(altMatcher.group(2));
                    int exp = Integer.parseInt(altMatcher.group(3));
                    student.getQuestionProgressMap().put(qId, new QuestionProgress(qId, score, exp));
                }
            }

        } catch (Exception e) {
            System.err.println("[!] Aviso: No se pudo leer 'progress.json', creando perfil nuevo.");
        }

        return student;
    }

    /**
     * Guarda el estado completo del estudiante en 'progress.json'.
     */
    public void saveStudent(Student student) {
        if (student == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"name\": \"").append(escapeJson(student.getName())).append("\",\n");
        sb.append("  \"questionProgressMap\": {\n");

        Map<String, QuestionProgress> map = student.getQuestionProgressMap();
        int count = 0;
        int total = map.size();

        for (Map.Entry<String, QuestionProgress> entry : map.entrySet()) {
            count++;
            QuestionProgress qp = entry.getValue();
            sb.append("    \"").append(escapeJson(entry.getKey())).append("\": {\n");
            sb.append("      \"questionId\": \"").append(escapeJson(qp.getQuestionId())).append("\",\n");
            sb.append("      \"puntuacionMadurez\": ").append(qp.getPuntuacionMadurez()).append(",\n");
            sb.append("      \"timesExposed\": ").append(qp.getTimesExposed()).append("\n");
            sb.append("    }").append(count < total ? "," : "").append("\n");
        }

        sb.append("  }\n");
        sb.append("}\n");

        try (Writer writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(PROGRESS_FILE), StandardCharsets.UTF_8))) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("[ERROR] No se pudo guardar el progreso en 'progress.json': " + e.getMessage());
        }
    }

    /**
     * Actualiza el resultado de una pregunta respondida.
     */
    public void recordQuestionAnswer(Student student, String questionId, boolean isCorrect, String cbmLevel) {
        if (student == null || questionId == null) return;
        QuestionProgress qp = student.getProgressForQuestion(questionId);
        qp.incrementTimesExposed();
        qp.updateScore(isCorrect, cbmLevel);
    }

    /**
     * Reinicia todas las estadísticas del alumno a 0.
     */
    public void resetProgress(Student student) {
        if (student != null) {
            student.getQuestionProgressMap().clear();
            saveStudent(student);
        }
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
