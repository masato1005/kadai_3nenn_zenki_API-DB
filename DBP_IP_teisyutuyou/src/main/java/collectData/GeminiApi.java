package collectData;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import data.MusicData;
import data.UserEmotionAndGenre;
import db.SqlManager;

@SuppressWarnings({ "CallToPrintStackTrace" })
public class GeminiApi {
    private final String API_KEY = System.getenv("GEMINI_API_KEY");
    private final String GENRE_TAGS_CSV_PATH = "src/main/resources/song_theme_tags.csv";
    private final SqlManager sqlManager;
    private final int SEARCH_NOT_ANALYZED_DATA_QUANTITY = 3;

    public GeminiApi(SqlManager sqlManager) {
        this.sqlManager = sqlManager;
    }

    public boolean LyricsSentimentAnalysis() {
        System.out.println("感情分析を行います");
        System.out.println("geminiAPIに接続...");

        List<String> genreTags = getGenreTagsFromCsv();
        String genreTagsText = String.join(", ", genreTags);

        List<MusicData> musicDatas = getNotAnalyzedMusicdata(SEARCH_NOT_ANALYZED_DATA_QUANTITY);
        int analyzeCounter = 1;
        for (MusicData musicData : musicDatas) {
            String prompt = """
                    次の歌詞を感情分析し、テーマジャンルも判定してください。
                    結果は必ずJSONのみで返してください。
                    Markdownや説明文は不要です。

                    genreは以下の候補タグから、歌詞に合うものを1から3個だけ選んでください。
                    候補に存在しないタグは絶対に作らないでください。

                    候補タグ:
                    %s

                    JSON形式:
                    {
                      "emotion": {
                        "happy": 0.0,
                        "sad": 0.0,
                        "angry": 0.0,
                        "relaxed": 0.0,
                        "energetic": 0.0,
                        "romantic": 0.0,
                        "hopeful": 0.0,
                        "lonely": 0.0
                      },
                      "genre": ["タグ1", "タグ2", "タグ3"],
                      "summary": "短い説明"
                    }

                    各感情スコアは0.0から1.0で返してください。
                    歌詞:
                    %s
                    """.formatted(genreTagsText, musicData.getLyrics());

            String response;
            try {
                response = sendRequest(prompt);
            } catch (RuntimeException e) {
                System.out.println("Gemini APIへのリクエストに失敗しました");
                e.printStackTrace();
                sqlManager.doEmotionAndGenreByIdUpdateBatch();
                return false;
            }

            if (response == null || response.isBlank()) {
                continue;
            }

            System.out.println(analyzeCounter + "/" + musicDatas.size());
            analyzeCounter++;
            if (!setAnalysisResultFromJson(response, musicData)) {
                continue;
            }
            
            sqlManager.addEmotionAndGenreByIdUpdateBatch(
                    musicData.getEmotion_json(),
                    musicData.getGenre(),
                    musicData.getTrack_id());
        }
        sqlManager.doEmotionAndGenreByIdUpdateBatch();

        return true;
    }

    private boolean setAnalysisResultFromJson(String json, MusicData musicData) {
        try {
            JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

            JsonElement emotionElement = jsonObject.get("emotion");
            if (emotionElement == null || emotionElement.isJsonNull()) {
                return false;
            }
            musicData.setEmotion_json(emotionElement.toString());

            JsonElement genreElement = jsonObject.get("genre");
            if (genreElement == null || genreElement.isJsonNull()) {
                musicData.setGenre("");
                return true;
            }

            if (genreElement.isJsonArray()) {
                JsonArray genreArray = genreElement.getAsJsonArray();
                List<String> genres = new ArrayList<>();
                for (JsonElement element : genreArray) {
                    genres.add(element.getAsString());
                }
                musicData.setGenre(String.join(",", genres));
            } else {
                musicData.setGenre(genreElement.getAsString());
            }

            return true;
        } catch (RuntimeException e) {
            System.out.println("JSONの解析に失敗しました");
            e.printStackTrace();
            return false;
        }
    }

