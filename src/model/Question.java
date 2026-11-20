package model;

import java.util.List;

// Clase que representa la ficha de una pregunta individual del examen
public class Question {

    // Variables privadas con los datos necesarios para cada pregunta del test
    private String id;               // Identificador único de la pregunta (ej. PREG_SI_UT01_001)
    private String statement;        // Enunciado completo de la pregunta
    private List<String> options;    // Lista con las 4 opciones de respuesta [a, b, c, d]
    private int answerIndex;         // Índice entero de la respuesta correcta (0 para a, 1 para b, 2 para c, 3 para d)
    private String explanation;      // Explicación técnica detallada de la respuesta correcta
    private String imageAsset;       // Ruta opcional a una imagen complementaria (ej. img/ut01_cpu.png)
    private boolean hasCode;         // Indica si el enunciado contiene código y requiere fuente monoespaciada
    private boolean isFavorite;      // Marcador para que el usuario pueda repasar esta pregunta más adelante
    private String availableFrom;    // Fecha ISO (YYYY-MM-DD) para desbloqueo automático de la pregunta

    // Constructor vacío (lo exige la librería Gson para leer los archivos JSON)
    public Question() {
    }

    // Constructor completo para crear una pregunta con todos sus datos en memoria
    public Question(String id, String statement, List<String> options, int answerIndex, 
                    String explanation, String imageAsset, boolean hasCode, 
                    boolean isFavorite, String availableFrom) {
        this.id = id;
        this.statement = statement;
        this.options = options;
        this.answerIndex = answerIndex;
        this.explanation = explanation;
        this.imageAsset = imageAsset;
        this.hasCode = hasCode;
        this.isFavorite = isFavorite;
        this.availableFrom = availableFrom;
    }

    /* Getters y Setters para leer y modificar las variables privadas
       desde fuera de la clase */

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

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getAnswerIndex() {
        return answerIndex;
    }

    public void setAnswerIndex(int answerIndex) {
        this.answerIndex = answerIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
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

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public String getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(String availableFrom) {
        this.availableFrom = availableFrom;
    }
}