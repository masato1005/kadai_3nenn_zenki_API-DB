package collectData;

import java.awt.Desktop;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;

import data.MusicData;

@SuppressWarnings("CallToPrintStackTrace")
public class SpotifyUserPlaylistApi {
    private final String CLIENT_ID = System.getenv("SPOTIFY_CLIENT_ID");
    private final String CLIENT_SECRET = System.getenv("SPOTIFY_CLIENT_SECRET");
    private final String REDIRECT_URI = "http://127.0.0.1:8888/callback";
    private final String SCOPE = "playlist-modify-public playlist-modify-private";
    private final int CALLBACK_PORT = 8888;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public static void main(String[] args) {
        List<MusicData> musicDatas = new ArrayList<>();
        for (String trackId : args) {
            MusicData musicData = new MusicData();
            musicData.setTrack_id(trackId);
            musicDatas.add(musicData);
        }

        SpotifyUserPlaylistApi api = new SpotifyUserPlaylistApi();
        String playlistUrl = api.createPlaylistForLoginUser(musicDatas);

        if (playlistUrl == null) {
            System.out.println("プレイリストの作成に失敗しました。");
            return;
        }

        System.out.println("プレイリストを作成しました。");
        System.out.println(playlistUrl);
    }

    public String createPlaylistForLoginUser(List<MusicData> musicDatas) {
        try {
            String code = requestAuthorizationCode();
            String accessToken = exchangeCodeForAccessToken(code);
            String playlistUrl = createPlaylist(accessToken, "Emotion Recommendation Playlist",
                    "Created from emotion recommendation.");
            String playlistId = getPlaylistIdFromUrl(playlistUrl);
            addTracksToPlaylist(accessToken, playlistId, musicDatas);
            return playlistUrl;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String requestAuthorizationCode() throws IOException, InterruptedException {
        CompletableFuture<String> codeFuture = new CompletableFuture<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(CALLBACK_PORT), 0);

        server.createContext("/callback", exchange -> {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String code = params.get("code");
            String error = params.get("error");

            String responseText;
            if (code != null && !code.isBlank()) {
                codeFuture.complete(code);
                responseText = createCallbackHtml(
                        "Spotify authorization completed",
                        "The playlist creation process is continuing in the app. You can close this window.");
            } else {
                codeFuture.completeExceptionally(new IllegalStateException("Spotify authorization failed: " + error));
                responseText = createCallbackHtml(
                        "Spotify authorization failed",
                        "Please return to the app and try again.");
            }

            byte[] responseBytes = responseText.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        server.createContext("/favicon.ico", exchange -> {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        server.start();
        try {
            openAuthorizationPage();
            return codeFuture.join();
        } finally {
            server.stop(0);
        }
    }

    public void openAuthorizationPage() throws IOException {
        String authorizationUrl = "https://accounts.spotify.com/authorize"
                + "?client_id=" + urlEncode(CLIENT_ID)
                + "&response_type=code"
                + "&redirect_uri=" + urlEncode(REDIRECT_URI)
                + "&scope=" + urlEncode(SCOPE);

        Desktop.getDesktop().browse(URI.create(authorizationUrl));
    }

    public String exchangeCodeForAccessToken(String code) throws IOException, InterruptedException {
        String body = "grant_type=authorization_code"
                + "&code=" + urlEncode(code)
                + "&redirect_uri=" + urlEncode(REDIRECT_URI);

        String basicToken = Base64.getEncoder()
                .encodeToString((CLIENT_ID + ":" + CLIENT_SECRET).getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://accounts.spotify.com/api/token"))
                .header("Authorization", "Basic " + basicToken)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        String responseBody = sendRequest(request);
        JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();
        return jsonObject.get("access_token").getAsString();
    }

    public String createPlaylist(String accessToken, String playlistName, String description)
            throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("name", playlistName);
        body.addProperty("description", description);
        body.addProperty("public", false);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.spotify.com/v1/me/playlists"))
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        String responseBody = sendRequest(request);
        JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();
        return jsonObject.getAsJsonObject("external_urls").get("spotify").getAsString();
    }

    public void addTracksToPlaylist(String accessToken, String playlistId, List<MusicData> musicDatas)
            throws IOException, InterruptedException {
        List<String> trackUris = new ArrayList<>();
        for (MusicData musicData : musicDatas) {
            if (musicData.getTrack_id() == null || musicData.getTrack_id().isBlank()) {
                continue;
            }
            trackUris.add("spotify:track:" + musicData.getTrack_id());
        }

        if (trackUris.isEmpty()) {
            return;
        }

        for (int i = 0; i < trackUris.size(); i += 100) {
            int end = Math.min(i + 100, trackUris.size());
            JsonObject body = new JsonObject();
            JsonArray uris = new JsonArray();
            for (String uri : trackUris.subList(i, end)) {
                uris.add(uri);
            }
            body.add("uris", uris);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.spotify.com/v1/playlists/" + playlistId + "/items"))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();

            sendRequest(request);
        }
    }

    private String sendRequest(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Spotify API request failed. status=" + response.statusCode()
                    + ", body=" + response.body());
        }
        return response.body();
    }

    private String getPlaylistIdFromUrl(String playlistUrl) {
        String marker = "/playlist/";
        int start = playlistUrl.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Playlist URL does not contain playlist id: " + playlistUrl);
        }
        String playlistId = playlistUrl.substring(start + marker.length());
        int queryStart = playlistId.indexOf("?");
        if (queryStart >= 0) {
            return playlistId.substring(0, queryStart);
        }
        return playlistId;
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isBlank()) {
            return params;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
        return params;
    }

    private String createCallbackHtml(String title, String message) {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>%s</title>
                    <style>
                        body {
                            margin: 0;
                            min-height: 100vh;
                            display: grid;
                            place-items: center;
                            font-family: Arial, sans-serif;
                            background: #121212;
                            color: #f5f5f5;
                        }
                        main {
                            max-width: 520px;
                            padding: 32px;
                            text-align: center;
                        }
                        h1 {
                            margin: 0 0 16px;
                            font-size: 28px;
                        }
                        p {
                            margin: 0;
                            line-height: 1.7;
                            color: #cfcfcf;
                        }
                    </style>
                </head>
                <body>
                    <main>
                        <h1>%s</h1>
                        <p>%s</p>
                    </main>
                </body>
                </html>
                """.formatted(escapeHtml(title), escapeHtml(title), escapeHtml(message));
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
