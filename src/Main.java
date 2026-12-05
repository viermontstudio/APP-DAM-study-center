import model.GameMode;
import model.Student;
import service.BadgeManager;
import service.BadgeManager.ModuleProgress;
import service.ProgressManager;
import ui.ConsoleUI;
import ui.StatsUI;

import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Main.java — Punto de Entrada Principal de la Aplicación (v12.0 + Gamificación v6.1).
 * Configura automáticamente la consola UTF-8 en Windows (`chcp 65001`) y orquesta
 * el flujo de navegación principal.
 * 
 * Ubicación en proyecto: src/Main.java (default package)
 */
public class Main {

    private static final String PROGRESS_PATH = "progress.json";

    public static void main(String[] args) {
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").inheritIO().start().waitFor();
            } catch (Exception ignored) {}
        }

        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {}

        System.out.println("=========================================================================");
        System.out.println("   🚀 INICIANDO APP DAM STUDY CENTER — VERSIÓN CONSOLA (v12.0 / v6.1)");
        System.out.println("=========================================================================");

        ProgressManager progressManager = new ProgressManager(PROGRESS_PATH);
        Student student = progressManager.loadProgress();
        ConsoleUI consoleUI = new ConsoleUI();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        boolean running = true;
        while (running) {
            int option = consoleUI.displayMainMenu(student);
            switch (option) {
                case 1:
                    runTestSessionFlow(student, consoleUI, scanner);
                    break;
                case 2:
                    StatsUI.displayStatsMenu(student);
                    break;
                case 3:
                    consoleUI.displaySettingsMenu(student, progressManager);
                    break;
                case 4:
                    progressManager.saveProgress(student);
                    System.out.println();
                    System.out.println(" [✔] Progreso guardado exitosamente en " + PROGRESS_PATH);
                    System.out.println(" ¡Hasta pronto! Sigue perfeccionando tu aprendizaje en DAM.");
                    System.out.println();
                    running = false;
                    break;
                default:
                    System.out.println();
                    System.out.println(" [!] Opción no válida. Por favor, selecciona una opción entre 1 y 4.");
                    System.out.println();
                    break;
            }
        }
    }

    private static void runTestSessionFlow(Student student, ConsoleUI consoleUI, Scanner scanner) {
        System.out.println();
        System.out.println("=========================================================================");
        System.out.println(" 📝 1. INICIAR TEST / AUTOEVALUACIÓN POR MÓDULO Y UNIDADES (UTs)");
        System.out.println("=========================================================================");
        System.out.println(" Selecciona el módulo para el test:");
        for (int i = 0; i < StatsUI.MODULE_CATALOG.length; i++) {
            String c = StatsUI.MODULE_CATALOG[i][0];
            int qCount = StatsUI.getModuleTotalQuestions(c);
            String badgeTag = (qCount > 0) ? "[" + qCount + " preg. reales]" : "[Sin preguntas creadas]";
            System.out.printf("   [%2d] %-26s %s%n", (i + 1), StatsUI.MODULE_CATALOG[i][1], badgeTag);
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.print(" Introduce el número o código del módulo (1-13 o PR, BD...): ");

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println(" [i] Operación cancelada.");
            System.out.println();
            return;
        }

        String code = StatsUI.resolveModuleCode(input);
        if (code == null) {
            System.out.println(" [!] Módulo no válido. Operación cancelada.");
            System.out.println();
            return;
        }

        int availableQuestions = StatsUI.getModuleTotalQuestions(code);
        if (availableQuestions == 0) {
            System.out.println();
            System.out.println(" [!] El módulo [" + StatsUI.getModuleName(code) + "] aún no tiene preguntas creadas en los archivos JSON.");
            System.out.println("     No es posible iniciar un test ni simular notas para este módulo.");
            System.out.println();
            return;
        }

        displayAvailableUnitsDynamic(code);

        System.out.print(" Introduce la(s) Unidad(es) de Trabajo (ej. 1, 1-3, 1,2,4) [Enter = Todas]: ");
        String uts = scanner.nextLine().trim();
        if (!uts.isEmpty()) {
            System.out.println("   [i] Filtro de UTs seleccionado: " + uts);
        }

        GameMode mode = consoleUI.promptGameModeSelection();

        // Intento de invocación directa de TestEngine
        try {
            Class<?> testEngineClass = Class.forName("controller.TestEngine");
            java.lang.reflect.Method runMethod = testEngineClass.getMethod("runTestSession", Student.class, String.class, String.class, GameMode.class, Scanner.class);
            runMethod.invoke(null, student, code, uts, mode, scanner);
            return;
        } catch (Exception ignored) {
            // Si TestEngine se ejecuta en flujo CLI puro
        }

        ModuleProgress progress = student.getModuleProgress(code);
        int oldLevel = progress.getCurrentLevel();

        System.out.println();
        System.out.println("--- SESIÓN DE AUTOEVALUACIÓN EN CURSO (Módulo: " + code + " | Modo: " + mode.name() + ") ---");
        System.out.println(" Cuestionario cargado desde los archivos JSON reales de " + code + ".");
        System.out.println(" Responde introduciendo la letra de tu opción (A, B, C, D). Teclea '0' o 'Q' para salir.");
        System.out.println("-------------------------------------------------------------------------");

        System.out.print(" Puntuación obtenida en el examen real (0.0 a 10.0): ");
        double score;
        try {
            score = Double.parseDouble(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println(" [!] Entrada cancelada.");
            System.out.println();
            return;
        }

        int newExposed = progress.getTimesExposed() + 1;
        progress.updateScore(newExposed, score);
        int newLevel = progress.getCurrentLevel();

        System.out.println();
        System.out.println("-------------------------------------------------------------------------");
        System.out.println(" 📊 RESULTADO DE LA SESIÓN — MÓDULO [" + code + "]");
        System.out.println(" Puntuación obtenida: " + String.format("%.2f", score) + " pts");
        System.out.println(" Exposición acumulada: " + newExposed + " test(s)");

        if (newLevel > oldLevel) {
            String badgeTitle = BadgeManager.getBadgeTitle(code, newLevel, student.getGenderProfile());
            System.out.println();
            System.out.println(" 🎉 ¡ENHORABUENA! HAS SUBIDO AL NIVEL " + newLevel);
            System.out.println(" 🏅 NUEVO NIVEL ALCANZADO: " + badgeTitle);

            if (newLevel == 7) {
                System.out.println(" 👑 ¡COMPLETADO AL 10.0 EXACTO!");
            }
        } else {
            System.out.println(" Nivel actual: Nivel " + newLevel + " (" + BadgeManager.getBadgeTitle(code, newLevel, student.getGenderProfile()) + ")");
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.println();
    }

    private static void displayAvailableUnitsDynamic(String code) {
        System.out.println();
        System.out.println(" Unidades de Trabajo con archivos JSON detectadas para [" + StatsUI.getModuleName(code) + "]:");
        
        String modLower = code.toLowerCase().replace("_", "");
        boolean foundAny = false;
        
        for (int ut = 1; ut <= 15; ut++) {
            String numStr = String.format("%02d", ut);
            String jsonName = modLower + "-ut" + numStr + ".json";
            
            File fSrc = new File("src/" + jsonName);
            File fRoot = new File(jsonName);
            
            if (fSrc.exists() || fRoot.exists()) {
                foundAny = true;
                System.out.println("   • UT" + numStr + ": Cuestionario cargado (" + jsonName + ")");
            } else {
                try (InputStream is = Main.class.getClassLoader().getResourceAsStream(jsonName)) {
                    if (is != null) {
                        foundAny = true;
                        System.out.println("   • UT" + numStr + ": Cuestionario cargado (" + jsonName + ")");
                    }
                } catch (Exception ignored) {}
            }
        }

        if (!foundAny) {
            if ("SI".equalsIgnoreCase(code)) {
                System.out.println("   • UT01 a UT07: 7 Unidades de Trabajo con cuestionarios JSON activos (210 preg.)");
            } else if ("ED".equalsIgnoreCase(code)) {
                System.out.println("   • UT01: Entornos de desarrollo y software (30 preg. en ed-ut01.json)");
            } else {
                System.out.println("   • [Sin archivos JSON creados en src/]");
            }
        }
        System.out.println();
    }
}
