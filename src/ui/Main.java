package ui;

import controller.TestEngine;
import model.*;
import service.AssetLoader;
import service.ProgressManager;
import service.StudyAnalytics;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Punto de entrada principal de la aplicación DAM Study Center.
 * Configura automáticamente la consola UTF-8 en Windows al arrancar.
 * Ubicación: src/ui/Main.java
 */
public class Main {

    public static void main(String[] args) {
        // 0. CONFIGURACIÓN AUTOMÁTICA DE UTF-8 EN WINDOWS (Para acentos, ñ y símbolos ● ○ █ ┼)
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").inheritIO().start().waitFor();
            } catch (Exception ignored) {}
        }

        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {}

        ConsoleUI.printHeader();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        // 1. Carga del historial del estudiante
        Student student = ProgressManager.loadProgress(scanner);

        // 2. Carga del catálogo principal
        Manifest manifest = AssetLoader.loadManifestFromJson("manifest.json");

        if (manifest == null || manifest.getModules() == null || manifest.getModules().isEmpty()) {
            System.out.println("[INFO] No se encontró 'manifest.json'. Ejecutando sesión demo...");
            runDemoSession(scanner, student);
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("======================================================================");
            System.out.println("   MENÚ PRINCIPAL -- DAM STUDY CENTER (" + student.getName() + ")");
            System.out.println("======================================================================");
            System.out.println(" 1. Seleccionar Módulo y Estudiar");
            System.out.println(" 2. Ver Mi Progreso y Diagnóstico Global (StatsUI)");
            System.out.println(" 0. Salir del programa");
            System.out.println("======================================================================");
            System.out.print("> Elige una opción (0-2): ");

            String mainMenuChoice = scanner.nextLine().trim();

            if ("0".equals(mainMenuChoice)) {
                System.out.println("\n[!] ¡Hasta pronto, " + student.getName() + "! Guardando sesión...");
                running = false;
                break;
            } else if ("2".equals(mainMenuChoice)) {
                openStatsUI(student, scanner);
                continue;
            } else if (!"1".equals(mainMenuChoice)) {
                System.out.println("[!] Opción no válida. Por favor, introduce 1, 2 o 0.\n");
                continue;
            }

            // Clasificación de módulos
            List<ModuleInfo> availableModules = new ArrayList<>();
            List<ModuleInfo> upcomingModules = new ArrayList<>();
            Map<String, List<UnitInfo>> moduleAvailableUnitsMap = new HashMap<>();
            Map<String, List<UnitInfo>> moduleUpcomingUnitsMap = new HashMap<>();

            for (ModuleInfo module : manifest.getModules()) {
                List<UnitInfo> availUnits = new ArrayList<>();
                List<UnitInfo> upcUnits = new ArrayList<>();

                if (module.getUnits() != null) {
                    for (UnitInfo unit : module.getUnits()) {
                        Quiz q = AssetLoader.loadQuizFromJson(unit.getFile());
                        if (q != null && q.getQuestions() != null && !q.getQuestions().isEmpty()) {
                            availUnits.add(unit);
                        } else {
                            upcUnits.add(unit);
                        }
                    }
                }

                moduleAvailableUnitsMap.put(module.getId(), availUnits);
                moduleUpcomingUnitsMap.put(module.getId(), upcUnits);

                if (!availUnits.isEmpty()) {
                    availableModules.add(module);
                } else {
                    upcomingModules.add(module);
                }
            }

            // SELECCIÓN DE MÓDULO
            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("MÓDULOS DISPONIBLES (" + availableModules.size() + "):");
            System.out.println("----------------------------------------------------------------------");

            for (int i = 0; i < availableModules.size(); i++) {
                ModuleInfo m = availableModules.get(i);
                int availCount = moduleAvailableUnitsMap.get(m.getId()).size();
                System.out.println(" " + (i + 1) + ". [" + m.getId() + "] " + m.getName() + " (" + availCount + " UT" + (availCount > 1 ? "s" : "") + " disponible" + (availCount > 1 ? "s" : "") + ")");
            }

            if (!upcomingModules.isEmpty()) {
                System.out.println("\n[PRÓXIMAMENTE] (" + upcomingModules.size() + " módulos en desarrollo):");
                for (ModuleInfo m : upcomingModules) {
                    System.out.println(" - [" + m.getId() + "] " + m.getName());
                }
            }

            System.out.println("\n 0. Volver al menú principal\n");
            System.out.print("> Selecciona un módulo disponible (1-" + availableModules.size() + " o 0 para Volver): ");
            String moduleInput = scanner.nextLine().trim();

            int moduleChoice = -1;
            try {
                moduleChoice = Integer.parseInt(moduleInput);
            } catch (NumberFormatException ignored) {}

            if (moduleChoice == 0) {
                continue;
            }

            if (moduleChoice < 1 || moduleChoice > availableModules.size()) {
                System.out.println("[!] Opción no válida. Volviendo al menú principal...");
                continue;
            }

            ModuleInfo selectedModule = availableModules.get(moduleChoice - 1);
            System.out.println("\n[OK] Módulo seleccionado: " + selectedModule.getName());

            // SELECCIÓN DE UNIDADES
            List<UnitInfo> availableUnits = moduleAvailableUnitsMap.get(selectedModule.getId());
            List<UnitInfo> upcomingUnits = moduleUpcomingUnitsMap.get(selectedModule.getId());

            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("UNIDADES EN " + selectedModule.getId() + ":");
            System.out.println("----------------------------------------------------------------------");

            System.out.println("Unidades Disponibles (" + availableUnits.size() + "):");
            for (int i = 0; i < availableUnits.size(); i++) {
                UnitInfo u = availableUnits.get(i);
                System.out.println(" " + (i + 1) + ". " + u.getId() + " - " + u.getTitle());
            }

            if (!upcomingUnits.isEmpty()) {
                System.out.println("\n[PRÓXIMAMENTE] (" + upcomingUnits.size() + " unidades en desarrollo):");
                for (UnitInfo u : upcomingUnits) {
                    System.out.println(" - " + u.getId() + " - " + u.getTitle());
                }
            }

            System.out.println("\n> Indica las unidades a evaluar (Ejemplos: '1', '1-2' o Pulsa Enter para TODAS las disponibles):");
            System.out.print("> Selección: ");
            String unitInput = scanner.nextLine().trim();

            List<Integer> selectedUnitIndexes = ConsoleUI.parseUnitSelection(unitInput, availableUnits.size());

            if (selectedUnitIndexes.isEmpty()) {
                for (int i = 1; i <= availableUnits.size(); i++) {
                    selectedUnitIndexes.add(i);
                }
                System.out.println("[INFO] Evaluando TODAS las unidades disponibles del módulo.");
            } else {
                System.out.println("[OK] Unidades seleccionadas: " + selectedUnitIndexes);
            }

            List<Question> poolQuestions = new ArrayList<>();
            for (int unitIdx : selectedUnitIndexes) {
                UnitInfo unitInfo = availableUnits.get(unitIdx - 1);
                Quiz quiz = AssetLoader.loadQuizFromJson(unitInfo.getFile());
                if (quiz != null && quiz.getQuestions() != null) {
                    poolQuestions.addAll(quiz.getQuestions());
                }
            }

            // SELECCIÓN DE MODO
            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("MODO DE ESTUDIO / EVALUACIÓN:");
            System.out.println("----------------------------------------------------------------------");
            System.out.println(" 1. [SIMULACRO] (Con tiempo límite y evaluación al final)");
            System.out.println(" 2. [ENTRENAMIENTO] (Corrección inmediata en fallos y dudas)");
            System.out.println(" 3. [MODO TUTOR] (Explicación continua y diagnóstico tras cada pregunta)");
            System.out.print("> Elige el modo (1-3) [Por defecto: 3]: ");

            String modeInput = scanner.nextLine().trim();
            GameMode selectedMode = GameMode.TUTOR;

            if ("1".equals(modeInput)) {
                selectedMode = GameMode.SIMULACRO;
            } else if ("2".equals(modeInput)) {
                selectedMode = GameMode.ENTRENAMIENTO;
            }

            System.out.println("[OK] Modo activo: " + selectedMode.getDescription());

            int maxQuestions = poolQuestions.size();
            int timeLimitMinutes = 60;

            if (selectedMode == GameMode.SIMULACRO) {
                maxQuestions = ConsoleUI.promptForSimulacroQuestions();
                timeLimitMinutes = ConsoleUI.promptForSimulacroTime();
                System.out.println("[INFO] Simulacro configurado: " + maxQuestions + " preguntas | " + timeLimitMinutes + " min.");
            }

            // EJECUCIÓN
            List<Question> activeQuestions = TestEngine.prioritizeQuestions(poolQuestions, student, maxQuestions);

            System.out.println("\n======================================================================");
            System.out.println("COMIENZA LA SESIÓN (" + activeQuestions.size() + " preguntas seleccionadas)");
            System.out.println("======================================================================");

            double totalCbmScore = 0.0;
            int currentCount = 0;
            long startTimeMs = System.currentTimeMillis();

            for (Question q : activeQuestions) {
                currentCount++;
                System.out.println("\n----------------------------------------------------------------------");
                System.out.println("PREGUNTA " + currentCount + "/" + activeQuestions.size() + " (ID: " + q.getId() + ")");
                System.out.println("----------------------------------------------------------------------");
                System.out.println(q.getStatement());
                System.out.println();

                for (int i = 0; i < q.getOptions().size(); i++) {
                    char letter = (char) ('A' + i);
                    String cleanOption = q.getOptions().get(i).replaceAll("^[a-dA-D][\\)\\.\\s]+", "");
                    System.out.println(" " + letter + ") " + cleanOption);
                }

                System.out.println("\n[NIVEL DE CERTEZA]: 1 (Alta) | 2 (Media) | 3 (Duda)");
                System.out.print("> Respuesta y Certeza (Ej: 'B 1', 'B1' o 'B'): ");

                String userInput = scanner.nextLine();
                Map.Entry<Integer, String> parsed = ConsoleUI.parseCbmResponse(userInput);

                if (parsed == null) {
                    parsed = new AbstractMap.SimpleEntry<>(0, "C1");
                }

                int selectedOption = parsed.getKey();
                String cbmLevel = parsed.getValue();

                boolean isCorrect = (selectedOption == q.getAnswerIndex());
                double score = StudyAnalytics.calculateCbmScore(isCorrect, cbmLevel);
                totalCbmScore += score;

                UserAnswer history = student.getOrCreateAnswerHistory(q.getId());
                history.registerAnswer(isCorrect, cbmLevel);
                ProgressManager.saveProgress(student);

                if (selectedMode == GameMode.TUTOR) {
                    System.out.println("\n----------------------------------------------------------------------");
                    System.out.println("[RESULTADO]: " + (isCorrect ? "[CORRECTO]" : "[INCORRECTO]"));
                    System.out.println("[DIAGNÓSTICO]: " + StudyAnalytics.getCbmDiagnosis(isCorrect, cbmLevel));
                    System.out.println("[EXPLICACIÓN TÉCNICA]: " + q.getExplanation());
                } else if (selectedMode == GameMode.ENTRENAMIENTO) {
                    if (!isCorrect || cbmLevel.equalsIgnoreCase("C3")) {
                        System.out.println("\n----------------------------------------------------------------------");
                        System.out.println("[RESULTADO]: " + (isCorrect ? "[ACIERTO CON DUDA]" : "[INCORRECTO]"));
                        System.out.println("[EXPLICACIÓN TÉCNICA]: " + q.getExplanation());
                    }
                }
            }

            long elapsedTimeMin = (System.currentTimeMillis() - startTimeMs) / 60000;

            System.out.println("\n======================================================================");
            System.out.println("INFORME FINAL DE LA PARTIDA -- " + selectedModule.getName());
            System.out.println("======================================================================");
            System.out.println(" |- Estudiante: " + student.getName());
            System.out.println(" |- Modo de juego: " + selectedMode.name());
            System.out.println(" |- Preguntas completadas: " + currentCount + "/" + activeQuestions.size());
            System.out.println(" |- Puntuación Acumulada: " + totalCbmScore + " pts");
            System.out.println(" |- Tiempo empleado: " + (elapsedTimeMin < 1 ? "< 1 min" : elapsedTimeMin + " min"));
            System.out.println("======================================================================\n");
        }

        System.out.println("[!] ¡Gracias por estudiar con DAM Study Center, " + student.getName() + "!");
        scanner.close();
    }

    private static void openStatsUI(Student student, Scanner scanner) {
        boolean inStats = true;
        while (inStats) {
            List<StatsUI.ModuleStats> statsList = StudyAnalytics.calculateAllModuleStats(student);
            StatsUI.renderGlobalStats(statsList);

            System.out.print("\n Introduce número de módulo [1.." + statsList.size() + "] o 0 para volver al Menú Principal: ");
            String choice = scanner.nextLine().trim();

            if ("0".equals(choice)) {
                inStats = false;
            } else {
                try {
                    int selectedIndex = Integer.parseInt(choice) - 1;
                    if (selectedIndex >= 0 && selectedIndex < statsList.size()) {
                        StatsUI.ModuleStats mod = statsList.get(selectedIndex);
                        boolean inDetail = true;
                        while (inDetail) {
                            StatsUI.renderModuleDetail(mod);
                            System.out.print("\n Selecciona una opción: ");
                            String input = scanner.nextLine().trim();

                            if ("0".equals(input)) {
                                inDetail = false;
                            } else if ("1".equals(input)) {
                                System.out.println("\n🚀 Presiona Enter para volver...");
                                scanner.nextLine();
                                inDetail = false;
                            } else {
                                System.out.println("❌ Opción no válida. Introduce 0 o 1.");
                            }
                        }
                    } else {
                        System.out.println("❌ Número fuera de rango. Selecciona entre 1 y " + statsList.size() + ".");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ Entrada no válida. Por favor, escribe un número.");
                }
            }
        }
    }

    private static void runDemoSession(Scanner scanner, Student student) {
        Quiz demo = createDemoQuiz();
        System.out.println("Cuestionario demo: " + demo.getTitle());
    }

    private static Quiz createDemoQuiz() {
        Quiz demo = new Quiz();
        demo.setId("SI_UT01_DEMO");
        demo.setSubjectId("SI");
        demo.setUnitId("UT01");
        demo.setTitle("UT01 - Explotación de sistemas microinformáticos (Demo)");

        List<Question> questions = new ArrayList<>();

        Question q1 = new Question(
                "PREG_SI_UT01_001",
                "¿Cuál es la función principal del proceso POST al encender un ordenador?",
                Arrays.asList(
                        "Cargar la interfaz gráfica del sistema operativo en memoria RAM.",
                        "Comprobar el estado del hardware esencial antes de iniciar el arranque.",
                        "Asignar direcciones IP dinámicas a las tarjetas de red detectadas.",
                        "Crear las particiones lógicas del disco duro principal."
                ),
                1,
                "El POST es la rutina inicial de la BIOS/UEFI que comprueba la RAM, CPU y componentes básicos.",
                null, false, false, null
        );

        questions.add(q1);
        demo.setQuestions(questions);
        return demo;
    }
}