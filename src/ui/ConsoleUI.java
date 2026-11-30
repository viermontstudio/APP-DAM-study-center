package ui;

import model.ModuleInfo;
import model.Question;
import model.Student;

import java.util.*;

/**
 * Interfaz de consola (CLI) para DAM Study Center.
 * Formateo limpio 100% ASCII en español natural (Nivel de Seguridad y Conocimiento Real).
 * Retroalimentación 100% autónoma en consola sin dependencias de enlaces web externos.
 * Validación estricta de entradas de usuario.
 * Ubicación: src/ui/ConsoleUI.java
 */
public class ConsoleUI {

    /**
     * Imprime el logotipo y la cabecera oficial de la aplicación.
     */
    public static void printHeader() {
        System.out.println("======================================================================");
        System.out.println("   DAM STUDY CENTER -- CENTRO DE AUTOEVALUACIÓN Y DIAGNÓSTICO");
        System.out.println("   Desarrollo de Aplicaciones Multiplataforma | Viermont Studio");
        System.out.println("======================================================================");
    }

    /**
     * Imprime la guía de respuesta y niveles de seguridad antes de iniciar la partida.
     */
    public static void printSecurityGuide() {
        System.out.println("\n======================================================================");
        System.out.println(" GUÍA DE RESPUESTA Y NIVELES DE SEGURIDAD");
        System.out.println(" --------------------------------------------------------------------");
        System.out.println(" Introduce la Letra (A, B, C, D) seguida del");
        System.out.println(" Nivel de Seguridad que tienes al dar la respuesta (1, 2 o 3):");
        System.out.println();
        System.out.println("   * 1 = Alta Seguridad   (Ej: B1, A1) -> +3.0 pts acierto / -2.0 fallo");
        System.out.println("   * 2 = Seguridad Media  (Ej: B2, A2) -> +2.0 pts acierto / -1.0 fallo");
        System.out.println("   * 3 = Duda / Intuición (Ej: C3, A3) -> +1.0 pt acierto  /  0.0 fallo");
        System.out.println();
        System.out.println(" * Si solo pones la letra (ej: 'B'), se asigna Seguridad Media (2) por defecto.");
        System.out.println(" * Escribe '0', 'Q' o 'salir' en cualquier momento para cancelar y salir.");
        System.out.println("======================================================================\n");
    }

    public static void printCbmGuide() {
        printSecurityGuide();
    }

    /**
     * Devuelve la etiqueta de texto para el nivel de seguridad.
     */
    public static String getSecurityLevelLabel(String cbm) {
        if (cbm == null) return "Seguridad Media";
        return switch (cbm.toUpperCase()) {
            case "C1" -> "Seguridad Alta";
            case "C2" -> "Seguridad Media";
            case "C3" -> "Duda/Intuición";
            default -> "Seguridad Media";
        };
    }

