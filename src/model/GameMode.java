package model;

// Enumeración con los tres modos de juego soportados por la aplicación
public enum GameMode {
    SIMULACRO("Modo Simulacro (Examen oficial con tiempo límite y nota al final)"),
    ENTRENAMIENTO("Modo Entrenamiento (Corrección en fallos y aciertos con duda)"),
    TUTOR("Modo Tutor CBM (Explicación continua y diagnóstico tras cada pregunta)");

    private final String description; // Descripción del modo para mostrar en los menús

    // Constructor interno del Enum
    GameMode(String description) {
        this.description = description;
    }

    // Getter de la descripción
    public String getDescription() {
        return description;
    }
}