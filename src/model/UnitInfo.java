package model;

import com.google.gson.annotations.SerializedName;

/**
 * Metadatos de una Unidad de Trabajo (UT).
 * Incluye anotaciones @SerializedName con alías alternativos para ser compatible
 * con cualquier variante de clave en manifest.json (jsonFile, file, json, jsonPath)
 * y resolución automática de fallback (ej: si-ut01.json).
 * Ubicación: src/model/UnitInfo.java
 */
public class UnitInfo {
    private String id;
    private String title;

    @SerializedName(value = "jsonFile", alternate = {"file", "json", "jsonPath", "fileName", "json_file"})
    private String jsonFile;

    public UnitInfo() {
    }

    public UnitInfo(String id, String title, String jsonFile) {
        this.id = id;
        this.title = title;
        this.jsonFile = jsonFile;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Devuelve el nombre del archivo JSON registrado.
     */
    public String getJsonFile() {
        return jsonFile;
    }

    /**
     * Devuelve el archivo JSON o calcula un nombre estándar de fallback si manifest.json no lo definía.
     * Ejemplo: moduleId="SI", id="UT01" -> "si-ut01.json"
     */
    public String getJsonFile(String moduleId) {
        if (jsonFile != null && !jsonFile.trim().isEmpty() && !"null".equalsIgnoreCase(jsonFile.trim())) {
            return jsonFile;
        }

        if (moduleId != null && id != null) {
            String mod = moduleId.toLowerCase().trim();
            String unit = id.toLowerCase().trim();
            if (!unit.startsWith("ut")) {
                try {
                    int num = Integer.parseInt(unit);
                    unit = String.format("ut%02d", num);
                } catch (NumberFormatException ignored) {
                    unit = "ut" + unit;
                }
            }
            return mod + "-" + unit + ".json";
        }

        return jsonFile;
    }

    public void setJsonFile(String jsonFile) {
        this.jsonFile = jsonFile;
    }
}
