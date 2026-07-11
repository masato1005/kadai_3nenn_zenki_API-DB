package collectData;

import java.io.IOException;

import org.apache.hc.core5.http.ParseException;

import com.neovisionaries.i18n.CountryCode;

import data.MusicData;
import db.SqlManager;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;
import se.michaelthelin.spotify.requests.data.search.simplified.SearchTracksRequest;

@SuppressWarnings("CallToPrintStackTrace")
public class GetMusicDataFromApi {
    private final int SEARCH_LIMIT = 10;
    private final int MAX_OFFSET = 1000;
    private final int BATCH_SIZE = 100;
    private final int REQUEST_INTERVAL_MILLISECOND = 500;
    private final String[] JAPANESE_TRACK_SEARCH_QUERIES = {
            "genre:j-pop",
            "genre:j-rock",
            "genre:anime",
            "genre:j-dance",
            "genre:j-idol",
            "genre:j-pop year:2020-2026",
            "genre:j-pop year:2010-2019",
            "genre:j-pop year:2000-2009",
            "genre:j-pop year:1990-1999",
            "genre:j-rock year:2020-2026",
            "genre:j-rock year:2010-2019",
            "genre:j-rock year:2000-2009",
            "genre:anime year:2020-2026",
            "genre:anime year:2010-2019",
            "genre:anime year:2000-2009",
            "genre:j-dance year:2020-2026",
            "genre:j-dance year:2010-2019",
            "genre:j-idol year:2020-2026",
            "genre:j-idol year:2010-2019"
    };

    private SpotifyApi spotifyApi;
    private SqlManager sqlManager;

    public GetMusicDataFromApi() {
    }

    public GetMusicDataFromApi(SqlManager sqlManager) {
        this.sqlManager = sqlManager;
    }

    public void connect() {
        spotifyApi = new SpotifyApi.Builder()
                .setClientId(System.getenv("SPOTIFY_CLIENT_ID"))
                .setClientSecret(System.getenv("SPOTIFY_CLIENT_SECRET"))
                .build();

        ClientCredentialsRequest request = spotifyApi.clientCredentials().build();

        try {
            ClientCredentials credentials = request.execute();
            spotifyApi.setAccessToken(
                    credentials.getAccessToken());
        } catch (IOException | ParseException | SpotifyWebApiException e) {
            e.printStackTrace();
        }
    }

    public int collectJapaneseTracks() {
        return collectJapaneseTracks(100);
    }

    public int collectJapaneseTracks(int addLimit) {
        if (sqlManager == null) {
            System.out.println("SqlManagerが設定されていません");
            return 0;
        }

        System.out.println("APIで曲を検索");

        if (spotifyApi == null) {
            connect();
        }

        int addCounter = 0;
        int insertedCounter = 0;
        for (String query : JAPANESE_TRACK_SEARCH_QUERIES) {
            for (int offset = 0; offset < MAX_OFFSET && addCounter < addLimit; offset += SEARCH_LIMIT) {
                try {
                    SearchTracksRequest request = spotifyApi.searchTracks(query)
                            .market(CountryCode.JP)
                            .limit(SEARCH_LIMIT)
                            .offset(offset)
                            .build();
                    Paging<Track> tracks = request.execute();

                    if (tracks.getItems().length == 0) {
                        break;
                    }

                    for (Track track : tracks.getItems()) {
                        if (addCounter >= addLimit) {
                            break;
                        }
                        sqlManager.addMusicDataInsertBatch(setMusicDataFromTrack(track));
                        addCounter++;

                        if (addCounter % BATCH_SIZE == 0) {
                            insertedCounter += sqlManager.doInsertBatch();
                        }
                    }

                    waitRequestInterval();
                } catch (IOException | ParseException | SpotifyWebApiException e) {
                    e.printStackTrace();
                    insertedCounter += sqlManager.doInsertBatch();
                    System.out.println(insertedCounter + "件追加しました");
                    return insertedCounter;
                }
            }
        }

        insertedCounter += sqlManager.doInsertBatch();
        System.out.println(insertedCounter + "件追加しました");
        return insertedCounter;
    }

    private MusicData setMusicDataFromTrack(Track track) {
        MusicData musicData = new MusicData();
        musicData.setTrack_id(track.getId());
        musicData.setTitle(track.getName());
        musicData.setArtists(setArtistsText(track.getArtists()));
        if (track.getPopularity() == null) {
            musicData.setPopularity(0);
        } else {
            musicData.setPopularity(track.getPopularity());
        }

        return musicData;
    }

    private String setArtistsText(ArtistSimplified[] artists) {
        StringBuilder artistsText = new StringBuilder();

        for (int i = 0; i < artists.length; i++) {
            if (i > 0) {
                artistsText.append(",");
            }
            artistsText.append(artists[i].getName());
        }

        return artistsText.toString();
    }

    private void waitRequestInterval() {
        try {
            Thread.sleep(REQUEST_INTERVAL_MILLISECOND);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void searchMusic() {
        SearchTracksRequest request = spotifyApi.searchTracks("YOASOBI")
                .limit(50)
                .build();
        try {
            Paging<Track> tracks = request.execute();

            for (Track track : tracks.getItems()) {
                System.out.println(track.getName());
                System.out.println(track.getId());
                System.out.println(track.getPopularity());
            }
        } catch (IOException | ParseException | SpotifyWebApiException e) {
            e.printStackTrace();
        }
    }
}
