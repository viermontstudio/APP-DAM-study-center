package service;

// Importamos la librería de Google para leer archivos JSON y convertirlos en objetos Java
import com.google.gson.Gson;

// Importamos las clases modelo del proyecto
import model.Manifest;
import model.Quiz;

// Herramientas de Java para abrir, leer e inspeccionar archivos del sistema
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

// Clase encargada de cargar los cuestionarios y el catálogo desde disco o memoria
public class AssetLoader {

    // Instancia única de Gson para reutilizar en todas las lecturas
    private static final Gson gson = new Gson();

    // Método principal: carga un test desde un archivo JSON (público o examen privado local)
    public static Quiz loadQuizFromJson(String resourcePath) {

        // Control de errores por si el archivo no existe o está dañado
        try {
            // 1. Comprobamos si existe en la carpeta privada local (src/private/) para exámenes personales
            File privateFile = new File("src/private/" + resourcePath);
            if (privateFile.exists()) {
                System.out.println("[INFO] 🔒 Cargando examen privado local: " + privateFile.getName());
                try (FileReader reader = new FileReader(privateFile, StandardCharsets.UTF_8)) {
                    return gson.fromJson(reader, Quiz.class);
                }
            }

            // 2. Si no es un examen privado, buscamos el archivo dentro de los recursos estándar (src/)
            InputStream inputStream = AssetLoader.class.getClassLoader().getResourceAsStream(resourcePath);

            // Si no encuentra el archivo en ninguna ruta, mostramos aviso y devolvemos null
            if (inputStream == null) {
                System.err.println("No se encontró el archivo de preguntas en src/: " + resourcePath);
                return null;
            }

            // Convertimos los bytes del archivo en texto legible UTF-8
            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            // Gson lee el texto y lo transforma automáticamente en nuestro objeto Quiz
            Quiz quiz = gson.fromJson(reader, Quiz.class);

            // Cerramos el lector del archivo
            reader.close();

            // Devolvemos el test ya cargado en memoria
            return quiz;

        } catch (Exception e) {
            System.err.println("Error al procesar el archivo JSON: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Método para cargar el catálogo principal de módulos y unidades (manifest.json)
    public static Manifest loadManifestFromJson(String resourcePath) {
        try {
            // Buscamos el manifest.json en los recursos
            InputStream inputStream = AssetLoader.class.getClassLoader().getResourceAsStream(resourcePath);

            if (inputStream == null) {
                System.err.println("No se pudo encontrar el catálogo manifest.json en src/: " + resourcePath);
                return null;
            }

            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            Manifest manifest = gson.fromJson(reader, Manifest.class);
            reader.close();

            return manifest;

        } catch (Exception e) {
            System.err.println("Error al procesar el catálogo manifest.json: " + e.getMessage());
            return null;
        }
    }
}