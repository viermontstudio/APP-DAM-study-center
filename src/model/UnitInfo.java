package model;

// Clase que guarda la información básica de una Unidad de Trabajo dentro del catálogo
public class UnitInfo {

    // Variables privadas para el id, el título y el archivo JSON de la unidad
    private String id;      // Identificador de la UT (ej. UT01)
    private String title;   // Nombre de la unidad (ej. Explotación de sistemas)
    private String file;    // Nombre del archivo JSON (ej. si-ut01.json)

    // Constructor vacío exigido por Gson
    public UnitInfo() {
    }

    // Constructor completo para asignar los campos directamente
    public UnitInfo(String id, String title, String file) {
        this.id = id;
        this.title = title;
        this.file = file;
    }

    /* Getters y Setters para acceder a los atributos */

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

    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
    }
}