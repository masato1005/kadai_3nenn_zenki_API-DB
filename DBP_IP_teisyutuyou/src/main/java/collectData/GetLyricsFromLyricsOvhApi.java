package collectData;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import HTTP.ApiHttpRequest;
import data.MusicData;
import db.SqlManager;

@SuppressWarnings({ "CallToPrintStackTrace" })
public class GetLyricsFromLyricsOvhApi {
    private final String url = "https://api.lyrics.ovh/v1/";
    final int ACCESS_RESTRICTIONS = 100;
    final private SqlManager sqlManager;
    private List<MusicData> musicDatas;
    private boolean shouldStopSearch;

    public GetLyricsFromLyricsOvhApi(SqlManager sqlManager) {
        this.sqlManager = sqlManager;
    }

    public String search(String artist, String title) {
        String searchUrl = url + setPathText(artist) + "/" + setPathText(title);

        ApiHttpRequest apiHttpRequest = new ApiHttpRequest(searchUrl);
        String response = apiHttpRequest.sendRequest();
        return response;
    }

    private String setPathText(String text) {
        if (text == null) {
            text = "";
        }
        return URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String extractionLyricsFromJson(String json) {
        if (json == null || json.isBlank()) {
            shouldStopSearch = true;
            return null;
        }

        JsonObject jsonObject;
        try {
            jsonObject = JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonSyntaxException | IllegalStateException e) {
            System.out.println("Lyrics.ovh API returned malformed JSON.");
            e.printStackTrace();
            shouldStopSearch = true;
            return null;
        }

        JsonElement lyricsElement = jsonObject.get("lyrics");
        if (lyricsElement == null || lyricsElement.isJsonNull()) {
            return null;
        }

        String lyrics = lyricsElement.getAsString();
        if (lyrics == null || lyrics.isBlank()) {
            return null;
        }

        return lyrics.trim();
    }

    private void getNotFoundLyricsMusicData(int limit, String lastTrackId) {
        musicDatas = sqlManager.addAllByNotFoundLyricsAfterSelectBatch(limit, lastTrackId);
    }

    public boolean searchLyrics() {
        String response;
        String lyrics;
        String lastTrackId = "";
        shouldStopSearch = false;

        while (true) {
            getNotFoundLyricsMusicData(ACCESS_RESTRICTIONS, lastTrackId);
            if (musicDatas == null || musicDatas.isEmpty()) {
                break;
            }

            int counter = 1;
            try {
                for (MusicData musicData : musicDatas) {
                    lastTrackId = musicData.getTrack_id();
                    System.out.println(musicData.getArtists() + " " + musicData.getTitle() + "(" + counter + "/"
                            + ACCESS_RESTRICTIONS + ")");
                    counter++;

                    response = search(musicData.getArtists(), musicData.getTitle());
                    lyrics = extractionLyricsFromJson(response);
                    if (shouldStopSearch) {
                        break;
                    }

                    if (lyrics == null) {
                        System.out.println("APIから歌詞を取得できませんでした");
                        sqlManager.addLyricsByIdUpdateBatch("USELESS", musicData.getTrack_id());
                    }
                    if (lyrics != null) {
                        sqlManager.addLyricsByIdUpdateBatch(lyrics, musicData.getTrack_id());
                    }
                }
            } finally {
                sqlManager.doLyricsByIdUpdateBatch();
            }

            if (shouldStopSearch) {
                return false;
            }
        }

        return true;
    }
}
