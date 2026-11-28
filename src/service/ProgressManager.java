package service;

import com.google.gson.Gson;
import model.Student;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Gestor de persistencia local del perfil y progreso del alumno (progress.json).
 * Incluye función de reinicio a 0 (reset).
 * Ubicación: src/service/ProgressManager.java
 */
public class ProgressManager {

    private static final String PROGRESS_FILE = "progress.json";
    private static final Gson gson = new Gson();

    /**
     * Carga el perfil del estudiante desde progress.json.
     */
    public Student loadStudent() {
        File file = new File(PROGRESS_FILE);
        if (!file.exists()) {
            file = new File("src/" + PROGRESS_FILE);
        }
        if (!file.exists()) {
            return new Student("Estudiante DAM");
        }
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            Student student = gson.fromJson(reader, Student.class);
            return (student != null) ? student : new Student("Estudiante DAM");
        } catch (Exception e) {
            System.err.println("[WARN] No se pudo leer progress.json: " + e.getMessage());
            return new Student("Estudiante DAM");
        }
    }

    /**
     * Guarda el perfil del estudiante en progress.json.
     */
    public void saveStudent(Student student) {
        if (student == null) return;
        try (FileWriter writer = new FileWriter(PROGRESS_FILE, StandardCharsets.UTF_8)) {
            gson.toJson(student, writer);
        } catch (Exception e) {
            System.err.println("[ERROR] Error al guardar progress.json: " + e.getMessage());
        }
    }

    /**
     * Reinicia por completo el progreso eliminando progress.json y devolviendo un perfil nuevo a 0.
     */
    public Student resetProgress() {
        File file = new File(PROGRESS_FILE);
        if (file.exists()) {
            file.delete();
        }
        File srcFile = new File("src/" + PROGRESS_FILE);
        if (srcFile.exists()) {
            srcFile.delete();
        }
        Student newStudent = new Student("Estudiante DAM");
        saveStudent(newStudent);
        return newStudent;
    }

    /**
     * Registra el resultado de una prueba finalizada y actualiza el historial por ID de pregunta.
     */
    public void recordTestResult(Student student, String moduleId, double score, Map<String, Boolean> userResults, Map<String, String> userCbmLevels) {
        if (student == null) return;

        if (moduleId != null) {
            student.addTestScore(moduleId, score);
        }

        if (userResults != null) {
            for (Map.Entry<String, Boolean> entry : userResults.entrySet()) {
                String qId = entry.getKey();
                boolean isCorrect = entry.getValue();
                String cbm = (userCbmLevels != null) ? userCbmLevels.getOrDefault(qId, "C1") : "C1";
                student.recordQuestionAnswer(qId, isCorrect, cbm);
            }
        }
    }
}
