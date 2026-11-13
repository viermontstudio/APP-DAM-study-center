package service;

// Importamos librería de Google para leer archivos JSON y convertirlos en objetos Java
import com.google.gson.Gson; 

// Clase que guardará el test
import model.Quiz;

// Herramientas de Java para abrir y leer archivos de texto
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class AssetLoader {

    // Método principal: carga un test desde un JSON
    public static Quiz loadQuizFromJson(String resourcePath) {

        // Control de errores por si el archivo no existe o está dañado
        try {
            // 1. Buscamos el archivo dentro de la carpeta de recursos (src/)
            InputStream inputStream = AssetLoader.class.getClassLoader().getResourceAsStream(resourcePath);

            // 2. Si no encuentra el archivo, mostramos un aviso y salimos
            if (inputStream == null) {
                System.err.println("No se encontró el archivo en src/: " + resourcePath);
                return null;
            }

            // 3. Convertimos los bytes en texto legible UTF-8
            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            // 4. Creamos una instancia de Gson
            Gson gson = new Gson();

            // 5. Gson lee el texto del archivo y lo transforma en nuestro objeto Quiz
            Quiz quiz = gson.fromJson(reader, Quiz.class);

            // 6. Cerramos el lector del archivo
            reader.close();

            // 7. Devolvemos el test ya cargado en memoria
            return quiz;

        } catch (Exception e) {
            System.err.println("❌ Error al procesar el archivo JSON: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}