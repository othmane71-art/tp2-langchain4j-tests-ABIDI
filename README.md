# Tests LangChain4j avec l'API Gemini

Projet Java (Maven) de tests autour de LangChain4j et de l'API Gemini : appels au LLM, calcul de coût en tokens, templates de prompts, embeddings, RAG et utilisation d'outils (function calling).
Chaque test est une classe avec une méthode `main` qui se lance séparément.

- **Auteur** : Othmane ABIDI
- **Package principal** : `ma.emsi.abidi.tp2tests`
- **Modèle de chat** : `gemini-3.5-flash-lite` (API Gemini, via `langchain4j-google-genai`)
- **Java** : 25 (`maven.compiler.release`)
- **LangChain4j** : 1.22.0 (modules beta : 1.22.0-beta32)

## Vue d'ensemble

![Schéma d'architecture du projet](docs/schema.png)

Ce schéma résume l'architecture globale des 7 tests réalisés autour de LangChain4j et de l'API Gemini :

- **Cœur de l'application** : une application Java 25 utilisant LangChain4j 1.22 pour communiquer avec le modèle `gemini-3.5-flash-lite`.
- **Progression fonctionnelle (Tests 1 à 6)** : premier appel simple au LLM (sans mémoire), mesure du coût en tokens, paramétrage par `PromptTemplate`, calcul de similarité par embeddings (modèle intégré puis `gemini-embedding-001`), puis mise en place du RAG sur un fichier texte (`infos.txt`) et sur un support PDF (`ml.pdf`) avec mémoire de conversation.
- **Enchaînement d'outils (Test 7)** : pour une question météo donnée par nom de ville, le LLM orchestre lui-même deux outils Java (`getCoordonnees` puis `isPluiePrevue` via Open-Meteo), en 3 requêtes (1 548 tokens au total) avant de formuler la recommandation finale.

## Sommaire

1. [Vue d'ensemble](#vue-densemble)
2. [Prérequis et lancement](#prérequis-et-lancement)
3. [Structure du projet](#structure-du-projet)
4. [Description des tests](#description-des-tests)
5. [Utilisation d'outils : détails](#utilisation-doutils--détails)
6. [Logging](#logging)
7. [Observations et limites](#observations-et-limites)

## Prérequis et lancement

- JDK 25 et Maven.
- Une clé d'API Gemini, lue avec `System.getenv(...)` dans les classes. La clé n'est jamais écrite dans le dépôt ; définissez la variable d'environnement utilisée par le code avant de lancer un test.
- Compilation : `mvn compile`.
- Lancement d'un test : exécuter la méthode `main` de la classe voulue depuis l'IDE (IntelliJ), ou avec Maven, par exemple `mvn exec:java -Dexec.mainClass=ma.emsi.abidi.tp2tests.Test2Couts` (le plugin exec doit être disponible).
- Le Test 4 utilise un modèle d'embeddings intégré dont la dépendance est **en commentaire** dans `pom.xml` pour éviter un conflit avec `easy-rag` (Test 5 et suivants). Pour relancer le Test 4 avec ce modèle, décommenter cette dépendance et commenter `langchain4j-easy-rag`.

## Structure du projet

```text
.
├── pom.xml
├── docs/schema.png           # schéma d'architecture du projet
├── infos.txt                 # document utilisé par le RAG 1 (Test 5)
├── ml.pdf                    # support de cours utilisé par le RAG 2 (Test 6)
└── src/main/
    ├── resources/logback.xml # configuration du logging
    └── java/ma/emsi/abidi/tp2tests/
        ├── Test1.java, Test1Heure.java, Test1Nom.java
        ├── Test2Couts.java
        ├── Test3Traducteur.java
        ├── Test4Embeddings.java
        ├── Test5SansRag.java, Test5Rag1.java
        ├── Test6Rag2.java
        ├── Test7SansOutil.java, Test7Outils.java
        ├── AssistantMeteo.java       # interface du service IA avec outils
        └── outil/meteo/
            ├── MeteoTool.java        # outils : isPluiePrevue et getCoordonnees
            └── TestMeteo.java        # test direct de l'API météo, sans LLM
```

## Description des tests

| Test | Classe(s) | Objectif | Ce qu'on observe |
|---|---|---|---|
| 1 | `Test1`, `Test1Heure`, `Test1Nom` | Premier appel au LLM avec `GoogleGenAiChatModel` | Le LLM ne connaît pas l'heure, et sans mémoire il ne se souvient pas du nom donné dans le message précédent (API sans état). |
| 2 | `Test2Couts` | Nombre de tokens et coût d'une requête | Pour une requête de 8 tokens en entrée et 9 en sortie, avec 0,30 $ et 2,50 $ par million de tokens : 0,0000249 $ par requête, soit environ 40 160 requêtes pour 1 $. |
| 3 | `Test3Traducteur` | `PromptTemplate` et `Prompt` à une puis deux variables (langue et texte) | Traducteur paramétrable. |
| 4 | `Test4Embeddings` | Similarité cosinus entre 7 couples de phrases, avec un modèle intégré (BGE small, anglais) puis avec `gemini-embedding-001` | Voir ci-dessous. |
| 5 | `Test5SansRag`, `Test5Rag1` | RAG sur `infos.txt` avec `easy-rag` | Sans RAG, le LLM ne connaît pas le chat de Pierre. Avec RAG, il répond d'après le fichier. Avec « Marseille » comme capitale dans `infos.txt`, il suit le document. |
| 6 | `Test6Rag2` | RAG sur un PDF (`ml.pdf`) avec mémoire de conversation | Les réponses s'appuient sur les passages retrouvés. Une question hors sujet (un boxeur professionnel) est refusée correctement, sans hallucination. |
| 7 | `Test7SansOutil`, `Test7Outils`, `TestMeteo` | Outils (function calling) : météo et géolocalisation | Voir la section suivante. |

### Test 4 : couples de phrases

1. « Le chat dort sur le canapé. » / « Un chat fait la sieste sur le sofa. » (sens proche)
2. « Il fait très chaud aujourd'hui. » / « Il fait très froid aujourd'hui. » (sens opposé, même thème)
3. « J'adore programmer en Java. » / « La tour Eiffel se trouve à Paris. » (sujets éloignés)
4. « Comment réinitialiser mon mot de passe ? » / « J'ai oublié mon mot de passe, que faire ? » (sens proche)
5. « Le pare-feu bloque les connexions entrantes. » / « Un firewall filtre le trafic réseau entrant. » (sens proche)
6. « Le Maroc a gagné le match hier soir. » / « La recette de la pizza demande de la mozzarella. » (sujets éloignés)
7. « Hello, how are you? » / « Bonjour, comment allez-vous ? » (même sens, deux langues)

Points à observer : les couples proches (1, 4, 5) doivent avoir une similarité supérieure aux couples éloignés (3, 6) ; le couple 2 obtient une valeur élevée car les embeddings capturent le thème (la météo) plus que la polarité ; le couple 7 distingue un modèle entraîné sur l'anglais d'un modèle multilingue ; le modèle intégré donne souvent des scores élevés pour tout, ce qui réduit l'écart entre phrases proches et éloignées. Les valeurs chiffrées sont affichées par le programme à l'exécution.

## Utilisation d'outils : détails

### Outils de `MeteoTool`

| Méthode | Rôle | API utilisée |
|---|---|---|
| `isPluiePrevue(latitude, longitude, nbJoursDebut, nbJours)` | Retourne `true` si la probabilité de pluie dépasse le seuil de 25 % pendant la période demandée. | [Open-Meteo Forecast](https://open-meteo.com/en/docs) |
| `getCoordonnees(ville)` | Retourne `[latitude, longitude]` d'une ville (première correspondance de l'API). | [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api) |

Les deux méthodes sont annotées `@Tool` (description lue par le LLM) et leurs paramètres `@P`. `Test7Outils` crée un `AssistantMeteo` avec `AiServices` et `.tools(new MeteoTool())`, avec une `MessageWindowChatMemory` de 20 messages. Le LLM décide seul quand appeler les outils et dans quel ordre.

### Résultats observés

- **Sans outil** : le LLM conseille un parapluie pour Paris sans aucune donnée météo, en supposant une « période de transition » (simple supposition).
- **Avec `isPluiePrevue` seule** : avec latitude et longitude de Paris, l'outil est appelé (prévisions de pluie `[45, 43, 30]`) et le parapluie est conseillé. À la question « je ne pars que demain », le LLM annonce un séjour de 2 jours alors que l'utilisateur n'a rien précisé : il choisit lui-même les arguments de l'outil.
- **`TestMeteo` (Rabat)** : trois appels qui retournent `false`, cohérent avec la réponse de l'API (0 % de pluie).
- **Zzyzx sans géolocalisation** : le LLM demande la latitude et la longitude.
- **Avec les deux outils** : le LLM enchaîne `getCoordonnees` puis `isPluiePrevue`. Paris, par son nom : prévisions `[35, 35, 15]`, parapluie conseillé. Zzyzx (Californie) : prévisions `[94, 2, 59]`, parapluie conseillé. « Demain » : le LLM réutilise les coordonnées déjà en mémoire sans refaire le géocodage.
- **Question hors météo** (pare-feu) : réponse directe, sans appel d'outil.

### Échange avec les deux outils (une seule question)

Question : « J'ai prévu d'aller aujourd'hui à la ville de LOS ANGOLES pour un séjour de 3 jours. Est-ce que tu me conseilles de mettre un parapluie dans ma valise ? »

| # | Émetteur | Type | Contenu nouveau | Tokens (entrée / sortie) |
|---|---|---|---|---|
| 1 | Application vers LLM | Requête | Question et description des deux outils (mode `AUTO`) | |
| 2 | LLM vers application | Réponse (`TOOL_EXECUTION`) | Demande d'appel de `getCoordonnees` avec `"Los Angeles"` (faute corrigée) | 420 / 20 |
| 3 | Application vers LLM | Requête | Résultat `[34.05223,-118.24368]` de `getCoordonnees` | |
| 4 | LLM vers application | Réponse (`TOOL_EXECUTION`) | Demande d'appel de `isPluiePrevue` (lat, lon, `nbJoursDebut=0`, `nbJours=3`) | 475 / 48 |
| 5 | Application vers LLM | Requête | Résultat `true` de `isPluiePrevue` | |
| 6 | LLM vers application | Réponse (`STOP`) | Texte final : de la pluie est attendue, prendre un parapluie | 539 / 46 |

Total : 3 requêtes, 1 434 tokens en entrée, 114 en sortie, soit 1 548 tokens pour une seule question, car chaque requête renvoie l'historique et la description des outils.

### Idée pour économiser des tokens

Un seul outil `isPluiePrevueVille(String ville, int nbJoursDebut, int nbJours)` ferait le géocodage et la météo en Java et ne renverrait que `true` ou `false` : un seul aller-retour au lieu de trois, une seule description d'outil, et le LLM n'aurait plus à manipuler latitude et longitude. Raccourcir les descriptions des outils aide aussi.

## Logging

- Implémentation : Logback (`src/main/resources/logback.xml`), logger `dev.langchain4j` au niveau `INFO`.
- Dans `Test7Outils`, `logRequests(true)` et `logResponses(true)` sur le modèle affichent les échanges avec le LLM au niveau `INFO`.
- Les clés d'API et secrets ne doivent jamais apparaître dans les logs ni dans le dépôt.

## Observations et limites

- **Mémoire de 20 messages** : avec des outils, chaque question consomme plusieurs messages (question, demandes d'outil, résultats, réponse). Après plusieurs questions, la fenêtre de mémoire supprime les plus anciens messages et peut produire une erreur Gemini `400 INVALID_ARGUMENT` (un appel d'outil sans message utilisateur avant lui). Relancer le programme pour chaque série de tests, ou augmenter la taille de la fenêtre.
- **Géocodage** : l'outil prend la première ville trouvée ; pour lever une ambiguïté, préciser le pays dans le nom de la ville.
- **Avertissement `ToolErrorHandlingNotice`** : LangChain4j recommande de définir explicitement les gestionnaires d'erreurs d'outils (`toolArgumentsErrorHandler` et `toolExecutionErrorHandler`) ; les valeurs par défaut sont conservées dans ce projet.
- **Nom de paramètre `arg0`** : le paramètre de `getCoordonnees` apparaît sous le nom `arg0` dans la description envoyée au LLM ; on peut le nommer avec `@P(value = ..., name = "ville")`.
- Les prévisions de pluie sont des probabilités maximales journalières ; le seuil de 25 % est une valeur arbitraire modifiable dans `MeteoTool`.
