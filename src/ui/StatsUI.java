package ui;

import java.util.ArrayList;
import java.util.List;

public class StatsUI {

    public static class ModuleStats {
        private final String id, name;
        private final int course, totalQuestions, answeredQuestions, correctQuestions, masteredQuestions, inProgressQuestions, inReviewQuestions;

        public ModuleStats(String id, String name, int course, int totalQuestions,
                           int answeredQuestions, int correctQuestions, int masteredQuestions,
                           int inProgressQuestions, int inReviewQuestions) {
            this.id = id; this.name = name; this.course = course;
            this.totalQuestions = totalQuestions; this.answeredQuestions = answeredQuestions;
            this.correctQuestions = correctQuestions; this.masteredQuestions = masteredQuestions;
            this.inProgressQuestions = inProgressQuestions; this.inReviewQuestions = inReviewQuestions;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public int getCourse() { return course; }
        public int getTotalQuestions() { return totalQuestions; }
        public int getAnsweredQuestions() { return answeredQuestions; }
        public int getCorrectQuestions() { return correctQuestions; }
        public int getMasteredQuestions() { return masteredQuestions; }
        public int getInProgressQuestions() { return inProgressQuestions; }
        public int getInReviewQuestions() { return inReviewQuestions; }
        public int getPendingQuestions() { return Math.max(0, totalQuestions - answeredQuestions); }

        public double getCobertura() { return totalQuestions == 0 ? 0.0 : (answeredQuestions * 100.0) / totalQuestions; }
        public double getEfectividad() { return answeredQuestions == 0 ? 0.0 : (correctQuestions * 100.0) / answeredQuestions; }
        public double getDominio() { return totalQuestions == 0 ? 0.0 : (masteredQuestions * 100.0) / totalQuestions; }
    }

    public static String buildDotBar(double percentage, int totalDots) {
        int filled = Math.max(0, Math.min(totalDots, (int) Math.round((percentage / 100.0) * totalDots)));
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < totalDots; i++) sb.append(i < filled ? "● " : "○ ");
        if (sb.length() > 1 && sb.charAt(sb.length() - 1) == ' ') sb.setLength(sb.length() - 1);
        return sb.append("]").toString();
    }

    public static String getPerfilAlumno(double porcentajeDominioGlobal) {
        if (porcentajeDominioGlobal >= 100.0) return "TÉCNICO SUPERIOR DAM";
        if (porcentajeDominioGlobal >= 86.0)  return "CANDIDATO A EXCELENCIA";
        if (porcentajeDominioGlobal >= 61.0)  return "TÉCNICO AVANZADO";
        if (porcentajeDominioGlobal >= 36.0)  return "TÉCNICO EN PROGRESO";
        if (porcentajeDominioGlobal >= 16.0)  return "ESTUDIANTE INICIADO";
        return "ASPIRANTE A TÉCNICO";
    }

