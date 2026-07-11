package collectData;

import data.UserEmotionAndGenre;
import db.SqlManager;

public class CollectDataManager {
    final private GetMusicDataFromApi getMusicDataFromApi;
    final private GetLyricsFromLRCLIB_API getLyricsFromLRCLIB_API;
    final private GetLyricsFromLyricsOvhApi getLyricsFromLyricsOvhApi;
    @SuppressWarnings("unused")
    final private GetMusicDataFromDataSet getMusicDataFromDataSet;
    final private GeminiApi geminiApi;

    public CollectDataManager(SqlManager sqlManager) {
        getMusicDataFromApi = new GetMusicDataFromApi(sqlManager);
        getLyricsFromLRCLIB_API = new GetLyricsFromLRCLIB_API(sqlManager);
        getLyricsFromLyricsOvhApi = new GetLyricsFromLyricsOvhApi(sqlManager);
        getMusicDataFromDataSet = new GetMusicDataFromDataSet(sqlManager);
        geminiApi = new GeminiApi(sqlManager);
    }

    public boolean searchLyrics(){
        return getLyricsFromLRCLIB_API.searchLyrics();
    }

    public boolean searchLyricsFromLyricsOvh() {
        return getLyricsFromLyricsOvhApi.searchLyrics();
    }

    public boolean collectMusicDataFromApi() {
        getMusicDataFromApi.collectJapaneseTracks();
        return true;
    }

    public boolean LyricsSentimentAnalysis() {
        return geminiApi.LyricsSentimentAnalysis();
    }

    public String sendUserInputToGemini(UserEmotionAndGenre userEmotionAndGenre) {
        return geminiApi.sendUserInputToGemini(userEmotionAndGenre);
    }
}
