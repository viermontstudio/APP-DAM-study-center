package model;

import java.util.List;

// Clase que representa un cuestionario o test completo perteneciente a una Unidad de Trabajo
public class Quiz {

    // Variables privadas con los datos necesarios para cada tema o test
    private String id;               // Identificador del cuestionario (ej. SI_UT01_QUIZ)
    private String subjectId;        // Código de la asignatura (ej. SI, BD, PR)
    private String unitId;           // Código de la unidad de trabajo (ej. UT01)
    private String title;            // Título descriptivo del tema
    private String availableFrom;    // Fecha de apertura o candado
    private List<Question> questions;// Lista con todas las preguntas del test

    // Constructor vacío (lo exige la librería Gson para leer el archivo JSON)
    public Quiz() {
    }

    // Constructor completo para crear un test y meterle todos los datos manualmente
    public Quiz(String id, String subjectId, String unitId, String title, 
                String availableFrom, List<Question> questions) {
        this.id = id;
        this.subjectId = subjectId;
        this.unitId = unitId;
        this.title = title;
        this.availableFrom = availableFrom;
        this.questions = questions;
    }

    /* Getters y Setters para leer y modificar las variables privadas
       desde fuera de la clase */

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(String availableFrom) {
        this.availableFrom = availableFrom;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }
}