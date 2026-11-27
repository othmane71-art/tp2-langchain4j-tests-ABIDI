package ma.emsi.abidi.tp2tests;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;

public class Test1Nom {

    public static void main(String[] args) {
        String cle = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash")
                .temperature(0.7)
                .build();

        String q1 = "Bonjour, je m'appelle Othmane ABIDI.";
        String r1 = model.chat(q1);
        System.out.println("Question 1 : " + q1);
        System.out.println("Réponse 1 : " + r1);

        String q2 = "Quel est mon nom ?";
        String r2 = model.chat(q2);
        System.out.println("Question 2 : " + q2);
        System.out.println("Réponse 2 : " + r2);
    }
}