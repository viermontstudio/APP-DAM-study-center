import model.*;
import service.*;
import ui.*;

import java.util.*;

/**
 * Punto de entrada principal para DAM Study Center v12.0 (CLI).
 * Ubicación: src/Main.java
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");

        Scanner scanner = new Scanner(System.in);

        Manifest manifest = AssetLoader.loadManifestFromJson("manifest.json");
        if (manifest == null) {
            System.err.println("[ERROR] No se pudo cargar 'manifest.json'. Verifica que el archivo exista en src/.");
            return;
        }

        ProgressManager progressManager = new ProgressManager();
        Student student = progressManager.loadStudent();
        if (student == null) {
            student = new Student("Estudiante DAM");
        }

        boolean running = true;

        while (running) {
            ConsoleUI.printHeader();
            System.out.println(" Bienvenido/a, " + student.getName() + " | DAM Study Center v12.0");
            System.out.println("======================================================================");
            System.out.println(" [ 1 ] 🚀 Iniciar Prueba / Seleccionar Módulo");
            System.out.println(" [ 2 ] 📊 Ver Estadísticas y Diana Radial Global");
            System.out.println(" [ 0 ] ❌ Salir de la Aplicación");
            System.out.println("======================================================================");
            System.out.print("> Elige una opción (0-2): ");

            String mainOption = scanner.nextLine().trim();

            switch (mainOption) {
                case "1" -> runTestWorkflow(scanner, manifest, student, progressManager);
                case "2" -> showGlobalStatistics(scanner, manifest, student);
                case "0" -> {
                    System.out.println("\n[!] Guardando progreso en 'progress.json'...");
                    progressManager.saveStudent(student);
                    System.out.println("[✓] ¡Sesión guardada con éxito! ¡Hasta pronto, " + student.getName() + "!");
                    running = false;
                }
                default -> System.out.println("[!] Opción no válida. Por favor, introduce 0, 1 o 2.");
            }
        }
        scanner.close();
    }

    private static void runTestWorkflow(Scanner scanner, Manifest manifest, Student student, ProgressManager progressManager) {
        List<ModuleInfo> modules = manifest.getModules();
        if (modules == null || modules.isEmpty()) {
            System.out.println("[!] No hay módulos disponibles en el manifiesto.");
            return;
        }

        System.out.println("\n======================================================================");
        System.out.println("                  📚 SELECCIÓN DE MÓDULO FORMATIVO");
        System.out.println("======================================================================");
        for (int i = 0; i < modules.size(); i++) {
            ModuleInfo m = modules.get(i);
            System.out.printf(" [ %d ] %s - %s (%d UTs)\n", (i + 1), m.getId(), m.getName(), m.getUnits().size());
        }
        System.out.println(" [ 0 ] ⬅️ Cancelar y volver");
        System.out.println("======================================================================");
        System.out.print("> Elige un módulo (1-" + modules.size() + "): ");

        String modInput = scanner.nextLine().trim();
        if ("0".equals(modInput) || modInput.isEmpty()) return;

        int modIndex;
        try {
            modIndex = Integer.parseInt(modInput) - 1;
            if (modIndex < 0 || modIndex >= modules.size()) {
                System.out.println("[!] Módulo no válido.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("[!] Selección incorrecta.");
            return;
        }

        ModuleInfo selectedModule = modules.get(modIndex);

        System.out.println("\n----------------------------------------------------------------------");
        System.out.println("   Módulo seleccionado: " + selectedModule.getId() + " - " + selectedModule.getName());
        System.out.println("----------------------------------------------------------------------");
        List<UnitInfo> units = selectedModule.getUnits();
        for (int i = 0; i < units.size(); i++) {
            UnitInfo u = units.get(i);
            String jsonName = u.getJsonFile(selectedModule.getId());
            System.out.printf("   UT%02d: %s [%s]\n", (i + 1), u.getTitle(), jsonName);
        }
        System.out.println("----------------------------------------------------------------------");
        System.out.print("> Elige UTs (ej: '1', '1-3', '1,3,5' o Pulsa ENTER para todas): ");

        String unitInput = scanner.nextLine().trim();
        List<Integer> selectedUnitIndices = ConsoleUI.parseUnitSelection(unitInput, units.size());

        List<UnitInfo> targetUnits = new ArrayList<>();
        if (selectedUnitIndices.isEmpty()) {
            targetUnits.addAll(units);
        } else {
            for (int idx : selectedUnitIndices) {
                targetUnits.add(units.get(idx - 1));
            }
        }

        List<Question> allQuestions = new ArrayList<>();
        for (UnitInfo u : targetUnits) {
            String jsonFile = u.getJsonFile(selectedModule.getId());
            Quiz quiz = null;

            if (jsonFile != null && jsonFile.endsWith(".enc")) {
                System.out.print("> 🔒 Introduce la clave para descifrar '" + jsonFile + "': ");
                String password = scanner.nextLine().trim();
                quiz = AssetLoader.loadQuizFromJson(jsonFile, password);
            } else if (jsonFile != null) {
                quiz = AssetLoader.loadQuizFromJson(jsonFile);
            }

            if (quiz != null && quiz.getQuestions() != null) {
                allQuestions.addAll(quiz.getQuestions());
            }
        }

        if (allQuestions.isEmpty()) {
            System.out.println("[!] No se pudieron cargar preguntas para las unidades seleccionadas.");
            return;
        }

        System.out.println("\n======================================================================");
        System.out.println("                     🎮 MODOS DE JUEGO");
        System.out.println("======================================================================");
        System.out.println(" [ 1 ] ⏱️  Simulacro de Examen (Evaluación cronometrada, feedback al final)");
        System.out.println(" [ 2 ] 🏋️  Modo Entrenamiento (Feedback inmediato solo si fallas o dudas)");
        System.out.println(" [ 3 ] 👨‍🏫 Modo Tutor (Explicación detallada tras cada pregunta)");
        System.out.println("======================================================================");
        System.out.print("> Elige modo (1-3) [Por defecto 1]: ");

        String modeInput = scanner.nextLine().trim();
        GameMode mode = switch (modeInput) {
            case "2" -> GameMode.ENTRENAMIENTO;
            case "3" -> GameMode.TUTOR;
            default -> GameMode.SIMULACRO;
        };

        int questionLimit = allQuestions.size();
        if (mode == GameMode.SIMULACRO) {
            int customLimit = ConsoleUI.promptForSimulacroQuestions(scanner);
            questionLimit = Math.min(customLimit, allQuestions.size());
            Collections.shuffle(allQuestions);
        }

        List<Question> activeQuestions = allQuestions.subList(0, questionLimit);

        // Imprimir guía visual de respuesta y niveles de certeza
        ConsoleUI.printCbmGuide();

        System.out.println("🚀 ¡Comenzando la prueba! (" + activeQuestions.size() + " preguntas cargadas)\n");

        Map<String, Boolean> userResults = new LinkedHashMap<>();
        Map<String, String> userCbmLevels = new LinkedHashMap<>();
        int correctCount = 0;

        for (int i = 0; i < activeQuestions.size(); i++) {
            Question q = activeQuestions.get(i);
            System.out.printf("\n--- Pregunta %d / %d ---\n", (i + 1), activeQuestions.size());
            System.out.println(q.getStatement() + "\n");

            List<String> opts = q.getOptions();
            for (int j = 0; j < opts.size(); j++) {
                char label = (char) ('A' + j);
                String optText = opts.get(j).replaceAll("(?i)^[a-d][)\\.]\\s*", "");
                System.out.printf("  [ %c ] %s\n", label, optText);
            }

            System.out.print("\n> Tu respuesta: ");
            String ansInput = scanner.nextLine().trim();

            if ("0".equalsIgnoreCase(ansInput) || "Q".equalsIgnoreCase(ansInput)) {
                System.out.println("\n[!] Salida anticipada solicitada.");
                break;
            }

            Map.Entry<Integer, String> parsed = ConsoleUI.parseCbmResponse(ansInput);
            int selectedOpt = parsed.getKey();
            String cbmLevel = parsed.getValue();

            boolean isCorrect = (selectedOpt == q.getAnswerIndex());
            userResults.put(q.getId(), isCorrect);
            userCbmLevels.put(q.getId(), cbmLevel);

            if (isCorrect) correctCount++;

            if (mode == GameMode.TUTOR || (mode == GameMode.ENTRENAMIENTO && (!isCorrect || "C3".equals(cbmLevel)))) {
                System.out.println(isCorrect ? "✅ ¡CORRECTO!" : "❌ INCORRECTO (Respuesta correcta: " + (char)('A' + q.getAnswerIndex()) + ")");
                if (q.getExplanation() != null && !q.getExplanation().isEmpty()) {
                    System.out.println("💡 Explicación: " + q.getExplanation());
                }
            }
        }

        // Opción A: Cálculo de nota sobre las preguntas efectivamente respondidas
        int totalAnswered = userResults.size();
        double score = (totalAnswered == 0) ? 0.0 : ((double) correctCount / totalAnswered) * 10.0;

        System.out.println("\n======================================================================");
        if (totalAnswered < activeQuestions.size()) {
            System.out.printf("   📊 INFORME PARCIAL: %d / %d respondidas (%d acertadas) | Nota: %.2f / 10\n",
                    totalAnswered, activeQuestions.size(), correctCount, score);
        } else {
            System.out.printf("   📊 RESUMEN FINAL: %d / %d acertadas | Nota: %.2f / 10\n",
                    correctCount, activeQuestions.size(), score);
        }
        System.out.println("======================================================================");

        progressManager.recordTestResult(student, selectedModule.getId(), score, userResults);
        progressManager.saveStudent(student);

        ConsoleUI.renderPostTestMenu(scanner, student, selectedModule, activeQuestions, userResults, userCbmLevels);
    }

    private static void showGlobalStatistics(Scanner scanner, Manifest manifest, Student student) {
        System.out.println("\n======================================================================");
        System.out.println("             📊 ESTADÍSTICAS GLOBALES Y DIANA RADIAL");
        System.out.println("======================================================================");
        System.out.println(" Estudiante: " + student.getName());
        System.out.println(" Pruebas realizadas: " + student.getTotalTestsCompleted());
        System.out.printf(" Nota Media Global: %.2f / 10\n", student.getGlobalAverageScore());
        System.out.println("----------------------------------------------------------------------");
        System.out.println(" Desglose por módulos:");

        for (ModuleInfo m : manifest.getModules()) {
            double avg = student.getModuleAverage(m.getId());
            System.out.printf("  • %-4s (%-35s): %.2f / 10\n", m.getId(), m.getName(), avg);
        }
        System.out.println("======================================================================");
        System.out.println("Pulsa ENTER para volver al Menú Principal...");
        scanner.nextLine();
    }
}
