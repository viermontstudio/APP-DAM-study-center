package controller;

import model.Question;
import model.QuestionProgress;
import model.Student;

import java.util.*;

/**
 * Motor de selección priorizada de preguntas para DAM Study Center.
 * Algoritmo estricto de priorización y desempate:
 * 1. Puntuación de Madurez (0 a 10) ascendente (0 primero, 10 al final).
 * 2. Menor número de veces expuesta (timesExposed) a igual puntuación.
 * 3. Barajado aleatorio en caso de empate exacto en puntuación y veces expuesta.
 * Ubicación: src/controller/TestEngine.java
 */
public class TestEngine {

    public static List<Question> selectPrioritizedQuestions(List<Question> availableQuestions, Student student, int limit) {
        if (availableQuestions == null || availableQuestions.isEmpty()) {
            return new ArrayList<>();
        }

        List<Question> sorted = new ArrayList<>(availableQuestions);

        // Ordenar primero por puntuación ascendente, luego por veces expuesta ascendente
        sorted.sort((q1, q2) -> {
            QuestionProgress p1 = student != null ? student.getProgressForQuestion(q1.getId()) : null;
            QuestionProgress p2 = student != null ? student.getProgressForQuestion(q2.getId()) : null;

            int score1 = p1 != null ? p1.getPuntuacionMadurez() : 0;
            int score2 = p2 != null ? p2.getPuntuacionMadurez() : 0;

            if (score1 != score2) {
                return Integer.compare(score1, score2); // 0 puntos entran primero, 10 al final
            }

            int exp1 = p1 != null ? p1.getTimesExposed() : 0;
            int exp2 = p2 != null ? p2.getTimesExposed() : 0;

            return Integer.compare(exp1, exp2); // Menos veces expuesta entra primero
        });

        // Aplicar azar como desempate únicamente en bloques con exacto score y exacto timesExposed
        List<Question> result = new ArrayList<>();
        int i = 0;
        int n = sorted.size();
        Random random = new Random();

        while (i < n) {
            int j = i;
            QuestionProgress baseP = student != null ? student.getProgressForQuestion(sorted.get(i).getId()) : null;
            int baseScore = baseP != null ? baseP.getPuntuacionMadurez() : 0;
            int baseExp = baseP != null ? baseP.getTimesExposed() : 0;

            while (j < n) {
                QuestionProgress p = student != null ? student.getProgressForQuestion(sorted.get(j).getId()) : null;
                int s = p != null ? p.getPuntuacionMadurez() : 0;
                int e = p != null ? p.getTimesExposed() : 0;
                if (s == baseScore && e == baseExp) {
                    j++;
                } else {
                    break;
                }
            }

            List<Question> group = new ArrayList<>(sorted.subList(i, j));
            Collections.shuffle(group, random);
            result.addAll(group);

            i = j;
        }

        if (limit > 0 && limit < result.size()) {
            return new ArrayList<>(result.subList(0, limit));
        }

        return result;
    }
}
