package service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Arrays;

/**
 * Utilidad de cifrado y descifrado simétrico AES-256 para exámene y test privados (.enc).
 * Desencripta directamente en memoria RAM sin generar archivos temporales en disco.
 * Ubicación: src/service/CryptoUtils.java
 */
public class CryptoUtils {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE = 256;
    private static final int ITERATIONS = 65536;
    private static final byte[] FIXED_SALT = "DAM_STUDY_CENTER_SALT_2026".getBytes(StandardCharsets.UTF_8);
    private static final byte[] FIXED_IV = "DAM_STUDY_IV_123".getBytes(StandardCharsets.UTF_8); // 16 bytes

    /**
     * Genera una clave AES de 256 bits a partir de una contraseña de texto plano.
     */
    private static SecretKey deriveKey(String password) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), FIXED_SALT, ITERATIONS, KEY_SIZE);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), "AES");
    }

    /**
     * Descifra un flujo de entrada cifrado (.enc) y devuelve el texto plano desencriptado (JSON) en RAM.
     *
     * @param encryptedStream Flujo de bytes del archivo .enc
     * @param password Clave secreta o contraseña de acceso
     * @return Cadena JSON desencriptada en UTF-8
     */
    public static String decryptStreamToString(InputStream encryptedStream, String password) throws Exception {
        byte[] encryptedBytes = encryptedStream.readAllBytes();
        SecretKey secretKey = deriveKey(password);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(Arrays.copyOf(FIXED_IV, 16));
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * Cifra una cadena de texto (JSON) y devuelve los bytes cifrados en AES-256.
     * Útil para utilidades de empaquetado de exámenes offline.
     */
    public static byte[] encryptStringToBytes(String plainTextJson, String password) throws Exception {
        SecretKey secretKey = deriveKey(password);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(Arrays.copyOf(FIXED_IV, 16));
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

        return cipher.doFinal(plainTextJson.getBytes(StandardCharsets.UTF_8));
    }
}
