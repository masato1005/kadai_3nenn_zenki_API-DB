package collectData;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import HTTP.ApiHttpRequest;
import data.MusicData;
import db.SqlManager;

@SuppressWarnings({ "CallToPrintStackTrace" })
public class GetLyricsFromLRCLIB_API {
    private final String url = "https://lrclib.net/api/search?";
    final int ACCESS_RESTRICTIONS = 100;
    final private SqlManager sqlManager;
    private List<MusicData> musicDatas;

    public GetLyricsFromLRCLIB_API(SqlManager sqlManager) {
        this.sqlManager = sqlManager;
    }

    public String search(String artist, String title) {
        String searchUrl;
        if (artist == null) {
            searchUrl = url + setTitleUrl(title);
        } else if (title == null) {
            searchUrl = url + setArtistUrl(artist);
        } else {
            searchUrl = url + setArtistUrl(artist) + "&" + setTitleUrl(title);
        }

        
        ApiHttpRequest apiHttpRequest = new ApiHttpRequest(searchUrl);
        String response = apiHttpRequest.sendRequest();
        return response;
    }

    private String setArtistUrl(String artist) {
        return "artist_name=" + URLEncoder.encode(artist, StandardCharsets.UTF_8);
    }

    private String setTitleUrl(String title) {
        return "track_name=" + URLEncoder.encode(title, StandardCharsets.UTF_8);
    }

    private String extractionLyricsFromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        JsonElement root;
        try {
            root = JsonParser.parseString(json);
        } catch (JsonSyntaxException e) {
            System.out.println("LRCLIB API returned malformed JSON.");
            e.printStackTrace();
            return null;
        }

        if (!root.isJsonArray()) {
            System.out.println("LRCLIB API returned non-array JSON.");
            return null;
        }

        JsonArray jsonArray = root.getAsJsonArray();
        if (jsonArray.isEmpty()) {
            System.out.println("APIから歌詞を取得できませんでした");
            return null;
        }

        for (int checkNullJsonCounter = 0; checkNullJsonCounter < jsonArray.size(); checkNullJsonCounter++) {
            JsonObject jsonOb = jsonArray.get(checkNullJsonCounter).getAsJsonObject();
            JsonElement lyricsElement = jsonOb.get("plainLyrics");

            if (lyricsElement == null || lyricsElement.isJsonNull()) {
                continue;
            }
            String lyrics = jsonOb.get("plainLyrics").getAsString();
            if (!lyrics.isBlank()) {
                return lyrics;
            }
        }

        return null;
    }

    private void getNullLyricsMusicData(int limit) {
        musicDatas = sqlManager.addAllByNullLyricsSelectBatch(limit);
    }

    public boolean searchLyrics() {
        String response;
        String lyrics;
        while(sqlManager.selectCountNullLyrics()>0){

        
        getNullLyricsMusicData(ACCESS_RESTRICTIONS);
        int counter=1;
        try {
            for (MusicData musicData : musicDatas) {
                System.out.println(musicData.getArtists() + " " + musicData.getTitle()+" "+(counter+"/"+ACCESS_RESTRICTIONS));
                counter++;

                response = search(musicData.getArtists(), musicData.getTitle());
                lyrics = extractionLyricsFromJson(response);

                if (lyrics == null) {
                    sqlManager.addLyricsByIdUpdateBatch("NOT FOUND", musicData.getTrack_id());
                }
                if (lyrics != null) {
                    sqlManager.addLyricsByIdUpdateBatch(lyrics, musicData.getTrack_id());
                }
            }
        } finally {
            sqlManager.doLyricsByIdUpdateBatch();
        }
    }
        return true;
    }
}