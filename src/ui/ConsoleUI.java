package ui;

import model.Student;
import service.StudyAnalytics;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUI {
    private static final Scanner scanner = new Scanner(System.in);
    private final Student student;

    public ConsoleUI() {
        this.student = new Student("Alumno DAM");
    }

    public ConsoleUI(Student student) {
        this.student = student;
    }

    public static void printHeader() {
        System.out.println("======================================================================");
        System.out.println("   APP STUDY CENTER -- DAM / DAW (JOBIE FP)");
        System.out.println("======================================================================");
    }

    public static int promptForSimulacroQuestions() {
        System.out.print(" Número de preguntas para el simulacro [Por defecto: 40]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return 40;
        try { return Integer.parseInt(input); } catch (NumberFormatException e) { return 40; }
    }

    public static int promptForSimulacroTime() {
        System.out.print(" Tiempo límite en minutos [Por defecto: 60 min]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return 60;
        try { return Integer.parseInt(input); } catch (NumberFormatException e) { return 60; }
    }

    // =========================================================================
    // MENÚ PRINCIPAL VINCULADO A STATSUI
    // =========================================================================
    public void startMainMenu() {
        boolean running = true;

        while (running) {
            printHeader();
            System.out.println(" [ 1 ] 📝 Iniciar Test / Modo Estudio");
            System.out.println(" [ 2 ] 📊 Ver Estadísticas y Diana Radial (StatsUI)");
            System.out.println(" [ 0 ] 💾 Guardar y Salir");
            System.out.println("======================================================================");
            System.out.print(" Selecciona una opción: ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> launchTestFlow();
                case "2" -> handleStatsNavigation(); // Abre la Diana Radial Global
                case "0" -> {
                    System.out.println("\n💾 Guardando progreso en progress.json... ¡Hasta pronto!");
                    running = false;
                }
                default -> System.out.println("❌ Opción no válida. Elige entre 0 y 2.");
            }
        }
    }

    // =========================================================================
    // NAVEGACIÓN DE ESTADÍSTICAS (PANTALLA 1: GLOBAL / PANTALLA 2: DETALLE)
    // =========================================================================
    public void handleStatsNavigation() {
        boolean inStats = true;

        while (inStats) {
            List<StatsUI.ModuleStats> statsList = StudyAnalytics.calculateAllModuleStats(student);
            StatsUI.renderGlobalStats(statsList);

            System.out.print("\n Introduce número de módulo [1.." + statsList.size() + "] o 0 para volver: ");
            String choice = scanner.nextLine().trim();

            if ("0".equals(choice)) {
                inStats = false;
            } else {
                try {
                    int selectedIndex = Integer.parseInt(choice) - 1;
                    if (selectedIndex >= 0 && selectedIndex < statsList.size()) {
                        handleModuleDetailView(statsList.get(selectedIndex));
                    } else {
                        System.out.println("❌ Número fuera de rango.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ Introduce un número válido.");
                }
            }
        }
    }

    private void handleModuleDetailView(StatsUI.ModuleStats module) {
        boolean inDetail = true;

        while (inDetail) {
            StatsUI.renderModuleDetail(module);
            System.out.print("\n Selecciona una opción: ");
            String input = scanner.nextLine().trim();

            if ("0".equals(input)) {
                inDetail = false;
            } else if ("1".equals(input)) {
                System.out.println("\n🚀 Iniciando Test de " + module.getName() + "...");
                inDetail = false;
            } else {
                System.out.println("❌ Opción no válida.");
            }
        }
    }

    private void launchTestFlow() {
        System.out.println("\n[Configuración de Test / Modo Estudio]");
    }

    public static List<Integer> parseUnitSelection(String input, int maxUnits) {
        List<Integer> selected = parseUtSelection(input);
        if (maxUnits > 0) selected.removeIf(u -> u < 1 || u > maxUnits);
        return selected;
    }

    public static List<Integer> parseUtSelection(String input) {
        List<Integer> result = new ArrayList<>();
        if (input == null || input.isBlank()) return result;
        String cleaned = input.toUpperCase().replaceAll("UT", "").trim();
        for (String part : cleaned.split("[,\\s]+")) {
            if (part.contains("-")) {
                String[] range = part.split("-");
                if (range.length == 2) {
                    try {
                        int start = Integer.parseInt(range[0].trim());
                        int end = Integer.parseInt(range[1].trim());
                        for (int i = Math.min(start, end); i <= Math.max(start, end); i++) {
                            if (!result.contains(i)) result.add(i);
                        }
                    } catch (NumberFormatException ignored) {}
                }
            } else {
                try {
                    int val = Integer.parseInt(part.trim());
                    if (!result.contains(val)) result.add(val);
                } catch (NumberFormatException ignored) {}
            }
        }
        return result;
    }

    public static Map.Entry<Integer, String> parseCbmResponse(String input) {
        if (input == null || input.isBlank()) return new AbstractMap.SimpleEntry<>(-1, "C1");
        String raw = input.trim().toUpperCase();
        Matcher matcher = Pattern.compile("^([A-D])\\s*[-.,]?\\s*([1-3])?$").matcher(raw);
        if (matcher.find()) {
            int optIndex = matcher.group(1).charAt(0) - 'A';
            String cbmNum = matcher.group(2);
            return new AbstractMap.SimpleEntry<>(optIndex, (cbmNum != null) ? "C" + cbmNum : "C1");
        }
        if (raw.matches("^[A-D]$")) return new AbstractMap.SimpleEntry<>(raw.charAt(0) - 'A', "C1");
        return new AbstractMap.SimpleEntry<>(-1, "C1");
    }

    public static String[] parseUserAnswerAndCbm(String input) {
        Map.Entry<Integer, String> entry = parseCbmResponse(input);
        String optLetter = entry.getKey() >= 0 ? String.valueOf((char) ('A' + entry.getKey())) : "";
        return new String[]{optLetter, entry.getValue()};
    }

    public static String formatOptionText(String rawOption) {
        return rawOption == null ? "" : rawOption.replaceAll("^[a-dA-D][\\)\\.\\s]+", "").trim();
    }

    public static void printFormattedOptions(List<String> options) {
        if (options == null) return;
        char label = 'A';
        for (String opt : options) {
            System.out.printf("   [ %c ] %s%n", label++, formatOptionText(opt));
        }
    }
}