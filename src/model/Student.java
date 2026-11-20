package model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Student implements Serializable {
    private String studentId;
    private String name;
    private Map<String, UserAnswer> progressMap;

    public Student() {
        this.progressMap = new HashMap<>();
    }

    // Constructor que acepta solo el nombre del alumno
    public Student(String name) {
        this("ALU_" + System.currentTimeMillis(), name);
    }

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.progressMap = new HashMap<>();
    }

    public UserAnswer getOrCreateAnswer(String questionId) {
        if (progressMap == null) {
            progressMap = new HashMap<>();
        }
        return progressMap.computeIfAbsent(questionId, UserAnswer::new);
    }

    // Alias para Main.java
    public UserAnswer getOrCreateAnswerHistory(String questionId) {
        return getOrCreateAnswer(questionId);
    }

    public void recordQuestionResult(String questionId, boolean isCorrect, String cbmLevel) {
        UserAnswer answer = getOrCreateAnswer(questionId);
        answer.recordAnswer(isCorrect, cbmLevel);
    }

    public Map<String, UserAnswer> getProgressMap() {
        if (progressMap == null) {
            progressMap = new HashMap<>();
        }
        return progressMap;
    }

    public String getName() { return name; }
    public String getStudentId() { return studentId; }
}