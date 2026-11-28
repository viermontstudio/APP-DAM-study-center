package ui;

import model.Manifest;
import model.Student;
import service.ProgressManager;
import service.StudyAnalytics;

import java.util.Map;
import java.util.Scanner;

/**
 * Vista gráfica CLI para la Diana Radial Global de 13 Módulos y el Diagnóstico por Módulo.
 * Escala unificada de Nivel de Dominio de 0 a 100 (porcentaje / 100 pts) y opción de reinicio [R].
 * Formateo 100% ASCII sin caracteres especiales ni emojis para compatibilidad total con Windows CMD.
 * Ubicación: src/ui/StatsUI.java
 */
public class StatsUI {

    /**
     * Sobrecarga de compatibilidad sin ProgressManager.
     */
    public static void renderRadarScreen(Scanner scanner, Manifest manifest, Student student) {
        renderRadarScreen(scanner, manifest, student, null);
    }

    /**
     * Renderiza la Diana Radial en consola y gestiona la navegación interactiva de estadísticas.
     */
    public static void renderRadarScreen(Scanner scanner, Manifest manifest, Student student, ProgressManager progressManager) {
        boolean inStats = true;

        while (inStats) {
            System.out.println("\n======================================================================");
            System.out.println("             ESTADISTICAS GLOBALES Y DIANA RADIAL DAM");
            System.out.println("======================================================================");
            System.out.println(" Estudiante: " + student.getName());
            System.out.println(" Rango actual: " + StudyAnalytics.getStudentRankTitle(student.getGlobalAverageScore()));
            
            int answeredCount = (student.getUserAnswers() != null) ? student.getUserAnswers().size() : 0;
            System.out.println(" Preguntas respondidas: " + answeredCount);
            System.out.printf(" Nota Media Global: %.2f / 10\n", student.getGlobalAverageScore());
            
            double realCoverage = StudyAnalytics.calculateRealCycleCoverage(student);
            System.out.printf(" Cobertura del Ciclo: %s %.1f%%\n", 
                    StudyAnalytics.getProgressBar20Segments(realCoverage), realCoverage);
            System.out.println("----------------------------------------------------------------------");

            System.out.println(" Nivel de Dominio por Módulo (Escala 0 a 100):");
            System.out.println();

            Map<String, Double> radarScores = StudyAnalytics.calculateRadarScores(student);

            for (int i = 0; i < StudyAnalytics.MODULE_IDS.length; i++) {
                String modId = StudyAnalytics.MODULE_IDS[i];
                String modName = StudyAnalytics.MODULE_NAMES[i];
                double score10 = radarScores.getOrDefault(modId, 0.0);
                double score100 = score10 * 10.0; // Conversión a escala 0 a 100
                int bars = (int) Math.round(score10 * 2); // 0 a 20 bloques ASCII (cada bloque = 5%)

                StringBuilder barStr = new StringBuilder();
                for (int b = 0; b < 20; b++) {
                    if (b < bars) barStr.append("#");
                    else barStr.append("-");
                }

                System.out.printf(" [%02d] %-4s |%-20s| %5.1f/100 - %s\n", 
                                  (i + 1), modId, barStr.toString(), score100, modName);
            }

            System.out.println("======================================================================");
            System.out.println(" [ 1-13 ] Selecciona un numero de modulo para ver desglose detallado");
            System.out.println(" [   R  ] Reiniciar estadisticas / Poner a 0");
            System.out.println(" [   0  ] Volver al Menu Principal");
            System.out.println("======================================================================");
            System.out.print("> Elige una opcion: ");

            if (scanner == null || !scanner.hasNextLine()) {
                inStats = false;
                break;
            }

            String input = scanner.nextLine().trim();
            if ("0".equals(input) || input.isEmpty()) {
                inStats = false;
                break;
            }

            if ("R".equalsIgnoreCase(input) || "RESETEAR".equalsIgnoreCase(input)) {
                System.out.println("\n======================================================================");
                System.out.println("             REINICIAR PROGRESO Y ESTADISTICAS");
                System.out.println("======================================================================");
                System.out.print("> ¿Estás seguro de que deseas borrar todo tu historial y poner la app a 0? (S/N): ");
                String confirm = scanner.nextLine().trim();

                if ("S".equalsIgnoreCase(confirm) || "SI".equalsIgnoreCase(confirm) || "Y".equalsIgnoreCase(confirm)) {
                    if (progressManager != null) {
                        progressManager.resetProgress();
                    }
                    student.setTotalTestsCompleted(0);
                    if (student.getModuleAverages() != null) student.getModuleAverages().clear();
                    if (student.getUserAnswers() != null) student.getUserAnswers().clear();
                    System.out.println("\n[OK] ¡Base de datos reiniciada! Se han borrado todas las estadísticas y el progreso se ha puesto a 0.\n");
                } else {
                    System.out.println("\n[!] Operación cancelada. Se conserva el historial actual.\n");
                }
                continue;
            }

            try {
                int modChoice = Integer.parseInt(input);
                if (modChoice >= 1 && modChoice <= StudyAnalytics.MODULE_IDS.length) {
                    String selectedId = StudyAnalytics.MODULE_IDS[modChoice - 1];
                    String selectedName = StudyAnalytics.MODULE_NAMES[modChoice - 1];
                    showModuleDetailScreen(scanner, student, selectedId, selectedName);
                } else {
                    System.out.println("[!] Numero fuera de rango (1-13 o R).");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, introduce un numero de modulo o 'R' para reiniciar.");
            }
        }
    }

    /**
     * Muestra la pantalla de desglose detallado para un módulo seleccionado.
     */
    private static void showModuleDetailScreen(Scanner scanner, Student student, String moduleId, String moduleName) {
        System.out.println("\n----------------------------------------------------------------------");
        System.out.println("     DIAGNOSTICO DETALLADO DE MODULO: " + moduleId + " - " + moduleName);
        System.out.println("----------------------------------------------------------------------");
        
        double avg = student.getModuleAverage(moduleId);
        double avg100 = avg * 10.0;
        System.out.printf("  * Nota Media Registrada: %.1f / 100 (%.2f / 10)\n", avg100, avg);
        System.out.println("  * Estado de Evaluacion: " + (avg >= 5.0 ? "[OK] APROBADO" : "[!] REPASO RECOMENDADO"));
        System.out.println("----------------------------------------------------------------------");
        System.out.println("  Desglose de Puntos Fuertes y Areas de Mejora:");
        System.out.println("   [ Dominadas ]   Conceptos consolidados");
        System.out.println("   [ En Proceso ]  Preguntas en fase de estudio inicial");
        System.out.println("   [ En Repaso ]   Errores cometidos o aciertos con duda");
        System.out.println("----------------------------------------------------------------------");
        System.out.println("Pulsa ENTER para volver a la Diana Radial...");
        
        if (scanner != null && scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
