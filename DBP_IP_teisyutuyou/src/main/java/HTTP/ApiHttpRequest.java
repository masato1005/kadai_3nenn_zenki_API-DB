package HTTP;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@SuppressWarnings("CallToPrintStackTrace")
public class ApiHttpRequest {
    private String url;

    public ApiHttpRequest(String url){
        this.url = url;
    }

    public String sendRequest(){

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            System.out.println("リクエストのレスポンスを取得できませんでした");
            e.printStackTrace();
            return null;
        }
    }

    public void setUrl(String url) {
        this.url = url;
    }
    
}
