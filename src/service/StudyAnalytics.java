package service;

import model.Manifest;
import model.ModuleInfo;
import model.Student;
import model.UserAnswer;
import ui.StatsUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudyAnalytics {

    public static double calculateCbmScore(boolean isCorrect, String cbmLevel) {
        String level = cbmLevel != null ? cbmLevel.toUpperCase() : "C1";
        if (isCorrect) {
            return switch (level) {
                case "C1" -> 3.0;
                case "C2" -> 2.0;
                case "C3" -> 1.0;
                default   -> 1.0;
            };
        } else {
            return switch (level) {
                case "C1" -> -2.0;
                case "C2" -> -1.0;
                case "C3" -> 0.0;
                default   -> 0.0;
            };
        }
    }

    public static String getCbmDiagnosis(boolean isCorrect, String cbmLevel) {
        String level = cbmLevel != null ? cbmLevel.toUpperCase() : "C1";
        if (isCorrect) {
            return switch (level) {
                case "C1" -> "Acierto con alta seguridad (+3.0 pts) - Concepto consolidado";
                case "C2" -> "Acierto con seguridad media (+2.0 pts)";
                case "C3" -> "Acierto por intuición / duda (+1.0 pt) - Conviene afianzar teoría";
                default   -> "Acierto registrado";
            };
        } else {
            return switch (level) {
                case "C1" -> "FALSA CONFIANZA (-2.0 pts) - Error en concepto asumido como seguro";
                case "C2" -> "Error en certeza media (-1.0 pt)";
                case "C3" -> "Duda asumida (0.0 pts) - Sin penalización extrema";
                default   -> "Error registrado";
            };
        }
    }

    public static List<StatsUI.ModuleStats> calculateAllModuleStats(Student student) {
        List<ModuleInfo> catalog = Manifest.getOfficialCatalog();
        List<StatsUI.ModuleStats> result = new ArrayList<>();
        Map<String, UserAnswer> progress = student != null ? student.getProgressMap() : null;

        int[] defaultTotals = {210, 150, 200, 250, 120, 100, 100, 180, 160, 140, 150, 100, 100};
        int idxMod = 0;

        for (ModuleInfo mod : catalog) {
            int totalQ = defaultTotals[idxMod % defaultTotals.length];
            int course = (idxMod < 7) ? 1 : 2;
            idxMod++;

            int answered = 0, correct = 0, mastered = 0, inProgress = 0, inReview = 0;

            if (progress != null) {
                for (Map.Entry<String, UserAnswer> entry : progress.entrySet()) {
                    String qId = entry.getKey().toUpperCase();
                    String mId = mod.getId().toUpperCase();

                    if (qId.contains("_" + mId + "_") || qId.startsWith(mId + "_") || qId.contains(mId)) {
                        UserAnswer ans = entry.getValue();
                        if (ans.getTimesExposed() > 0) answered++;
                        if (ans.getTimesCorrect() > 0) correct++;

                        if (ans.isMastered()) {
                            mastered++;
                        } else if (ans.getTimesCorrect() > 0 && ans.getStreak() < 6) {
                            inProgress++;
                        } else if (ans.getTimesIncorrect() > 0 || "C3".equalsIgnoreCase(ans.getLastCbmLevel())) {
                            inReview++;
                        }
                    }
                }
            }

            result.add(new StatsUI.ModuleStats(
                    mod.getId(), mod.getName(), course, totalQ,
                    answered, correct, mastered, inProgress, inReview
            ));
        }
        return result;
    }
}