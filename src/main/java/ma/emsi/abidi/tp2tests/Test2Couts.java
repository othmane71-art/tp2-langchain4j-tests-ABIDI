package ma.emsi.abidi.tp2tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.model.output.TokenUsage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Test2Couts {

    private static final String MODELE = "gemini-3.5-flash-lite";
    private static final String URL_MODELES = "https://openrouter.ai/api/v1/models";
    private static final BigDecimal MILLION = new BigDecimal("1000000");

    // Prix en dollars PAR TOKEN
    record Prix(BigDecimal entree, BigDecimal sortie) {}

    public static void main(String[] args) throws Exception {
        String cle = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName(MODELE)
                .temperature(0.7)
                .build();

        // 1) Question, avec une méthode qui retourne un ChatResponse
        String question = "Quelle est la capitale du Maroc ?";
        ChatResponse reponse = model.chat(UserMessage.from(question));
        System.out.println("Réponse : " + reponse.aiMessage().text());

        // 2) Nombre de tokens
        TokenUsage usage = reponse.tokenUsage();
        int tokensEntree = usage.inputTokenCount();
        int tokensSortie = usage.outputTokenCount();
        int tokensTotal = usage.totalTokenCount() != null ? usage.totalTokenCount() : tokensEntree + tokensSortie;
        int tokensReflexion = Math.max(0, tokensTotal - tokensEntree - tokensSortie);
        System.out.println("Tokens d'entrée : " + tokensEntree);
        System.out.println("Tokens de sortie : " + tokensSortie);
        System.out.println("Tokens de réflexion (total - entrée - sortie) : " + tokensReflexion);

        // 3) Prix du modèle, récupérés automatiquement
        Prix prix = chercherPrix(MODELE);
        if (prix == null) {
            System.out.println("Prix introuvable pour le modèle " + MODELE);
            return;
        }
        System.out.println("Prix entrée : " + prix.entree().multiply(MILLION).stripTrailingZeros().toPlainString()
                + " $ / million de tokens");
        System.out.println("Prix sortie : " + prix.sortie().multiply(MILLION).stripTrailingZeros().toPlainString()
                + " $ / million de tokens");

        // 4) Coût de la requête (la réflexion est facturée comme de la sortie)
        BigDecimal coutEntree = prix.entree().multiply(BigDecimal.valueOf(tokensEntree));
        BigDecimal coutSortie = prix.sortie().multiply(BigDecimal.valueOf(tokensSortie + tokensReflexion));
        BigDecimal coutTotal = coutEntree.add(coutSortie);
        System.out.println("Coût de la requête : " + coutTotal.toPlainString() + " $");

        // 5) Nombre de requêtes similaires pour dépenser 1 dollar
        if (coutTotal.signum() > 0) {
            BigDecimal nombre = BigDecimal.ONE.divide(coutTotal, 0, RoundingMode.DOWN);
            System.out.println("Requêtes similaires pour 1 $ : " + nombre.toPlainString());
        }
    }

    static Prix chercherPrix(String nomModele) throws Exception {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
        HttpRequest requete = HttpRequest.newBuilder(URI.create(URL_MODELES))
                .timeout(Duration.ofSeconds(30)).GET().build();
        HttpResponse<String> reponseHttp = client.send(requete, HttpResponse.BodyHandlers.ofString());

        JsonNode modeles = new ObjectMapper().readTree(reponseHttp.body()).get("data");
        String idVoulu = "google/" + nomModele;
        JsonNode trouve = null;
        for (JsonNode m : modeles) {
            String id = m.get("id").asText();
            if (id.equals(idVoulu)) {
                trouve = m;
                break;
            }
            if (trouve == null && id.startsWith(idVoulu) && !id.contains(":")) {
                trouve = m;
            }
        }
        if (trouve == null) {
            return null;
        }
        JsonNode pricing = trouve.get("pricing");
        return new Prix(new BigDecimal(pricing.get("prompt").asText()),
                new BigDecimal(pricing.get("completion").asText()));
    }
}