package gui;

import java.util.List;

import controller.MainController;
import data.UserEmotionAndGenre;


@SuppressWarnings("ResultOfObjectAllocationIgnored")
public class GuiManager {
    final private MainController main;

    public GuiManager(MainController main){
        this.main = main;
    }

    public void wakeupChoiceSettingOption() {
        new ChoiceSettingOption(this);
    }

    public boolean notionChoicedSetting(){
        return main.notionChoicedSetting();
    }

    public boolean searchLyricsFromLyricsOvh() {
        return main.searchLyricsFromLyricsOvh();
    }

    public boolean collectMusicDataFromApi(){
        return main.collectMusicDataFromApi();
    }

    public boolean setDataToDB(){
        return main.setDataToDB();
    }

    public boolean LyricsSentimentAnalysis(){
        return main.LyricsSentimentAnalysis();
    }

    boolean deleteNotFoundLyrics(String lyrics) {
        return main.deleteNotFoundLyrics(lyrics);
    }

    public void createInputUserEmotion() {
        new InputUserEmotion(this);
    }

    public void sendUserInput(UserEmotionAndGenre userEmotionAndGenre) {
        main.sendUserInput(userEmotionAndGenre);
    }

    public void choiceEmotionGui(List<String> genre) {
        new ChoiceEmotionGui(this);
    }

    public void sendRuleBasedEmotion(String firstEmotion, String secondEmotion, String thirdEmotion) {
        main.sendRuleBasedEmotion(firstEmotion, secondEmotion, thirdEmotion);
    }
}