    private List<String> getGenreTagsFromCsv() {
        Set<String> genreTags = new LinkedHashSet<>();

        try {
            List<String> lines = Files.readAllLines(Path.of(GENRE_TAGS_CSV_PATH), StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] columns = lines.get(i).split(",", -1);
                if (columns.length < 2) {
                    continue;
                }

                String tag = columns[1].trim();
                if (!tag.isBlank()) {
                    genreTags.add(tag);
                }
            }
        } catch (IOException e) {
            System.out.println("ジャンルタグCSVの読み込みに失敗しました");
            e.printStackTrace();
        }

        return new ArrayList<>(genreTags);
    }

    private String sendRequest(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("prompt must not be empty");
        }

        try (Client client = Client.builder().apiKey(API_KEY).build()) {
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-3.5-flash",
                    prompt,
                    null);

            return response.text();
        }
    }

    private List<MusicData> getNotAnalyzedMusicdata(int limit) {
        return sqlManager.addNotAnalyzedSelectBatch(limit);
    }

    public String sendUserInputToGemini(UserEmotionAndGenre userEmotionAndGenre) {
        if (userEmotionAndGenre == null || userEmotionAndGenre.getInput() == null
                || userEmotionAndGenre.getInput().isBlank()) {
            throw new IllegalArgumentException("User input is empty.");
        }

        String selectedGenresText = "";
        if (userEmotionAndGenre.getGenre() != null && !userEmotionAndGenre.getGenre().isEmpty()) {
            selectedGenresText = String.join(", ", userEmotionAndGenre.getGenre());
        }

        String prompt = """
                Analyze the user's current feeling from the following text.
                Use the selected genres as hints if they are provided.
                Return only valid JSON. Do not return Markdown or explanations.

                JSON format:
                {
                  "emotion": {
                    "happy": 0.0,
                    "sad": 0.0,
                    "angry": 0.0,
                    "relaxed": 0.0,
                    "energetic": 0.0,
                    "romantic": 0.0,
                    "hopeful": 0.0,
                    "lonely": 0.0
                  },
                  "genre": ["tag1", "tag2", "tag3"],
                  "summary": "short summary"
                }

                Each emotion score must be from 0.0 to 1.0.
                If selected genres are provided, choose genre values from them as much as possible.

                Selected genres:
                %s

                User input:
                %s
                """.formatted(selectedGenresText, userEmotionAndGenre.getInput());

        String response = sendRequest(prompt);

        if (response == null || response.isBlank()) {
            throw new IllegalStateException("Gemini API response is empty.");
        }

        return setUserInputAnalysisResultFromJson(response, userEmotionAndGenre);
    }

    private String setUserInputAnalysisResultFromJson(String json, UserEmotionAndGenre userEmotionAndGenre) {
        try {
            JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

            JsonElement emotionElement = jsonObject.get("emotion");
            if (emotionElement == null || emotionElement.isJsonNull()) {
                throw new IllegalArgumentException("Gemini API response does not contain emotion.");
            }
            String emotionJson = emotionElement.toString();
            userEmotionAndGenre.setEmotion_json(emotionJson);

            JsonElement genreElement = jsonObject.get("genre");
            if (genreElement == null || genreElement.isJsonNull()) {
                userEmotionAndGenre.setGenre(new ArrayList<>());
                return emotionJson;
            }

            List<String> genres = new ArrayList<>();
            if (genreElement.isJsonArray()) {
                JsonArray genreArray = genreElement.getAsJsonArray();
                for (JsonElement element : genreArray) {
                    genres.add(element.getAsString());
                }
            } else {
                genres.add(genreElement.getAsString());
            }
            userEmotionAndGenre.setGenre(genres);
            System.out.println(emotionJson);
            return emotionJson;
        } catch (RuntimeException e) {
            System.out.println("Failed to parse user input analysis JSON.");
            throw e;
        }
    }
}
