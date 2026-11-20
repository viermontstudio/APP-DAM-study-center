package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import model.Student;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ProgressManager {

    private static final String PROGRESS_FILE = "progress.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static Student loadProgress(Scanner scanner) {
        File file = new File(PROGRESS_FILE);

        if (file.exists()) {
            try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                Student student = gson.fromJson(reader, Student.class);
                if (student != null && student.getProgressMap() != null) {
                    System.out.println("\n[INFO] ¡Bienvenido de nuevo, " + student.getName() + "!");
                    System.out.println("[INFO] Historial cargado (" + student.getProgressMap().size() + " preguntas registradas).\n");
                    return student;
                }
            } catch (Exception e) {
                System.err.println("[WARN] Error al leer 'progress.json': " + e.getMessage());
            }
        }

        System.out.println("\n======================================================================");
        System.out.println("   BIENVENIDO A DAM STUDY CENTER");
        System.out.println("======================================================================");
        System.out.print("> Por favor, introduce tu nombre de estudiante: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            name = "Alumno DAM";
        }

        Student newStudent = new Student(name);
        saveProgress(newStudent);
        System.out.println("[OK] Perfil creado con exito para: " + name + "\n");
        return newStudent;
    }

    public static void saveProgress(Student student) {
        if (student == null) return;
        try (FileWriter writer = new FileWriter(PROGRESS_FILE, StandardCharsets.UTF_8)) {
            gson.toJson(student, writer);
        } catch (Exception e) {
            System.err.println("[ERROR] Error al guardar el progreso en disco: " + e.getMessage());
        }
    }
}