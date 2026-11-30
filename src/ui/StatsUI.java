package ui;

import model.Manifest;
import model.ModuleInfo;
import model.Question;
import model.QuestionProgress;
import model.Quiz;
import model.Student;
import model.UnitInfo;
import service.AssetLoader;
import service.ProgressManager;

import java.util.*;

/**
 * Pantalla de Estadísticas Globales y Rendimiento Real (CLI).
 * Formateo estricto 100% ASCII sin caracteres especiales problemáticos.
 * Muestra el porcentaje de precisión en exámenes y el Dominio Real del Módulo.
 * Resalta de forma especial cuando un módulo alcanza la Maestría Absoluta (100% a 10 pts).
 * Ubicación: src/ui/StatsUI.java
 */
public class StatsUI {

    public static void renderRadarScreen(Scanner scanner, Manifest manifest, Student student, ProgressManager progressManager) {
        if (manifest == null || manifest.getModules() == null) {
            System.out.println("[!] No hay información de módulos para generar estadísticas.");
            return;
        }

        boolean inStats = true;

        while (inStats) {
            List<ModuleInfo> modules = manifest.getModules();

            int totalGlobalQuestions = 0;
            int totalGlobalEvaluated = 0;
            int totalGlobalDominated = 0;
            int totalGlobalPerfect = 0;

            // Datos por módulo
            Map<String, Integer> modTotalMap = new LinkedHashMap<>();
            Map<String, Integer> modEvalMap = new LinkedHashMap<>();
            Map<String, Integer> modDominatedMap = new LinkedHashMap<>();
            Map<String, Integer> modPerfectMap = new LinkedHashMap<>();

            for (ModuleInfo m : modules) {
                List<Question> modQuestions = loadAllQuestionsForModule(m);
                int totalQ = modQuestions.size();
                int evalQ = 0;
                int domQ = 0;
                int perfQ = 0;

                for (Question q : modQuestions) {
                    QuestionProgress qp = student.getProgressForQuestion(q.getId());
                    if (qp != null && qp.getTimesExposed() > 0) {
                        evalQ++;
                    }
                    int score = qp != null ? qp.getPuntuacionMadurez() : 0;
                    if (score >= 6) {
                        domQ++;
                    }
                    if (score == 10) {
                        perfQ++;
                    }
                }

                modTotalMap.put(m.getId(), totalQ);
                modEvalMap.put(m.getId(), evalQ);
                modDominatedMap.put(m.getId(), domQ);
                modPerfectMap.put(m.getId(), perfQ);

                totalGlobalQuestions += totalQ;
                totalGlobalEvaluated += evalQ;
                totalGlobalDominated += domQ;
                totalGlobalPerfect += perfQ;
            }

            double globalExploredPct = totalGlobalQuestions > 0 ? ((double) totalGlobalEvaluated / totalGlobalQuestions) * 100.0 : 0.0;
            double globalDominioPct = totalGlobalQuestions > 0 ? ((double) totalGlobalDominated / totalGlobalQuestions) * 100.0 : 0.0;

            System.out.println("\n======================================================================");
            System.out.println("             ESTADISTICAS GLOBALES Y RENDIMIENTO REAL DAM");
            System.out.println("======================================================================");
            System.out.printf(" Estudiante          : %s\n", student.getName());
            System.out.printf(" Preguntas Evaluadas : %d de %d (%.1f%% del temario explorado)\n", totalGlobalEvaluated, totalGlobalQuestions, globalExploredPct);
            System.out.printf(" Dominio Global Real : %.1f%% (%d de %d preguntas dominadas)\n", globalDominioPct, totalGlobalDominated, totalGlobalQuestions);
            System.out.println("======================================================================");
            System.out.println(" ID  MODULO | DOMINIO REAL DEL MODULO      | ESTADO DIAGNOSTICO");
            System.out.println("----------------------------------------------------------------------");

            for (int i = 0; i < modules.size(); i++) {
                ModuleInfo m = modules.get(i);
                int totalQ = modTotalMap.getOrDefault(m.getId(), 0);
                int evalQ = modEvalMap.getOrDefault(m.getId(), 0);
                int domQ = modDominatedMap.getOrDefault(m.getId(), 0);
                int perfQ = modPerfectMap.getOrDefault(m.getId(), 0);

                double domPct = totalQ > 0 ? ((double) domQ / totalQ) * 100.0 : 0.0;

                String bar = buildProgressBar(domPct);
                String estado = getStatusLabel(totalQ, evalQ, domQ, perfQ, domPct);

                System.out.printf(" %02d  %-6s | %s %5.1f%% | %s\n", (i + 1), m.getId(), bar, domPct, estado);
            }

            System.out.println("======================================================================");
            System.out.println(" [ 1-13 ] Seleccionar numero de modulo para ver desglose detallado");
            System.out.println(" [   R  ] Reiniciar todas las estadisticas a 0");
            System.out.println(" [   0  ] Volver al Menu Principal");
            System.out.println("======================================================================");
            System.out.print("> Elige una opcion: ");

            if (!scanner.hasNextLine()) break;
            String input = scanner.nextLine().trim();

            if ("0".equals(input) || "salir".equalsIgnoreCase(input) || "q".equalsIgnoreCase(input)) {
                inStats = false;
                break;
            } else if ("r".equalsIgnoreCase(input)) {
                System.out.print("\n[!] ¿Estás seguro de que deseas reiniciar TODAS tus estadísticas a 0? (S/N): ");
                if (scanner.hasNextLine()) {
                    String confirm = scanner.nextLine().trim();
                    if ("s".equalsIgnoreCase(confirm) || "si".equalsIgnoreCase(confirm)) {
                        progressManager.resetProgress(student);
                        System.out.println("\n[OK] ¡Estadísticas reiniciadas con éxito!");
                    } else {
                        System.out.println("\n[OK] Operación de reinicio cancelada.");
                    }
                }
            } else {
                try {
                    int modNum = Integer.parseInt(input);
                    if (modNum >= 1 && modNum <= modules.size()) {
                        ModuleInfo selMod = modules.get(modNum - 1);
                        renderModuleDetailScreen(scanner, selMod, student);
                    } else {
                        System.out.println("[!] Número de módulo fuera de rango (1-" + modules.size() + ").");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[!] Opción no válida. Introduce un número de módulo (1-" + modules.size() + "), 'R' o '0'.");
                }
            }
        }
    }

    private static String getStatusLabel(int totalQ, int evalQ, int domQ, int perfQ, double domPct) {
        if (totalQ == 0) return "[-] SIN PREGUNTAS";
        if (perfQ == totalQ && totalQ > 0) return "[***] MAESTRIA ABSOLUTA 10/10"; // Resaltado especial si las 210 preguntas tienen 10!
        if (domQ == totalQ && totalQ > 0) return "[===] DOMINADO TOTAL (100%)";
        if (domPct >= 75.0) return "[###] DOMINIO AVANZADO";
        if (domPct >= 50.0) return "[##-] EN PROCESO";
        if (domPct > 0.0) return "[#--] EN INICIO";
        if (evalQ > 0) return "[!] REPASO URGENTE";
        return "[-] PENDIENTE";
    }

    private static String buildProgressBar(double percentage) {
        int totalBlocks = 20;
        int filled = (int) Math.round((percentage / 100.0) * totalBlocks);
        filled = Math.max(0, Math.min(totalBlocks, filled));

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < totalBlocks; i++) {
            if (i < filled) {
                sb.append("#");
            } else {
                sb.append("-");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static void renderModuleDetailScreen(Scanner scanner, ModuleInfo module, Student student) {
        List<Question> questions = loadAllQuestionsForModule(module);
        int total = questions.size();
        int eval = 0;
        int score10 = 0;
        int score6to9 = 0;
        int score1to5 = 0;
        int score0 = 0;

        for (Question q : questions) {
            QuestionProgress qp = student.getProgressForQuestion(q.getId());
            int score = qp != null ? qp.getPuntuacionMadurez() : 0;
            int exp = qp != null ? qp.getTimesExposed() : 0;

            if (exp > 0) eval++;

            if (score == 10) score10++;
            else if (score >= 6) score6to9++;
            else if (score >= 1) score1to5++;
            else score0++;
        }

        int domTotal = score10 + score6to9;
        double domPct = total > 0 ? ((double) domTotal / total) * 100.0 : 0.0;

        System.out.println("\n======================================================================");
        System.out.println(" DESGLOSE DE DOMINIO Y MADUREZ: " + module.getId() + " - " + module.getName());
        System.out.println("======================================================================");
        System.out.printf(" Total Preguntas en Banco : %d preguntas\n", total);
        System.out.printf(" Preguntas Evaluadas     : %d (%.1f%% exploradas)\n", eval, total > 0 ? (eval * 100.0 / total) : 0.0);
        System.out.printf(" Dominio Real del Módulo : %.1f%% (%d / %d preguntas dominadas)\n", domPct, domTotal, total);
        System.out.println("----------------------------------------------------------------------");
        System.out.println(" CLASIFICACION POR NIVELES DE MADUREZ (0 a 10 pts):");
        System.out.printf("  [***] Maestría Absoluta (10 pts)     : %d preguntas\n", score10);
        System.out.printf("  [###] Dominadas (6 a 9 pts)          : %d preguntas\n", score6to9);
        System.out.printf("  [##-] En Aprendizaje / Duda (1 a 5)  : %d preguntas\n", score1to5);
        System.out.printf("  [!]   Sin Evaluar / Alerta (0 pts)   : %d preguntas\n", score0);

        if (score10 == total && total > 0) {
            System.out.println("----------------------------------------------------------------------");
            System.out.println(" [***] ¡FELICITACIONES! Has alcanzado la MAESTRÍA ABSOLUTA (10/10 en todas).");
        } else if (domTotal == total && total > 0) {
            System.out.println("----------------------------------------------------------------------");
            System.out.println(" [===] ¡EXCELENTE TRABAJO! Has DOMINADO el 100% de las preguntas del módulo.");
        }

        System.out.println("======================================================================");
        System.out.print("[ Pulsa ENTER para volver al panel de estadísticas... ]");
        if (scanner.hasNextLine()) scanner.nextLine();
    }

    private static List<Question> loadAllQuestionsForModule(ModuleInfo module) {
        List<Question> list = new ArrayList<>();
        if (module == null || module.getUnits() == null) return list;

        for (UnitInfo u : module.getUnits()) {
            String jsonFile = u.getJsonFile(module.getId());
            if (jsonFile != null && !jsonFile.endsWith(".enc")) {
                Quiz quiz = AssetLoader.loadQuizFromJson(jsonFile);
                if (quiz != null && quiz.getQuestions() != null) {
                    list.addAll(quiz.getQuestions());
                }
            }
        }
        return list;
    }
}
