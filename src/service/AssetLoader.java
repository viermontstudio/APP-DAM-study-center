package service;

import com.google.gson.Gson;
import model.Manifest;
import model.Quiz;

import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Cargador dinámico de recursos, exámenes JSON públicos y tests privados cifrados (.enc).
 * Protegido contra punteros nulos y preparado para entornos CLI y Android.
 * Ubicación: src/service/AssetLoader.java
 */
public class AssetLoader {

    private static final Gson gson = new Gson();

    /**
     * Carga un objeto Quiz desde un archivo JSON público, un examen privado local o un archivo cifrado (.enc).
     *
     * @param resourcePath Ruta del archivo (ej: "si-ut01.json", "private/examen-oficial.enc")
     * @return Objeto Quiz cargado en RAM o null si falla.
     */
    public static Quiz loadQuizFromJson(String resourcePath) {
        return loadQuizFromJson(resourcePath, null);
    }

    /**
     * Sobrecarga con soporte para clave de descifrado AES-256 (.enc).
     */
    public static Quiz loadQuizFromJson(String resourcePath, String password) {
        if (resourcePath == null || resourcePath.trim().isEmpty() || "null".equalsIgnoreCase(resourcePath.trim())) {
            System.err.println("[WARN] Intentando cargar un recurso JSON con ruta nula o vacía.");
            return null;
        }

        try {
            // 1. Comprobación en carpeta privada local (src/private/)
            File privateFile = new File("src/private/" + resourcePath);
            if (privateFile.exists()) {
                System.out.println("[INFO] 🔒 Cargando examen privado local: " + privateFile.getName());

                // Si es un archivo cifrado .enc
                if (privateFile.getName().endsWith(".enc")) {
                    if (password == null || password.trim().isEmpty()) {
                        System.err.println("[ERROR] El archivo requiere clave de descifrado AES-256.");
                        return null;
                    }
                    try (InputStream fis = java.nio.file.Files.newInputStream(privateFile.toPath())) {
                        String decryptedJson = CryptoUtils.decryptStreamToString(fis, password);
                        return gson.fromJson(decryptedJson, Quiz.class);
                    }
                }

                // Si es JSON estándar en private/
                try (FileReader reader = new FileReader(privateFile, StandardCharsets.UTF_8)) {
                    return gson.fromJson(reader, Quiz.class);
                }
            }

            // 2. Búsqueda en classpath estándar (src/)
            InputStream inputStream = AssetLoader.class.getClassLoader().getResourceAsStream(resourcePath);

            if (inputStream == null) {
                // Intento secundario en disco si no se cargó como recurso de ClassLoader
                File diskFile = new File("src/" + resourcePath);
                if (!diskFile.exists()) {
                    diskFile = new File(resourcePath);
                }

                if (diskFile.exists()) {
                    if (diskFile.getName().endsWith(".enc")) {
                        if (password == null || password.trim().isEmpty()) {
                            System.err.println("[ERROR] El recurso .enc requiere clave de descifrado.");
                            return null;
                        }
                        try (InputStream fis = java.nio.file.Files.newInputStream(diskFile.toPath())) {
                            String decryptedJson = CryptoUtils.decryptStreamToString(fis, password);
                            return gson.fromJson(decryptedJson, Quiz.class);
                        }
                    }
                    try (FileReader reader = new FileReader(diskFile, StandardCharsets.UTF_8)) {
                        return gson.fromJson(reader, Quiz.class);
                    }
                }

                System.err.println("[WARN] No se encontró el cuestionario '" + resourcePath + "' ni en src/ ni en classpath.");
                return null;
            }

            // Si es un recurso cifrado .enc
            if (resourcePath.endsWith(".enc")) {
                if (password == null || password.trim().isEmpty()) {
                    System.err.println("[ERROR] El recurso .enc requiere clave de descifrado.");
                    return null;
                }
                String decryptedJson = CryptoUtils.decryptStreamToString(inputStream, password);
                return gson.fromJson(decryptedJson, Quiz.class);
            }

            // Lectura de JSON estándar
            try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                return gson.fromJson(reader, Quiz.class);
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Error procesando cuestionario '" + resourcePath + "': " + e.getMessage());
            return null;
        }
    }

    /**
     * Carga el catálogo principal de módulos y unidades (manifest.json).
     */
    public static Manifest loadManifestFromJson(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            resourcePath = "manifest.json";
        }

        try {
            InputStream inputStream = AssetLoader.class.getClassLoader().getResourceAsStream(resourcePath);

            if (inputStream == null) {
                File diskFile = new File("src/" + resourcePath);
                if (!diskFile.exists()) {
                    diskFile = new File(resourcePath);
                }

                if (diskFile.exists()) {
                    try (FileReader reader = new FileReader(diskFile, StandardCharsets.UTF_8)) {
                        return gson.fromJson(reader, Manifest.class);
                    }
                }
                System.err.println("[WARN] No se encontró '" + resourcePath + "' en src/ o raíz.");
                return null;
            }

            try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                return gson.fromJson(reader, Manifest.class);
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Error leyendo catálogo manifest.json: " + e.getMessage());
            return null;
        }
    }
}