    /**
     * Parsea la entrada flexible del usuario para seleccionar unidades (ej: "1", "1-3", "1, 3, 5").
     */
    public static List<Integer> parseUnitSelection(String input, int maxUnits) {
        List<Integer> result = new ArrayList<>();
        if (input == null || input.trim().isEmpty() || "0".equals(input.trim())) {
            return result;
        }

        String clean = input.replaceAll("(?i)UT", "").trim();
        String[] parts = clean.split("[,\\s]+");

        for (String part : parts) {
            if (part.contains("-")) {
                String[] range = part.split("-");
                try {
                    int start = Integer.parseInt(range[0].trim());
                    int end = Integer.parseInt(range[1].trim());
                    for (int i = Math.min(start, end); i <= Math.max(start, end); i++) {
                        if (i >= 1 && i <= maxUnits && !result.contains(i)) {
                            result.add(i);
                        }
                    }
                } catch (NumberFormatException ignored) {}
            } else {
                try {
                    int val = Integer.parseInt(part.trim());
                    if (val >= 1 && val <= maxUnits && !result.contains(val)) {
                        result.add(val);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        Collections.sort(result);
        return result;
    }

    public static int promptForSimulacroQuestions(Scanner scanner) {
        while (true) {
            System.out.print("> Número de preguntas para el Simulacro [Por defecto: 40, '0' para cancelar]: ");
            if (!scanner.hasNextLine()) return 40;
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return 40;
            try {
                int q = Integer.parseInt(input);
                if (q >= 0) return q;
                System.out.println("[!] El número de preguntas debe ser mayor o igual a 0.");
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, introduce un número entero válido.");
            }
        }
    }

    public static int promptForSimulacroQuestions() {
        return promptForSimulacroQuestions(new Scanner(System.in));
    }

    public static int promptForSimulacroTime(Scanner scanner) {
        while (true) {
            System.out.print("> Tiempo límite en minutos [Por defecto: 60 min]: ");
            if (!scanner.hasNextLine()) return 60;
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return 60;
            try {
                int t = Integer.parseInt(input);
                if (t > 0) return t;
                System.out.println("[!] El tiempo debe ser al menos 1 minuto.");
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, introduce un número entero válido.");
            }
        }
    }

    public static int promptForSimulacroTime() {
        return promptForSimulacroTime(new Scanner(System.in));
    }

    /**
     * Comprueba si la respuesta introducida contiene una letra de opción válida (A, B, C o D).
     */
    public static boolean isValidQuestionResponse(String input) {
        if (input == null || input.trim().isEmpty()) return false;
        String clean = input.trim().toUpperCase();

        for (int i = 0; i < clean.length(); i++) {
            char ch = clean.charAt(i);
            if (Character.isLetter(ch)) {
                return ch >= 'A' && ch <= 'D';
            }
        }
        return false;
    }

    /**
     * Parsea la respuesta del usuario extrayendo la opción (A-D) y el nivel de seguridad (1-3).
     */
    public static Map.Entry<Integer, String> parseCbmResponse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new AbstractMap.SimpleEntry<>(0, "C2");
        }

        String clean = input.trim().toUpperCase();

        char optionChar = 'A';
        for (int i = 0; i < clean.length(); i++) {
            char ch = clean.charAt(i);
            if (ch >= 'A' && ch <= 'D') {
                optionChar = ch;
                break;
            }
        }
        int optionIndex = optionChar - 'A';

        String cbmLevel = "C2"; // Por defecto Nivel 2 (Seguridad Media)
        for (int i = 0; i < clean.length(); i++) {
            char ch = clean.charAt(i);
            if (ch == '1') { cbmLevel = "C1"; break; }
            else if (ch == '2') { cbmLevel = "C2"; break; }
            else if (ch == '3') { cbmLevel = "C3"; break; }
        }

        return new AbstractMap.SimpleEntry<>(optionIndex, cbmLevel);
    }

    /**
     * Menú Final de Resultados y Repaso Autónomo en Consola.
     */
    public static void renderPostTestMenu(Scanner scanner, Student student, ModuleInfo module, 
                                         List<Question> questions, Map<String, Boolean> userResults, 
                                         Map<String, String> userCbmLevels) {
        
        boolean inPostMenu = true;

        while (inPostMenu) {
            System.out.println("\n======================================================================");
            System.out.println("            MENÚ DE FINALIZACIÓN Y REPASO DE PARTIDA");
            System.out.println("======================================================================");
            System.out.println(" [ 1 ] Repasar solución y explicaciones teóricas de tus dudas y fallos");
            System.out.println(" [ 0 ] Volver al Menú Principal");
            System.out.println("======================================================================");
            System.out.print("> Selecciona una opción (0-1): ");

            if (!scanner.hasNextLine()) break;
            String option = scanner.nextLine().trim();

            switch (option) {
                case "1" -> showReviewSubmenu(scanner, questions, userResults, userCbmLevels);
                case "0", "" -> {
                    System.out.println("\n[OK] Volviendo al Menú Principal...");
                    inPostMenu = false;
                }
                default -> System.out.println("[!] Opción no válida. Por favor, introduce 1 o 0.");
            }
        }
    }

    /**
     * Muestra la lista de preguntas dudosas o falladas para su análisis teórico detallado dentro de la consola.
     */
    private static void showReviewSubmenu(Scanner scanner, List<Question> questions,
                                          Map<String, Boolean> userResults, Map<String, String> userCbmLevels) {
        
        List<Question> reviewQuestions = new ArrayList<>();
        for (Question q : questions) {
            Boolean correct = userResults.get(q.getId());
            String cbm = userCbmLevels != null ? userCbmLevels.get(q.getId()) : "C1";

            if (correct != null && (!correct || "C3".equalsIgnoreCase(cbm))) {
                reviewQuestions.add(q);
            }
        }

        if (reviewQuestions.isEmpty()) {
            System.out.println("\n======================================================================");
            System.out.println(" ¡EXCELENTE TRABAJO! No tienes dudas ni fallos que repasar en esta prueba.");
            System.out.println("======================================================================");
            System.out.println("Pulsa ENTER para volver...");
            if (scanner.hasNextLine()) scanner.nextLine();
            return;
        }

        boolean inReviewList = true;
        while (inReviewList) {
            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("       ANÁLISIS DE DUDAS Y FALLOS REGISTRADOS (" + reviewQuestions.size() + " preguntas)");
            System.out.println("----------------------------------------------------------------------");

            for (int i = 0; i < reviewQuestions.size(); i++) {
                Question q = reviewQuestions.get(i);
                Boolean correct = userResults.get(q.getId());
                String cbm = userCbmLevels != null ? userCbmLevels.get(q.getId()) : "C1";
                String secLabel = getSecurityLevelLabel(cbm);
                String status = (correct != null && correct) ? ("[" + secLabel + "]") : "[Incorrecta]";
                System.out.println(" [" + (i + 1) + "] " + status + " " + q.getStatement());
            }

            System.out.println("\n [ 0 ] Volver al menú de finalización");
            System.out.println("----------------------------------------------------------------------");
            System.out.print("> Selecciona el número de pregunta para ver la explicación (1-" + reviewQuestions.size() + " o 0): ");

            if (!scanner.hasNextLine()) break;
            String input = scanner.nextLine().trim();
            if ("0".equals(input)) {
                inReviewList = false;
                break;
            }

            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= reviewQuestions.size()) {
                    Question selectedQ = reviewQuestions.get(choice - 1);
                    renderQuestionDetailReview(scanner, selectedQ, userResults.get(selectedQ.getId()));
                } else {
                    System.out.println("[!] Número fuera de rango.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, introduce un número válido.");
            }
        }
    }

    /**
     * Muestra la retroalimentación teórica detallada para una pregunta en la consola.
     */
    private static void renderQuestionDetailReview(Scanner scanner, Question q, Boolean isCorrect) {
        System.out.println("\n======================================================================");
        System.out.println(" ENUNCIADO: " + q.getStatement());
        System.out.println("======================================================================");
        
        List<String> opts = q.getOptions();
        for (int j = 0; j < opts.size(); j++) {
            char label = (char) ('A' + j);
            String optText = opts.get(j).replaceAll("(?i)^[a-d][)\\.]\\s*", "");
            String mark = (j == q.getAnswerIndex()) ? " [CORRECTA]" : "";
            System.out.printf("  [ %c ] %s%s\n", label, optText, mark);
        }

        char correctLabel = (char) ('A' + q.getAnswerIndex());
        String correctOptText = (opts != null && q.getAnswerIndex() >= 0 && q.getAnswerIndex() < opts.size())
                ? opts.get(q.getAnswerIndex()).replaceAll("(?i)^[a-d][)\\.]\\s*", "") : "";

        System.out.println("----------------------------------------------------------------------");
        System.out.printf("[✓] Respuesta Correcta: [ %c ] %s\n\n", correctLabel, correctOptText);

        String theoryExp = q.getEffectiveExplanation();
        if (theoryExp != null && !theoryExp.isEmpty()) {
            System.out.println("💡 Explicación Teórica:");
            System.out.println("   " + theoryExp);
        }

        if (q.getOptionExplanations() != null && !q.getOptionExplanations().isEmpty()) {
            System.out.println("\n Desglose Opción por Opción (¿Por qué falla cada respuesta?):");
            for (Map.Entry<String, String> entry : q.getOptionExplanations().entrySet()) {
                System.out.printf("   - Opción %s: %s\n", entry.getKey().toUpperCase(), entry.getValue());
            }
        }
        System.out.println("======================================================================");
        System.out.print("[ Pulsa ENTER para volver a la lista... ]");
        if (scanner.hasNextLine()) scanner.nextLine();
    }
}
