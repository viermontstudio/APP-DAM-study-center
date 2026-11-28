package ui;

import model.ModuleInfo;
import model.Question;
import model.Student;
import service.UrlHelper;

import java.awt.Desktop;
import java.net.URI;
import java.util.*;

/**
 * Interfaz de consola (CLI) para DAM Study Center.
 * Formateo limpio 100% ASCII y navegación consistente (0 para salir/volver en cualquier pantalla).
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
     * Imprime la guía de respuesta y niveles de certeza antes de iniciar la partida.
     */
    public static void printCbmGuide() {
        System.out.println("\n======================================================================");
        System.out.println(" GUÍA DE RESPUESTA Y NIVELES DE CERTEZA");
        System.out.println(" --------------------------------------------------------------------");
        System.out.println(" Introduce la Letra (A, B, C, D) seguido del");
        System.out.println(" Nivel de Seguridad que tienes en dar la respuesta correcta (1, 2 o 3):");
        System.out.println();
        System.out.println("   * 1 = Alta Seguridad   (Ej: B1, A1) -> +3.0 pts acierto / -2.0 fallo");
        System.out.println("   * 2 = Seguridad Media  (Ej: B2, A2) -> +2.0 pts acierto / -1.0 fallo");
        System.out.println("   * 3 = Duda / Intuición (Ej: C3, A3) -> +1.0 pt acierto  /  0.0 fallo");
        System.out.println();
        System.out.println(" * Si solo pones la letra (ej: 'B'), se asigna Seguridad Alta (1) por defecto.");
        System.out.println(" * Escribe '0', 'Q' o 'salir' en cualquier momento para cancelar y salir.");
        System.out.println("======================================================================\n");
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
        System.out.print("> Número de preguntas para el Simulacro [Por defecto: 40, '0' para cancelar]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return 40;
        try {
            int q = Integer.parseInt(input);
            return q;
        } catch (NumberFormatException e) {
            return 40;
        }
    }

    public static int promptForSimulacroQuestions() {
        return promptForSimulacroQuestions(new Scanner(System.in));
    }

    public static int promptForSimulacroTime(Scanner scanner) {
        System.out.print("> Tiempo límite en minutos [Por defecto: 60 min]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return 60;
        try {
            int t = Integer.parseInt(input);
            return Math.max(1, t);
        } catch (NumberFormatException e) {
            return 60;
        }
    }

    public static int promptForSimulacroTime() {
        return promptForSimulacroTime(new Scanner(System.in));
    }

    public static Map.Entry<Integer, String> parseCbmResponse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new AbstractMap.SimpleEntry<>(0, "C1");
        }

        String clean = input.toUpperCase().replaceAll("[^A-D1-3]", "");
        if (clean.isEmpty()) {
            return new AbstractMap.SimpleEntry<>(0, "C1");
        }

        char optionChar = clean.charAt(0);
        int optionIndex = optionChar - 'A';
        if (optionIndex < 0 || optionIndex > 3) optionIndex = 0;

        String cbmLevel = "C1";
        if (clean.length() > 1) {
            char cbmChar = clean.charAt(1);
            if (cbmChar == '2') cbmLevel = "C2";
            else if (cbmChar == '3') cbmLevel = "C3";
        }

        return new AbstractMap.SimpleEntry<>(optionIndex, cbmLevel);
    }

    /**
     * Menú Final de Resultados y Repaso Teórico de la Partida.
     */
    public static void renderPostTestMenu(Scanner scanner, Student student, ModuleInfo module, 
                                         List<Question> questions, Map<String, Boolean> userResults, 
                                         Map<String, String> userCbmLevels) {
        
        boolean inPostMenu = true;

        while (inPostMenu) {
            System.out.println("\n======================================================================");
            System.out.println("            MENÚ DE FINALIZACIÓN Y REPASO DE PARTIDA");
            System.out.println("======================================================================");
            System.out.println(" [ 1 ] Ver resúmenes teóricos en GitHub de tus puntos de duda/fallo");
            System.out.println(" [ 0 ] Volver al Menú Principal");
            System.out.println("======================================================================");
            System.out.print("> Selecciona una opción (0-1): ");

            String option = scanner.nextLine().trim();

            switch (option) {
                case "1" -> showGitHubReviewSubmenu(scanner, module, questions, userResults, userCbmLevels);
                case "0", "" -> {
                    System.out.println("\n[OK] Volviendo al Menú Principal...");
                    inPostMenu = false;
                }
                default -> System.out.println("[!] Opción no válida. Por favor, introduce 1 o 0.");
            }
        }
    }

    private static void showGitHubReviewSubmenu(Scanner scanner, ModuleInfo module, List<Question> questions,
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
            System.out.println("¡EXCELENTE TRABAJO! No tienes dudas ni fallos que repasar en este test.");
            System.out.println("======================================================================");
            System.out.println("Pulsa Enter para volver...");
            scanner.nextLine();
            return;
        }

        boolean inReviewList = true;
        while (inReviewList) {
            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("       PUNTOS DE REPASO TEÓRICO EN GITHUB (" + reviewQuestions.size() + " temas)");
            System.out.println("----------------------------------------------------------------------");

            for (int i = 0; i < reviewQuestions.size(); i++) {
                Question q = reviewQuestions.get(i);
                Boolean correct = userResults.get(q.getId());
                String cbm = userCbmLevels != null ? userCbmLevels.get(q.getId()) : "C1";
                String status = (correct != null && correct) ? ("[" + cbm + "]") : "[Fallada]";
                
                String anchorStr = (q.getSectionAnchor() != null) ? " (Ancla: #" + q.getSectionAnchor() + ")" : "";
                System.out.println(" [" + (i + 1) + "] " + status + " " + q.getStatement() + anchorStr);
            }

            System.out.println("\n [ 0 ] Volver al menú anterior");
            System.out.println("----------------------------------------------------------------------");
            System.out.print("> Elige el número de pregunta para abrir su resumen en GitHub (1-" + reviewQuestions.size() + " o 0): ");

            String input = scanner.nextLine().trim();
            if ("0".equals(input)) {
                inReviewList = false;
                break;
            }

            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= reviewQuestions.size()) {
                    Question selectedQ = reviewQuestions.get(choice - 1);
                    
                    String moduleFolder = getModuleFolder(module.getId());
                    String unitFolder = getUnitFolder(selectedQ.getId());
                    String summaryFile = getSummaryFileName(module.getId(), selectedQ.getId());

                    String url = UrlHelper.buildSummaryUrl(moduleFolder, unitFolder, summaryFile, selectedQ);

                    System.out.println("\n[*] Generando enlace directo:");
                    System.out.println("    " + url);

                    openWebBrowser(url);

                    System.out.println("\n[OK] El enlace ha sido generado. Puedes volver a la consola cuando desees.");
                } else {
                    System.out.println("[!] Número fuera de rango.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, introduce un número válido.");
            }
        }
    }

    public static void openWebBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("[->] Abriendo la sección del resumen en tu navegador predeterminado...");
            } else {
                System.out.println("[i] Copia y pega el enlace anterior en tu navegador para ver la teoría.");
            }
        } catch (Exception e) {
            System.out.println("[i] Copia y pega el enlace anterior en tu navegador para ver la teoría.");
        }
    }

    private static String getModuleFolder(String moduleId) {
        if (moduleId == null) return "01-sistemas-informaticos";
        return switch (moduleId.toUpperCase()) {
            case "SI" -> "01-sistemas-informaticos";
            case "ED" -> "02-entornos-de-desarrollo";
            case "BD" -> "03-bases-de-datos";
            case "PR" -> "04-programacion";
            default -> moduleId.toLowerCase();
        };
    }

    private static String getUnitFolder(String questionId) {
        if (questionId == null) return "UT01";
        if (questionId.contains("UT01")) return "UT01-explotacion-de-sistemas-microinformaticos";
        if (questionId.contains("UT02")) return "UT02-instalacion-de-sistemas-operativos-y-maquinas-virtuales";
        return "UT01";
    }

    private static String getSummaryFileName(String moduleId, String questionId) {
        String mod = (moduleId != null) ? moduleId.toUpperCase() : "SI";
        if (questionId != null && questionId.contains("UT01")) return mod + "-UT01-RESUMEN-explotacion-sistemas.md";
        return mod + "-UT01-RESUMEN.md";
    }
}
