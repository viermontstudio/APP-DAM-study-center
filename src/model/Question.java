package model;

import java.util.List;

public class Question {

    // Variables privadas con los datos necesarios para cada pregunta del test
    private String id;
    private String statement;
    private String imageAsset;
    private boolean hasCode;
    private List<String> options;
    private int correctAnswer;
    private String explanation;
    private String summaryRef; // Guarda la sección del resumen donde explica la pregunta

    // Constructor vacío (lo pide la librería JSON para poder leer el archivo)
    public Question() {
    }

    // Constructor completo (para crear una pregunta y meterle los datos)
    public Question(
            String id,
            String statement,
            String imageAsset,
            boolean hasCode,
            List<String> options,
            int correctAnswer,
            String explanation,
            String summaryRef) {
        this.id = id;
        this.statement = statement;
        this.imageAsset = imageAsset;
        this.hasCode = hasCode;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.summaryRef = summaryRef;
    }

    // Comprueba si la opción elegida es la correcta
    public boolean isCorrect(int selectedOption) {
        return selectedOption == this.correctAnswer;
    }

    // Métodos Getters y Setters para leer y modificar las variables desde fuera de
    // la clase
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatement() {
        return statement;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public String getImageAsset() {
        return imageAsset;
    }

    public void setImageAsset(String imageAsset) {
        this.imageAsset = imageAsset;
    }

    public boolean isHasCode() {
        return hasCode;
    }

    public void setHasCode(boolean hasCode) {
        this.hasCode = hasCode;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(int correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getSummaryRef() {
        return summaryRef;
    }

    public void setSummaryRef(String summaryRef) {
        this.summaryRef = summaryRef;
    }
}