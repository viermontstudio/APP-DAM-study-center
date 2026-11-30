package model;

import java.util.List;
import java.util.Map;

/**
 * Modelo de datos para una Pregunta de Evaluación.
 * Retroalimentación pedagógica autónoma en 2 niveles (Explicación Teórica Unificada y Desglose por Opciones).
 * Ubicación: src/model/Question.java
 */
public class Question {
    private String id;
    private String statement;
    private String imagenAsset;
    private boolean contieneCodigo;
    private boolean esFavorita;
    private String disponibleDesde;
    private List<String> options;
    private int answerIndex;
    private String explanation;
    private String extendedExplanation;
    private Map<String, String> optionExplanations;

    public Question() {}

    public Question(String id, String statement, List<String> options, int answerIndex, String explanation) {
        this.id = id;
        this.statement = statement;
        this.options = options;
        this.answerIndex = answerIndex;
        this.explanation = explanation;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }

    public String getImagenAsset() { return imagenAsset; }
    public void setImagenAsset(String imagenAsset) { this.imagenAsset = imagenAsset; }

    public boolean isContieneCodigo() { return contieneCodigo; }
    public void setContieneCodigo(boolean contieneCodigo) { this.contieneCodigo = contieneCodigo; }

    public boolean isEsFavorita() { return esFavorita; }
    public void setEsFavorita(boolean esFavorita) { this.esFavorita = esFavorita; }

    public String getDisponibleDesde() { return disponibleDesde; }
    public void setDisponibleDesde(String disponibleDesde) { this.disponibleDesde = disponibleDesde; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public int getAnswerIndex() { return answerIndex; }
    public void setAnswerIndex(int answerIndex) { this.answerIndex = answerIndex; }

    /**
     * Devuelve la explicación teórica unificada de la respuesta correcta.
     * Si extendedExplanation está definido se usa prioritariamente; si no, recurre a explanation para compatibilidad.
     */
    public String getEffectiveExplanation() {
        if (extendedExplanation != null && !extendedExplanation.trim().isEmpty()) {
            return extendedExplanation;
        }
        return explanation;
    }

    public String getExplanation() {
        return getEffectiveExplanation();
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getExtendedExplanation() {
        return getEffectiveExplanation();
    }

    public void setExtendedExplanation(String extendedExplanation) {
        this.extendedExplanation = extendedExplanation;
    }

    public Map<String, String> getOptionExplanations() {
        return optionExplanations;
    }

    public void setOptionExplanations(Map<String, String> optionExplanations) {
        this.optionExplanations = optionExplanations;
    }
}
