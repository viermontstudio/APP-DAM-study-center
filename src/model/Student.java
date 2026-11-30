package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Modelo del estudiante con su perfil y registro simplificado de progreso por pregunta.
 * Ubicación: src/model/Student.java
 */
public class Student {
    private String name;
    private Map<String, QuestionProgress> questionProgressMap;

    public Student() {
        this.name = "Estudiante DAM";
        this.questionProgressMap = new HashMap<>();
    }

    public Student(String name) {
        this.name = name;
        this.questionProgressMap = new HashMap<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Map<String, QuestionProgress> getQuestionProgressMap() {
        if (questionProgressMap == null) {
            questionProgressMap = new HashMap<>();
        }
        return questionProgressMap;
    }

    public void setQuestionProgressMap(Map<String, QuestionProgress> questionProgressMap) {
        this.questionProgressMap = questionProgressMap;
    }

    /**
     * Obtiene el objeto de progreso de una pregunta o crea uno nuevo si es la primera vez.
     */
    public QuestionProgress getProgressForQuestion(String questionId) {
        getQuestionProgressMap();
        return questionProgressMap.computeIfAbsent(questionId, QuestionProgress::new);
    }
}
