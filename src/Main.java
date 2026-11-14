import model.Manifest;
import model.Question;
import model.Quiz;
import service.AssetLoader;

public class Main {

    public static void main(String[] args){

        // Carga el catálogo de unidades disponibles (manifest.json)
        Manifest manifest = AssetLoader.loadManifestFromJson("manifest.json");
        System.out.println("Cargando el catálogo de asignaturas...\n");

        if (manifest == null){
            System.out.println("Error: No se pudo cargar el archivo manifest.json");
        }

        System.out.println("Cargando el test de Sistemas Informáticos\n");

        Quiz quiz = AssetLoader.loadQuizFromJson("sample_quiz.json");

         // Comprobamos si la carga ha sido exitosa
        if (quiz != null) {
            System.out.println("✅ ¡Examen cargado correctamente!");
            System.out.println("--------------------------------------------------");
            System.out.println("Asignatura: " + quiz.getSubjectId());
            System.out.println("Unidad: " + quiz.getUnitId());
            System.out.println("Título: " + quiz.getTitle());
            System.out.println("Total preguntas: " + quiz.getQuestions().size());
            System.out.println("--------------------------------------------------\n");

            // Mostramos la primera pregunta como comprobación de que funciona
            if (!quiz.getQuestions().isEmpty()) {
                Question p1 = quiz.getQuestions().get(0);
                System.out.println("PREGUNTA DE PRUEBA:");
                System.out.println("• Enunciado: " + p1.getStatement());
                System.out.println("• Opciones disponibles: " + p1.getOptions());
                System.out.println("• Explicación: " + p1.getExplanation());
            }
        } else {
            System.out.println("No se pudo cargar el archivo. Comprueba que está dentro de src/.");
        }
    }
}