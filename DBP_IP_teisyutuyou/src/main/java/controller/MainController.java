/*
https://www.spotify.com/account/apps/


*/

package controller;

import java.util.List;
import java.util.Scanner;

import collectData.CollectDataManager;
import collectData.GetMusicDataFromDataSet;
import data.UserEmotionAndGenre;
import db.SqlManager;
import gui.GuiManager;
import output.DvaluationScore;

@SuppressWarnings({ "CallToPrintStackTrace" })
public class MainController {
    final private SqlManager sqlManager;
    final private GetMusicDataFromDataSet getMusicDataFromDataSet;
    final private GuiManager guiManager;
    final private CollectDataManager collectDataManager;
    private final DvaluationScore dvaluationScore;

    public MainController() {
        sqlManager = new SqlManager();
        getMusicDataFromDataSet = new GetMusicDataFromDataSet(sqlManager);
        guiManager = new GuiManager(this);
        collectDataManager = new CollectDataManager(sqlManager);
        dvaluationScore = new DvaluationScore(this,sqlManager);
    }

    public void run() {
        sqlManager.connect();
        guiManager.createInputUserEmotion();
    }

    public boolean setDataToDB() {
        getMusicDataFromDataSet.readFile();
        getMusicDataFromDataSet.readDataSet();
        return true;
    }

    public boolean choiceAdmin() {
        try (Scanner scanner = new Scanner(System.in)) {
            if (scanner.nextLine().equals("a")) {
                scanner.close();
                return true;
            }
        }
        return false;
    }

    public void wakeupChoiceSettingOption() {
        guiManager.wakeupChoiceSettingOption();
    }

    public boolean notionChoicedSetting() {
        return collectDataManager.searchLyrics();
    }

    public boolean searchLyricsFromLyricsOvh() {
        return collectDataManager.searchLyricsFromLyricsOvh();
    }

    public boolean collectMusicDataFromApi() {
        return collectDataManager.collectMusicDataFromApi();
    }

    public boolean LyricsSentimentAnalysis() {
        return collectDataManager.LyricsSentimentAnalysis();
    }

    public boolean deleteNotFoundLyrics(String lyrics) {
        return sqlManager.deleteNotFoundLyrics(lyrics);
    }

    public static void main(String[] args) {
        MainController main = new MainController();
        main.run();
        if (main.choiceAdmin()) {
            main.wakeupChoiceSettingOption();
        }
    }

    public void sendUserInput(UserEmotionAndGenre userEmotionAndGenre) {
        dvaluationScore.sendUserInput(userEmotionAndGenre);
    }

    public String sendUserInputToGemini(UserEmotionAndGenre userEmotionAndGenre) {
        return collectDataManager.sendUserInputToGemini(userEmotionAndGenre);
    }

    public void choiceEmotionGui(List<String> genre) {
        guiManager.choiceEmotionGui(genre);
    }

    public void sendRuleBasedEmotion(String firstEmotion, String secondEmotion, String thirdEmotion) {
        dvaluationScore.sendRuleBasedEmotion(firstEmotion, secondEmotion, thirdEmotion);
    }

}