    public static void renderGlobalStats(List<ModuleStats> modules) {
        List<ModuleStats> c1 = new ArrayList<>(), c2 = new ArrayList<>();
        for (ModuleStats m : modules) (m.getCourse() == 1 ? c1 : c2).add(m);

        int sumAnswered = modules.stream().mapToInt(ModuleStats::getAnsweredQuestions).sum();
        int sumTotal = modules.stream().mapToInt(ModuleStats::getTotalQuestions).sum();
        double dominioMedio = modules.isEmpty() ? 0.0 : modules.stream().mapToDouble(ModuleStats::getDominio).average().orElse(0.0);
        double coberturaGlobal = sumTotal == 0 ? 0.0 : (sumAnswered * 100.0) / sumTotal;

        System.out.println("========================================================================================================");
        System.out.println("   DIANA RADIAL DE COMPETENCIAS GLOBAL -- CICLO COMPLETO (DAW / DAM)");
        System.out.println("========================================================================================================");
        System.out.println("\n        │ ─────────────── 1º CURSO ─────────────── │ ──────────────── 2º CURSO ──────────────── │");

        StringBuilder rowNames = new StringBuilder("        ");
        for (ModuleStats m : c1) rowNames.append(centerString("[" + m.getId() + "]", 6));
        rowNames.append("    ");
        for (ModuleStats m : c2) rowNames.append(centerString("[" + m.getId() + "]", 7));
        System.out.println(rowNames);

        for (int lvl : new int[]{100, 75, 50, 25}) {
            StringBuilder line = new StringBuilder(String.format(" %3d%% ───", lvl));
            for (int i = 0; i < c1.size(); i++) line.append(c1.get(i).getDominio() >= lvl ? '█' : '┼').append("─────");
            line.append("──");
            for (int i = 0; i < c2.size(); i++) line.append(i == 0 ? "─────" + (c2.get(i).getDominio() >= lvl ? '█' : '┼') : "───────" + (c2.get(i).getDominio() >= lvl ? '█' : '┼'));
            System.out.println(line.append("──────"));
        }

        StringBuilder line0 = new StringBuilder("   0% ───");
        for (int i = 0; i < c1.size(); i++) line0.append("┴─────");
        line0.append("──");
        for (int i = 0; i < c2.size(); i++) line0.append(i == 0 ? "─────┴" : "───────┴");
        System.out.println(line0.append("──────"));

        StringBuilder rowPct = new StringBuilder("        ");
        for (ModuleStats m : c1) rowPct.append(centerString((int) Math.round(m.getDominio()) + "%", 6));
        rowPct.append("    ");
        for (ModuleStats m : c2) rowPct.append(centerString((int) Math.round(m.getDominio()) + "%", 7));
        System.out.println(rowPct);

        System.out.println("\n--------------------------------------------------------------------------------------------------------");
        System.out.printf(" COBERTURA GLOBAL DEL CICLO : %s %5.1f%%  |  %s%n", buildDotBar(coberturaGlobal, 20), coberturaGlobal, getPerfilAlumno(dominioMedio));
        System.out.println("--------------------------------------------------------------------------------------------------------");
        System.out.println(" LEYENDA Y SELECCIÓN DE MÓDULO PARA DETALLE:\n\n  1º CURSO:                                       2º CURSO:");

        int maxRows = Math.max(c1.size(), c2.size());
        for (int i = 0; i < maxRows; i++) {
            String col1 = i < c1.size() ? String.format("   [%2d] %-5s %-30s (%d%%)", i + 1, c1.get(i).getId(), truncate(c1.get(i).getName(), 30), (int) Math.round(c1.get(i).getDominio())) : "";
            String col2 = i < c2.size() ? String.format("   [%2d] %-5s %-32s (%d%%)", c1.size() + i + 1, c2.get(i).getId(), truncate(c2.get(i).getName(), 32), (int) Math.round(c2.get(i).getDominio())) : "";
            System.out.printf("%-49s %s%n", col1, col2);
        }
        System.out.println("--------------------------------------------------------------------------------------------------------");
        System.out.println(" [ 0 ] Volver al Menú Principal\n========================================================================================================");
    }

    public static void renderModuleDetail(ModuleStats mod) {
        System.out.println("======================================================================");
        System.out.printf("   ESTADÍSTICAS DETALLADAS -- [%s] %s%n", mod.getId(), mod.getName().toUpperCase());
        System.out.println("======================================================================");
        System.out.printf("\n  Muestras totales en temario: %d preguntas%n", mod.getTotalQuestions());
        System.out.println("----------------------------------------------------------------------");
        System.out.printf(" Cobertura   : %s %5.1f%% (%d/%d vistas)%n", buildDotBar(mod.getCobertura(), 20), mod.getCobertura(), mod.getAnsweredQuestions(), mod.getTotalQuestions());
        System.out.printf(" Efectividad : %s %5.1f%% (%d/%d aciertos)%n", buildDotBar(mod.getEfectividad(), 20), mod.getEfectividad(), mod.getCorrectQuestions(), mod.getAnsweredQuestions());
        System.out.printf(" Dominio     : %s %5.1f%% (%d/%d dominadas)%n", buildDotBar(mod.getDominio(), 20), mod.getDominio(), mod.getMasteredQuestions(), mod.getTotalQuestions());
        System.out.println();
        System.out.printf("   ● Dominadas  : %4d preguntas (Racha >= 6 pts)%n", mod.getMasteredQuestions());
        System.out.printf("   ◐ En Proceso : %4d preguntas (Acertadas, acumulando racha)%n", mod.getInProgressQuestions());
        System.out.printf("   ◓ En Repaso  : %4d preguntas (Dudas y fallos)%n", mod.getInReviewQuestions());
        System.out.printf("   ○ Pendientes : %4d preguntas (Sin responder aún)%n", mod.getPendingQuestions());
        System.out.println("----------------------------------------------------------------------");
        System.out.println(" [ 0 ] Volver a Estadísticas Globales  |  [ 1 ] Iniciar Test de este módulo");
        System.out.println("======================================================================");
    }

    private static String centerString(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        int left = (width - s.length()) / 2;
        return " ".repeat(left) + s + " ".repeat(width - s.length() - left);
    }

    private static String truncate(String s, int maxLen) {
        return (s != null && s.length() > maxLen) ? s.substring(0, maxLen - 1) + "…" : s;
    }
}