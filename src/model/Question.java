package model;

import java.util.List;

/**
 * Entidad de pregunta individual para DAM Study Center.
 * Incluye constructores sobrecargados para garantizar retrocompatibilidad con versiones anteriores de Main.java.
 * Ubicación: src/model/Question.java
 */
public class Question {
    private String id;               // Identificador único de la pregunta (ej. PREG_SI_UT01_001)
    private String statement;        // Enunciado completo de la pregunta
    private List<String> options;    // Lista con las 4 opciones de respuesta [a, b, c, d]
    private int answerIndex;         // Índice entero de la respuesta correcta (0 a 3)
    private String explanation;      // Explicación técnica detallada de la respuesta correcta
    private String sectionAnchor;    // Ancla al encabezado del resumen en GitHub (#slug)
    private String imageAsset;       // Ruta opcional a una imagen complementaria (ej. img/ut01_cpu.png)
    private boolean hasCode;         // Indica si el enunciado contiene código y requiere fuente monoespaciada
    private boolean isFavorite;      // Marcador para que el usuario pueda repasar esta pregunta más adelante
    private String availableFrom;    // Fecha ISO (YYYY-MM-DD) para desbloqueo automático de la pregunta

    // 1. Constructor vacío (exigido por Gson para deserializar JSON)
    public Question() {
    }

    // 2. Constructor completo de 10 parámetros (con sectionAnchor)
    public Question(String id, String statement, List<String> options, int answerIndex, 
                    String explanation, String sectionAnchor, String imageAsset, 
                    boolean hasCode, boolean isFavorite, String availableFrom) {
        this.id = id;
        this.statement = statement;
        this.options = options;
        this.answerIndex = answerIndex;
        this.explanation = explanation;
        this.sectionAnchor = sectionAnchor;
        this.imageAsset = imageAsset;
        this.hasCode = hasCode;
        this.isFavorite = isFavorite;
        this.availableFrom = availableFrom;
    }

    // 3. Constructor legacy de 9 parámetros (sin sectionAnchor)
    public Question(String id, String statement, List<String> options, int answerIndex, 
                    String explanation, String imageAsset, boolean hasCode, 
                    boolean isFavorite, String availableFrom) {
        this(id, statement, options, answerIndex, explanation, null, imageAsset, hasCode, isFavorite, availableFrom);
    }

    // 4. Constructor legacy de 8 parámetros (sin sectionAnchor ni availableFrom)
    public Question(String id, String statement, List<String> options, int answerIndex, 
                    String explanation, String imageAsset, boolean hasCode, boolean isFavorite) {
        this(id, statement, options, answerIndex, explanation, null, imageAsset, hasCode, isFavorite, null);
    }

    // 5. Constructor mínimo de 5 parámetros
    public Question(String id, String statement, List<String> options, int answerIndex, String explanation) {
        this(id, statement, options, answerIndex, explanation, null, null, false, false, null);
    }

    /* Getters y Setters */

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

    public String getSectionAnchor() {
        return sectionAnchor;
    }

    public void setSectionAnchor(String sectionAnchor) {
        this.sectionAnchor = sectionAnchor;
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
        this.isFavorite = favorite;
    }

    public String getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(String availableFrom) {
        this.availableFrom = availableFrom;
    }
}
