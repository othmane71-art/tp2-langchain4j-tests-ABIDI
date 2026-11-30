// Test4 désactivé : la dépendance bge-small-en-v15 est en commentaire dans pom.xml
// pour éviter un conflit avec easy-rag (Test 5). Décommenter les deux pour relancer le Test 4.
/*
package ma.emsi.abidi.tp2tests;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15.BgeSmallEnV15EmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;

public class Test4Embeddings {

    static final String[][] COUPLES = {
            {"Le chat dort sur le canapé.", "Un chat fait la sieste sur le sofa."},
            {"Il fait très chaud aujourd'hui.", "Il fait très froid aujourd'hui."},
            {"J'adore programmer en Java.", "La tour Eiffel se trouve à Paris."},
            {"Comment réinitialiser mon mot de passe ?", "J'ai oublié mon mot de passe, que faire ?"},
            {"Le pare-feu bloque les connexions entrantes.", "Un firewall filtre le trafic réseau entrant."},
            {"Le Maroc a gagné le match hier soir.", "La recette de la pizza demande de la mozzarella."},
            {"Hello, how are you?", "Bonjour, comment allez-vous ?"}
    };

    public static void main(String[] args) {
        EmbeddingModel modeleIntegre = new BgeSmallEnV15EmbeddingModel();

        for (String[] couple : COUPLES) {
            double sim = similarite(modeleIntegre, couple[0], couple[1]);
            System.out.printf("%.4f | %s || %s%n", sim, couple[0], couple[1]);
        }
    }

    static double similarite(EmbeddingModel modele, String a, String b) {
        Embedding ea = modele.embed(a).content();
        Embedding eb = modele.embed(b).content();
        return CosineSimilarity.between(ea, eb);
    }
}

*/