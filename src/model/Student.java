package model;

import service.BadgeManager.GenderProfile;
import service.BadgeManager.ModuleProgress;

import java.util.*;

/**
 * Student.java — Modelo de datos del estudiante.
 * Ubicación en proyecto: src/model/Student.java
 */
public class Student {

    private String id;
    private String name;
    private String email;
    private GenderProfile genderProfile;
    private final Map<String, ModuleProgress> moduleProgressMap = new LinkedHashMap<>();
    private final Map<String, UserAnswer> userAnswers = new LinkedHashMap<>();

    public Student() {
        this("STU-001", "Estudiante DAM", "estudiante@dam.edu", GenderProfile.NEUTRO);
    }

    public Student(String id, String name, String email, GenderProfile genderProfile) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.genderProfile = (genderProfile != null) ? genderProfile : GenderProfile.NEUTRO;
        initDefaultModules();
    }

    private void initDefaultModules() {
        String[] defaultModules = {
            "PR", "BD", "SI", "ED", "LM", "IPE_1", "ING",
            "AD", "DI", "PMDM", "SGE", "IPE_2", "PROY"
        };
        for (String code : defaultModules) {
            moduleProgressMap.put(code, new ModuleProgress(code));
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public GenderProfile getGenderProfile() { return genderProfile; }
    public void setGenderProfile(GenderProfile genderProfile) {
        this.genderProfile = (genderProfile != null) ? genderProfile : GenderProfile.NEUTRO;
    }

    public Map<String, ModuleProgress> getModuleProgressMap() {
        return Collections.unmodifiableMap(moduleProgressMap);
    }

    public ModuleProgress getModuleProgress(String moduleCode) {
        return moduleProgressMap.computeIfAbsent(moduleCode, ModuleProgress::new);
    }

    public Map<String, UserAnswer> getUserAnswers() {
        return userAnswers;
    }

    public Map<String, UserAnswer> getAnswers() {
        return userAnswers;
    }

    public double getModuleAverage(String moduleCode) {
        ModuleProgress mp = moduleProgressMap.get(moduleCode);
        return (mp != null) ? mp.getMaturityScore() : 0.0;
    }

    public QuestionProgress getProgressForQuestion(String questionId) {
        UserAnswer ua = userAnswers.get(questionId);
        if (ua != null) {
            return new QuestionProgress(ua.getQuestionId(), ua.getTimesExposed(), ua.getTimesCorrect(), ua.getTimesIncorrect(), ua.getLastCbmLevel());
        }
        return new QuestionProgress(questionId, 0, 0, 0, "C1");
    }

    public void addUserAnswer(UserAnswer answer) {
        if (answer != null && answer.getQuestionId() != null) {
            userAnswers.put(answer.getQuestionId(), answer);
        }
    }

    public void clearAllAnswersAndStats() {
        userAnswers.clear();
        for (ModuleProgress mp : moduleProgressMap.values()) {
            mp.updateScore(0, 0.0);
        }
    }

    public boolean hasReachedSiliconSingularity() {
        if (moduleProgressMap.size() < 13) return false;
        for (ModuleProgress progress : moduleProgressMap.values()) {
            if (progress.getCurrentLevel() < 7) {
                return false;
            }
        }
        return true;
    }
}
