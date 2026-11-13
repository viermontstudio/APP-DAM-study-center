package model;

import java.util.List;

public class Quiz {

    // Variables privadas con los datos necesarios para cada tema o test
    private String subjectId;      // Ej: "SI" (Sistemas Informáticos)
    private String unitId;         // Ej: "UT01"
    private String title;          // Título para el botón (Ej: "Instalación de SO")
    private String availableFrom;  // Fecha del Date Lock (o null si está abierto)
    private List<Question> questions; // Lista con todas las preguntas del tema

    // Constructor vacío (lo exige la librería JSON para leer el archivo)
    public Quiz() {
    }

    // Constructor completo para crear un test y meterle todos los datos
    public Quiz(
            String subjectId,
            String unitId,
            String title,
            String availableFrom,
            List<Question> questions
    ) {
        this.subjectId = subjectId;
        this.unitId = unitId;
        this.title = title;
        this.availableFrom = availableFrom;
        this.questions = questions;
    }

    // Getters y Setters para leer y modificar las variables desde fuera de la clase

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