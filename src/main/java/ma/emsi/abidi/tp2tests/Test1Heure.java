package ma.emsi.abidi.tp2tests;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;

public class Test1Heure {

    public static void main(String[] args) {
        String cle = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash")
                .temperature(0.7)
                .build();

        String question = "Quelle heure est-il maintenant ?";
        String reponse = model.chat(question);
        System.out.println("Question : " + question);
        System.out.println("Réponse : " + reponse);
    }
}