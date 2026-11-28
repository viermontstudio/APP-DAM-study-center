package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Perfil del estudiante y mapa de progreso acumulado (incluye mapa por ID de pregunta).
 * Ubicación: src/model/Student.java
 */
public class Student {
    private String name;
    private int totalTestsCompleted;
    private Map<String, Double> moduleAverages;
    private Map<String, Integer> moduleTestsCount;
    private Map<String, UserAnswer> userAnswers;

    public Student() {
        this("Estudiante DAM");
    }

    public Student(String name) {
        this.name = name;
        this.totalTestsCompleted = 0;
        this.moduleAverages = new HashMap<>();
        this.moduleTestsCount = new HashMap<>();
        this.userAnswers = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTotalTestsCompleted() {
        return totalTestsCompleted;
    }

    public void setTotalTestsCompleted(int totalTestsCompleted) {
        this.totalTestsCompleted = totalTestsCompleted;
    }

    public double getGlobalAverageScore() {
        if (moduleAverages == null || moduleAverages.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double avg : moduleAverages.values()) {
            sum += avg;
        }
        return sum / moduleAverages.size();
    }

    public double getModuleAverage(String moduleId) {
        if (moduleAverages == null || !moduleAverages.containsKey(moduleId)) return 0.0;
        return moduleAverages.get(moduleId);
    }

    public void addTestScore(String moduleId, double score) {
        this.totalTestsCompleted++;
        double currentAvg = getModuleAverage(moduleId);
        int count = moduleTestsCount.getOrDefault(moduleId, 0);

        double newAvg = ((currentAvg * count) + score) / (count + 1);
        moduleTestsCount.put(moduleId, count + 1);
        moduleAverages.put(moduleId, newAvg);
    }

    public void recordQuestionAnswer(String questionId, boolean isCorrect, String cbmLevel) {
        if (userAnswers == null) {
            userAnswers = new HashMap<>();
        }
        UserAnswer record = userAnswers.getOrDefault(questionId, new UserAnswer(questionId));
        record.recordAnswer(isCorrect, cbmLevel);
        userAnswers.put(questionId, record);
    }

    public Map<String, Double> getModuleAverages() {
        return moduleAverages;
    }

    public void setModuleAverages(Map<String, Double> moduleAverages) {
        this.moduleAverages = moduleAverages;
    }

    public Map<String, UserAnswer> getUserAnswers() {
        if (userAnswers == null) {
            userAnswers = new HashMap<>();
        }
        return userAnswers;
    }

    public void setUserAnswers(Map<String, UserAnswer> userAnswers) {
        this.userAnswers = userAnswers;
    }
}
