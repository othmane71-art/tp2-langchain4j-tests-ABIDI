package ma.emsi.abidi.tp2tests;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;

import java.util.Map;

public class Test3Traducteur {

    public static void main(String[] args) {
        String cle = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash")
                .temperature(0.7)
                .build();

        // ----- Partie 1 : template avec UNE variable -----
        PromptTemplate template1 = PromptTemplate.from("Traduis le texte suivant en anglais : {{it}}");
        Prompt prompt1 = template1.apply("Bonjour, je m'appelle Othmane et j'étudie l'intelligence artificielle.");
        System.out.println("=== Partie 1 : une variable ===");
        System.out.println("Prompt envoyé : " + prompt1.text());
        System.out.println("Réponse : " + model.chat(prompt1.text()));

        // ----- Partie 2 : template avec DEUX variables -----
        PromptTemplate template2 = PromptTemplate.from("Traduis le texte suivant en {{langue}} : {{texte}}");

        Prompt prompt2a = template2.apply(Map.of(
                "langue", "espagnol",
                "texte", "Bonjour, je m'appelle Othmane et eleve ingenieur en cybersecurite et infrastructure reseaux."));
        System.out.println("\n=== Partie 2 : deux variables ===");
        System.out.println("Prompt envoyé : " + prompt2a.text());
        System.out.println("Réponse : " + model.chat(prompt2a.text()));

        // Le même template réutilisé avec d'autres valeurs
        Prompt prompt2b = template2.apply(Map.of(
                "langue", "arabe",
                "texte", "Où se trouve la gare ?"));
        System.out.println("\nPrompt envoyé : " + prompt2b.text());
        System.out.println("Réponse : " + model.chat(prompt2b.text()));
    }
}