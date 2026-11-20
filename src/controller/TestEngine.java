package controller;

import model.Question;
import model.Student;
import model.UserAnswer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Motor encargado de aplicar el algoritmo de priorización en 7 niveles y preparar las preguntas
public class TestEngine {

    // Método principal que ordena las preguntas del cuestionario usando la jerarquía estricta CBM
    public static List<Question> prioritizeQuestions(List<Question> rawQuestions, Student student, int limit) {
        // Creamos una copia de la lista para no modificar la original
        List<Question> sorted = new ArrayList<>(rawQuestions);

        // Ordenamos las preguntas comparando el nivel de prioridad asignado a cada una (del nivel 1 al 7)
        sorted.sort(Comparator.comparingInt(q -> getPriorityLevel(q, student)));

        // Si el usuario ha solicitado un límite menor de preguntas, cortamos la lista
        if (limit > 0 && limit < sorted.size()) {
            return sorted.subList(0, limit);
        }

        return sorted;
    }

    // Asigna el nivel numérico de prioridad (1 a 7) según la historia CBM de la pregunta para el alumno
    private static int getPriorityLevel(Question q, Student student) {
        UserAnswer history = student.getProgressMap().get(q.getId());

        // Prioridad 1: Preguntas No Vistas (timesExposed == 0)
        if (history == null || history.getTimesExposed() == 0) {
            return 1;
        }

        boolean lastCorrect = history.isLastWasCorrect();
        String cbm = history.getLastCbmLevel();
        if (cbm == null) cbm = "C1";

        // Prioridad 2: Falladas con Alta Seguridad (Falsa Confianza C1 o C2) -> Desmantelar error grave
        if (!lastCorrect && (cbm.equalsIgnoreCase("C1") || cbm.equalsIgnoreCase("C2"))) {
            return 2;
        }

        // Prioridad 3: Falladas de otra forma (Falladas estándar)
        if (!lastCorrect && !cbm.equalsIgnoreCase("C3")) {
            return 3;
        }

        // Prioridad 4: Dudosas Falladas (C3 Incorrectas)
        if (!lastCorrect && cbm.equalsIgnoreCase("C3")) {
            return 4;
        }

        // Prioridad 5: Dudosas Acertadas (C3 Correctas) -> Requieren práctica para pasar a C1
        if (lastCorrect && cbm.equalsIgnoreCase("C3")) {
            return 5;
        }

        // Prioridad 6: Vistas pero menos veces (menos de 3 exposiciones)
        if (history.getTimesExposed() < 3) {
            return 6;
        }

        // Prioridad 7: Dominadas (acertadas repetidamente con C1/C2)
        return 7;
    }
}