package controller;

import model.Question;
import model.Student;
import model.UserAnswer;

import java.util.*;

/**
 * Motor de barajado y selección inteligente de preguntas basado en 7 niveles de prioridad.
 * Elimina puntos ciegos y garantiza la cobertura completa del temario.
 * Ubicación: src/controller/TestEngine.java
 */
public class TestEngine {

    /**
     * Ordena y selecciona un subconjunto de preguntas aplicando el algoritmo de 7 prioridades.
     *
     * @param questions Lista completa de preguntas disponibles en la UT o Módulo.
     * @param student Perfil del estudiante con su historial de respuestas.
     * @param limit Número máximo de preguntas solicitadas para la partida.
     * @return Lista de preguntas optimizadas para el máximo rendimiento de estudio.
     */
    public static List<Question> selectPrioritizedQuestions(List<Question> questions, Student student, int limit) {
        if (questions == null || questions.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, UserAnswer> history = (student != null && student.getUserAnswers() != null) 
                                         ? student.getUserAnswers() 
                                         : new HashMap<>();

        // Listas para clasificar las preguntas en los 7 niveles de prioridad
        List<Question> level1NoVistas = new ArrayList<>();
        List<Question> level2FallosAltaSeguridad = new ArrayList<>();
        List<Question> level3FallosEstandar = new ArrayList<>();
        List<Question> level4DudasFalladas = new ArrayList<>();
        List<Question> level5DudasAcertadas = new ArrayList<>();
        List<Question> level6PocoExpuestas = new ArrayList<>();
        List<Question> level7Dominadas = new ArrayList<>();

        for (Question q : questions) {
            UserAnswer record = history.get(q.getId());

            if (record == null || record.getTimesExposed() == 0) {
                level1NoVistas.add(q);
            } else {
                int exposed = record.getTimesExposed();
                int correct = record.getTimesCorrect();
                int incorrect = record.getTimesIncorrect();
                String lastCbm = record.getLastCbmLevel();

                if (incorrect > 0 && ("C1".equalsIgnoreCase(lastCbm) || "C2".equalsIgnoreCase(lastCbm))) {
                    level2FallosAltaSeguridad.add(q);
                } else if (incorrect > 0 && !"C3".equalsIgnoreCase(lastCbm)) {
                    level3FallosEstandar.add(q);
                } else if (incorrect > 0 && "C3".equalsIgnoreCase(lastCbm)) {
                    level4DudasFalladas.add(q);
                } else if (correct > 0 && "C3".equalsIgnoreCase(lastCbm)) {
                    level5DudasAcertadas.add(q);
                } else if (exposed < 3) {
                    level6PocoExpuestas.add(q);
                } else {
                    level7Dominadas.add(q);
                }
            }
        }

        // Aleatorizar individualmente dentro de cada grupo para variabilidad
        Collections.shuffle(level1NoVistas);
        Collections.shuffle(level2FallosAltaSeguridad);
        Collections.shuffle(level3FallosEstandar);
        Collections.shuffle(level4DudasFalladas);
        Collections.shuffle(level5DudasAcertadas);
        Collections.shuffle(level6PocoExpuestas);
        Collections.shuffle(level7Dominadas);

        // Concatenar respetando estrictamente la jerarquía del Nivel 1 al 7
        List<Question> prioritizedList = new ArrayList<>();
        prioritizedList.addAll(level1NoVistas);
        prioritizedList.addAll(level2FallosAltaSeguridad);
        prioritizedList.addAll(level3FallosEstandar);
        prioritizedList.addAll(level4DudasFalladas);
        prioritizedList.addAll(level5DudasAcertadas);
        prioritizedList.addAll(level6PocoExpuestas);
        prioritizedList.addAll(level7Dominadas);

        int max = Math.min(limit, prioritizedList.size());
        return new ArrayList<>(prioritizedList.subList(0, max));
    }
}
