import controller.TestEngine;
import model.*;
import service.*;
import ui.*;

import java.util.*;

/**
 * Punto de entrada principal para DAM Study Center (CLI).
 * Interfaz 100% en español natural ("Nivel de Seguridad" y "Conocimiento Real").
 * Sistema de Puntuación de Madurez por Pregunta (0 a 10):
 * - Acierto con seguridad (C1/C2): +2 pts (máx 10)
 * - Acierto con duda (C3): +1 pt (máx 10)
 * - Fallo con duda (C3): -1 pt (mín 0)
 * - Fallo con seguridad (C1/C2): -3 pts (mín 0)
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
            System.out.println(" Bienvenido/a, " + student.getName() + " | DAM Study Center");
            System.out.println("======================================================================");
            System.out.println(" [ 1 ] Iniciar Prueba / Seleccionar Módulo");
            System.out.println(" [ 2 ] Ver Estadísticas y Diana Radial Global");
            System.out.println(" [ 0 ] Salir de la Aplicación");
            System.out.println("======================================================================");
            System.out.print("> Elige una opción (0-2): ");

            if (!scanner.hasNextLine()) {
                running = false;
                break;
            }

            String mainOption = scanner.nextLine().trim();

            switch (mainOption) {
                case "1" -> runTestWorkflow(scanner, manifest, student, progressManager);
                case "2" -> StatsUI.renderRadarScreen(scanner, manifest, student, progressManager);
                case "0" -> {
                    System.out.println("\n[!] Guardando progreso en 'progress.json'...");
                    progressManager.saveStudent(student);
                    System.out.println("[OK] ¡Sesión guardada con éxito! ¡Hasta pronto, " + student.getName() + "!");
                    running = false;
                }
                default -> System.out.println("[!] Opción no válida. Por favor, introduce 0, 1 o 2.");
            }
        }
        scanner.close();
    }

    private static boolean isExitCommand(String input) {
        if (input == null) return false;
        String clean = input.trim().toLowerCase();
        return clean.equals("0") || clean.startsWith("0") || 
               clean.equals("q") || clean.startsWith("q") ||
               clean.equals("salir") || clean.equals("exit") || 
               clean.equals("cancelar") || clean.equals("fin") || clean.equals("quit");
    }

    private static void runTestWorkflow(Scanner scanner, Manifest manifest, Student student, ProgressManager progressManager) {
        List<ModuleInfo> modules = manifest.getModules();
        if (modules == null || modules.isEmpty()) {
            System.out.println("[!] No hay módulos disponibles en el manifiesto.");
            return;
        }

        ModuleInfo selectedModule = null;
        while (selectedModule == null) {
            System.out.println("\n======================================================================");
            System.out.println("                  SELECCIÓN DE MÓDULO FORMATIVO");
            System.out.println("======================================================================");
            for (int i = 0; i < modules.size(); i++) {
                ModuleInfo m = modules.get(i);
                System.out.printf(" [ %d ] %s - %s (%d UTs)\n", (i + 1), m.getId(), m.getName(), m.getUnits().size());
            }
            System.out.println(" [ 0 ] Cancelar y volver al menú principal");
            System.out.println("======================================================================");
            System.out.print("> Elige un módulo (1-" + modules.size() + " o 0 para cancelar): ");

            if (!scanner.hasNextLine()) return;
            String modInput = scanner.nextLine().trim();
            if ("0".equals(modInput) || isExitCommand(modInput)) return;

            try {
                int modIndex = Integer.parseInt(modInput) - 1;
                if (modIndex >= 0 && modIndex < modules.size()) {
                    selectedModule = modules.get(modIndex);
                } else {
                    System.out.println("[!] Opción fuera de rango. Selecciona un número entre 1 y " + modules.size() + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Entrada no válida. Introduce el número del módulo deseado.");
            }
        }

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
        System.out.print("> Elige UTs (ej: '1', '1-3', '1,3,5', '0' o ENTER para todas): ");

        if (!scanner.hasNextLine()) return;
        String unitInput = scanner.nextLine().trim();
        if ("0".equals(unitInput)) {
            System.out.println("[OK] Selección cancelada.");
            return;
        }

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
                System.out.print("> [LOCK] Introduce la clave para descifrar '" + jsonFile + "' (o '0' para cancelar): ");
                if (!scanner.hasNextLine()) return;
                String password = scanner.nextLine().trim();
                if ("0".equals(password) || isExitCommand(password)) {
                    System.out.println("[OK] Operación cancelada.");
                    return;
                }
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

        GameMode mode = GameMode.SIMULACRO;
        boolean validMode = false;
        while (!validMode) {
            System.out.println("\n======================================================================");
            System.out.println("                     MODOS DE JUEGO");
            System.out.println("======================================================================");
            System.out.println(" [ 1 ] Simulacro de Examen (Evaluación cronometrada, feedback al final)");
            System.out.println(" [ 2 ] Modo Entrenamiento (Feedback inmediato solo si fallas o dudas)");
            System.out.println(" [ 3 ] Modo Tutor (Explicación detallada tras cada pregunta)");
            System.out.println(" [ 0 ] Cancelar y volver");
            System.out.println("======================================================================");
            System.out.print("> Elige modo (1-3 o 0 para cancelar) [Por defecto 1]: ");

            if (!scanner.hasNextLine()) return;
            String modeInput = scanner.nextLine().trim();

            if ("0".equals(modeInput) || isExitCommand(modeInput)) {
                System.out.println("[OK] Selección cancelada.");
                return;
            }

            if (modeInput.isEmpty() || "1".equals(modeInput)) {
                mode = GameMode.SIMULACRO;
                validMode = true;
            } else if ("2".equals(modeInput)) {
                mode = GameMode.ENTRENAMIENTO;
                validMode = true;
            } else if ("3".equals(modeInput)) {
                mode = GameMode.TUTOR;
                validMode = true;
            } else {
                System.out.println("[!] Opción de modo no válida. Por favor, elige 1, 2, 3 o 0.");
            }
        }

        int questionLimit = allQuestions.size();
        int timeLimitMinutes = 0;

        if (mode == GameMode.SIMULACRO) {
            int customLimit = ConsoleUI.promptForSimulacroQuestions(scanner);
            if (customLimit <= 0) {
                System.out.println("[OK] Cancelado.");
                return;
            }
            questionLimit = Math.min(customLimit, allQuestions.size());
            timeLimitMinutes = ConsoleUI.promptForSimulacroTime(scanner);
        }

        List<Question> activeQuestions = TestEngine.selectPrioritizedQuestions(allQuestions, student, questionLimit);

        ConsoleUI.printSecurityGuide();

        System.out.println("[*] ¡Comenzando la prueba! (" + activeQuestions.size() + " preguntas cargadas)");
        if (timeLimitMinutes > 0) {
            System.out.println("[!] Temporizador activo: " + timeLimitMinutes + " minutos límite para finalizar el examen.");
        }
        System.out.println("[!] Recuerda: puedes teclear '0', 'Q' o 'salir' en cualquier pregunta para finalizar la partida.\n");

        Map<String, Boolean> userResults = new LinkedHashMap<>();
        Map<String, String> userCbmLevels = new LinkedHashMap<>();
        int correctCount = 0;

        long startTimeMs = System.currentTimeMillis();

        for (int i = 0; i < activeQuestions.size(); i++) {
            if (timeLimitMinutes > 0) {
                long elapsedMinutes = (System.currentTimeMillis() - startTimeMs) / (60 * 1000L);
                if (elapsedMinutes >= timeLimitMinutes) {
                    System.out.println("\n======================================================================");
                    System.out.println(" [!] ¡TIEMPO AGOTADO! Has alcanzado el límite de " + timeLimitMinutes + " min de Simulacro.");
                    System.out.println("======================================================================");
                    break;
                }
            }

            Question q = activeQuestions.get(i);
            System.out.printf("\n--- Pregunta %d / %d ---\n", (i + 1), activeQuestions.size());
            System.out.println(q.getStatement() + "\n");

            List<String> opts = q.getOptions();
            for (int j = 0; j < opts.size(); j++) {
                char label = (char) ('A' + j);
                String optText = opts.get(j).replaceAll("(?i)^[a-d][)\\.]\\s*", "");
                System.out.printf("  [ %c ] %s\n", label, optText);
            }
            System.out.println("  --------------------------------------------------");
            System.out.println("  [ 0 ] Finalizar y salir de la prueba ahora");

            boolean questionExited = false;
            String ansInput = "";
            boolean validAns = false;
            int selectedOpt = 0;
            String cbmLevel = "C2";

            while (!validAns) {
                System.out.print("\n> Tu respuesta (Ej: B1 [Alta], A2 [Media], C3 [Duda] o '0' para salir): ");
                if (!scanner.hasNextLine()) {
                    questionExited = true;
                    break;
                }
                ansInput = scanner.nextLine().trim();

                if (isExitCommand(ansInput)) {
                    System.out.println("\n[!] Salida anticipada solicitada por el usuario.");
                    questionExited = true;
                    break;
                }

                if (ConsoleUI.isValidQuestionResponse(ansInput)) {
                    Map.Entry<Integer, String> parsed = ConsoleUI.parseCbmResponse(ansInput);
                    selectedOpt = parsed.getKey();
                    cbmLevel = parsed.getValue();
                    validAns = true;
                } else {
                    System.out.println("[!] Debes incluir la letra de la opción (A, B, C o D). Ejemplos: 'b' (Seguridad Media por defecto), 'b1' (Alta), 'b3' (Duda).");
                }
            }

            if (questionExited) {
                break;
            }

            boolean isCorrect = (selectedOpt == q.getAnswerIndex());
            userResults.put(q.getId(), isCorrect);
            userCbmLevels.put(q.getId(), cbmLevel);

            if (isCorrect) correctCount++;

            // Actualizar el progreso individual de la pregunta en la memoria del estudiante
            progressManager.recordQuestionAnswer(student, q.getId(), isCorrect, cbmLevel);

            boolean showFeedback = (mode == GameMode.TUTOR) || 
                                   (mode == GameMode.ENTRENAMIENTO && (!isCorrect || "C3".equalsIgnoreCase(cbmLevel)));

            if (showFeedback) {
                char userLabel = (char) ('A' + selectedOpt);
                char correctLabel = (char) ('A' + q.getAnswerIndex());
                String secLabel = ConsoleUI.getSecurityLevelLabel(cbmLevel);

                String correctOptText = (opts != null && q.getAnswerIndex() >= 0 && q.getAnswerIndex() < opts.size())
                        ? opts.get(q.getAnswerIndex()).replaceAll("(?i)^[a-d][)\\.]\\s*", "") : "";

                System.out.println("\n----------------------------------------------------------------------");
                if (isCorrect) {
                    System.out.printf("[+] CORRECTO | Tu respuesta: %c (%s)\n", userLabel, secLabel);
                    System.out.println("----------------------------------------------------------------------");
                    System.out.printf("[✓] Respuesta Correcta: [ %c ] %s\n", correctLabel, correctOptText);
                } else {
                    System.out.printf("[-] INCORRECTO | Tu respuesta: %c (%s)\n", userLabel, secLabel);
                    System.out.println("----------------------------------------------------------------------");

                    if (q.getOptionExplanations() != null) {
                        String optionKey = String.valueOf(userLabel);
                        String distractorExp = q.getOptionExplanations().get(optionKey);
                        if (distractorExp != null && !distractorExp.isEmpty()) {
                            System.out.printf("[!] ¿Por qué es incorrecta tu opción [ %c ]?\n    %s\n\n", userLabel, distractorExp);
                        }
                    }

                    System.out.printf("[✓] Respuesta Correcta: [ %c ] %s\n", correctLabel, correctOptText);
                }

                String theoryExp = q.getEffectiveExplanation();
                if (theoryExp != null && !theoryExp.isEmpty()) {
                    System.out.println("\n💡 Explicación Teórica:");
                    System.out.println("    " + theoryExp);
                }
                System.out.println("----------------------------------------------------------------------");
                System.out.print("[ Pulsa ENTER para continuar a la siguiente pregunta... ]");
                if (scanner.hasNextLine()) scanner.nextLine();
            }
        }

        int totalAnswered = userResults.size();

        if (totalAnswered == 0) {
            System.out.println("\n[OK] Prueba cancelada sin respuestas registradas. Volviendo al Menú Principal...\n");
            return;
        }

        double academicScore = ((double) correctCount / totalAnswered) * 10.0;

        System.out.println("\n======================================================================");
        System.out.println("                 INFORME DE EVALUACIÓN Y RENDIMIENTO");
        System.out.println("======================================================================");
        System.out.printf(" Preguntas respondidas : %d de %d (%d acertadas | %d falladas)\n", totalAnswered, activeQuestions.size(), correctCount, (totalAnswered - correctCount));
        System.out.printf(" * Nota Académica Examen: %.2f / 10.00\n", academicScore);
        System.out.println("======================================================================");

        progressManager.saveStudent(student);

        ConsoleUI.renderPostTestMenu(scanner, student, selectedModule, activeQuestions, userResults, userCbmLevels);
    }
}
