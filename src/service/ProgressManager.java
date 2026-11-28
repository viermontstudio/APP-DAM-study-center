package service;

import com.google.gson.Gson;
import model.Student;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Gestor de persistencia local del perfil y progreso del alumno (progress.json).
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
            return new Student("Estudiante DAM");
        }
        try (FileReader reader = new FileReader(file)) {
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
        try (FileWriter writer = new FileWriter(PROGRESS_FILE)) {
            gson.toJson(student, writer);
        } catch (Exception e) {
            System.err.println("[ERROR] Error al guardar progress.json: " + e.getMessage());
        }
    }

    /**
     * Registra el resultado de una prueba finalizada.
     */
    public void recordTestResult(Student student, String moduleId, double score, Object userResults) {
        if (student != null && moduleId != null) {
            student.addTestScore(moduleId, score);
        }
    }
}
