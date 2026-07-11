package data;

import java.util.List;

public class UserEmotionAndGenre {

    private String input;
    private String emotion_json;
    private List<String> genre;
    
    public String getEmotion_json() {
        return emotion_json;
    }

    
    public void setEmotion_json(String emotion_json) {
        this.emotion_json = emotion_json;
    }
    public List<String> getGenre() {
        return genre;
    }
    public void setGenre(List<String> genre) {
        this.genre = genre;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    
}
