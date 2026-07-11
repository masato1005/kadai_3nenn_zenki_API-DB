package output;

import java.util.List;
import java.util.Set;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import collectData.SpotifyUserPlaylistApi;
import controller.MainController;
import data.MusicData;
import data.UserEmotionAndGenre;
import db.SqlManager;

public class DvaluationScore {
    private static final Set<String> ALLOWED_EMOTIONS = Set.of(
            "happy",
            "sad",
            "angry",
            "relaxed",
            "energetic",
            "romantic",
            "hopeful",
            "lonely");

    private final MainController main;
    private final SqlManager sqlManager;
    private final SpotifyUserPlaylistApi spotifyUserPlaylistApi;

    public DvaluationScore(MainController main, SqlManager sqlManager) {
        this.main = main;
        this.sqlManager = sqlManager;
        spotifyUserPlaylistApi = new SpotifyUserPlaylistApi();
    }

    public void sendUserInput(UserEmotionAndGenre userEmotionAndGenre) {
        new Thread(() -> createRecommendationPlaylist(userEmotionAndGenre)).start();
    }

    public void sendRuleBasedEmotion(String firstEmotion, String secondEmotion, String thirdEmotion) {
        new Thread(() -> createRuleBasedPlaylist(firstEmotion, secondEmotion, thirdEmotion)).start();
    }

    private void createRecommendationPlaylist(UserEmotionAndGenre userEmotionAndGenre) {
        List<MusicData> musicDatas;
        try {
            userEmotionAndGenre.setEmotion_json(main.sendUserInputToGemini(userEmotionAndGenre));
            JsonObject emotionJson = JsonParser.parseString(userEmotionAndGenre.getEmotion_json()).getAsJsonObject();

            musicDatas = sqlManager.selectRecommendationMusic(
                    getEmotionValue(emotionJson, "happy"),
                    getEmotionValue(emotionJson, "sad"),
                    getEmotionValue(emotionJson, "angry"),
                    getEmotionValue(emotionJson, "relaxed"),
                    getEmotionValue(emotionJson, "energetic"),
                    getEmotionValue(emotionJson, "romantic"),
                    getEmotionValue(emotionJson, "hopeful"),
                    getEmotionValue(emotionJson, "lonely"));

            for (MusicData musicData : musicDatas) {
                System.out.println(musicData.getTitle() + " / " + musicData.getArtists());
            }

        } catch (Exception e) {
            System.out.println("Gemini API failed. Switch to rule-based selection.");
            SwingUtilities.invokeLater(() -> main.choiceEmotionGui(userEmotionAndGenre.getGenre()));
            return;
        }

        createPlayList(musicDatas);
    }

    private double getEmotionValue(JsonObject emotionJson, String emotionName) {
        if (emotionJson == null || !emotionJson.has(emotionName) || emotionJson.get(emotionName).isJsonNull()) {
            return 0.0;
        }
        return emotionJson.get(emotionName).getAsDouble();
    }

    private void createRuleBasedPlaylist(String firstEmotion, String secondEmotion, String thirdEmotion) {
        if (!isAllowedEmotion(firstEmotion) || !isAllowedEmotion(secondEmotion) || !isAllowedEmotion(thirdEmotion)) {
            showMessage("Invalid emotion was selected.");
            return;
        }

        List<MusicData> musicDatas = sqlManager.selectRuleBasedRecommendationMusic(
                firstEmotion,
                secondEmotion,
                thirdEmotion);

        for (MusicData musicData : musicDatas) {
            System.out.println(musicData.getTitle() + " / " + musicData.getArtists());
        }

        createPlayList(musicDatas);
    }

    private boolean isAllowedEmotion(String emotion) {
        return emotion != null && ALLOWED_EMOTIONS.contains(emotion);
    }

    private void createPlayList(List<MusicData> musicDatas) {
        if (musicDatas == null || musicDatas.isEmpty()) {
            showMessage("Recommendation result is empty.");
            return;
        }

        String playlistUrl;
        try {
            playlistUrl = spotifyUserPlaylistApi.createPlaylistForLoginUser(musicDatas);
        } catch (RuntimeException e) {
            e.printStackTrace();
            showMessage("Spotify playlist creation failed.");
            return;
        }

        if (playlistUrl == null || playlistUrl.isBlank()) {
            showMessage("Spotify playlist creation failed.");
            return;
        }

        showMessage("Spotify playlist created.\n" + playlistUrl);
    }

    private void showMessage(String message) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, message));
    }
}
