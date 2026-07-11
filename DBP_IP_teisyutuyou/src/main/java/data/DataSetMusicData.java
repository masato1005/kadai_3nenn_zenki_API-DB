package data;

import com.opencsv.bean.CsvBindByName;

public class DataSetMusicData {
    @CsvBindByName
    private String track_id;
    @CsvBindByName
    private String artists; // 複数の場合、;で区切られる
    @CsvBindByName
    private String album_name;
    @CsvBindByName
    private String track_name; // 曲名
    @CsvBindByName
    private int popularity;
    @CsvBindByName
    private int duration_ms; // 曲の長さ
    @CsvBindByName
    private boolean explicit; // 不適切表現の量
    @CsvBindByName
    private double danceability;
    @CsvBindByName
    private double energy;
    @CsvBindByName
    private int key; // 音階
    @CsvBindByName
    private double loudness; // 音量
    @CsvBindByName
    private int mode; // 長調・短調
    @CsvBindByName
    private double speechiness; // 話し声の割合
    @CsvBindByName
    private double acousticness; // アコースティック度
    @CsvBindByName
    private double instrumentalness; // イントロ曲らしさ
    @CsvBindByName
    private double liveness; // ライブ感
    @CsvBindByName
    private double valence; // 明るさ
    @CsvBindByName
    private double tempo; // bpm
    @CsvBindByName
    private int time_signature; // 拍子
    @CsvBindByName
    private String track_genre; // ジャンル

    public static DataSetMusicData setDataFromCsv(String[] data) {
        DataSetMusicData musicData = new DataSetMusicData();
        musicData.track_id = data[0];
        musicData.artists = data[1];
        musicData.album_name = data[2];
        musicData.track_name = data[3];
        musicData.popularity = Integer.parseInt(data[4]);
        musicData.duration_ms = Integer.parseInt(data[5]);
        musicData.explicit = Boolean.parseBoolean(data[6]);
        musicData.danceability = Double.parseDouble(data[7]);
        musicData.energy = Double.parseDouble(data[8]);
        musicData.key = Integer.parseInt(data[9]);
        musicData.loudness = Double.parseDouble(data[10]);
        musicData.mode = Integer.parseInt(data[11]);
        musicData.speechiness = Double.parseDouble(data[12]);
        musicData.acousticness = Double.parseDouble(data[13]);
        musicData.instrumentalness = Double.parseDouble(data[14]);
        musicData.liveness = Double.parseDouble(data[15]);
        musicData.valence = Double.parseDouble(data[16]);
        musicData.tempo = Double.parseDouble(data[17]);
        musicData.time_signature = Integer.parseInt(data[18]);
        musicData.track_genre = data[19];

        return musicData;
    }

    public String getTrack_id() {
        return track_id;
    }

    public void setTrack_id(String track_id) {
        this.track_id = track_id;
    }

    public String getArtists() {
        return artists;
    }

    public void setArtists(String artists) {
        this.artists = artists;
    }

    public String getAlbum_name() {
        return album_name;
    }

    public void setAlbum_name(String album_name) {
        this.album_name = album_name;
    }

    public String getTrack_name() {
        return track_name;
    }

    public void setTrack_name(String track_name) {
        this.track_name = track_name;
    }

    public int getPopularity() {
        return popularity;
    }

    public void setPopularity(int popularity) {
        this.popularity = popularity;
    }

    public int getDuration_ms() {
        return duration_ms;
    }

    public void setDuration_ms(int duration_ms) {
        this.duration_ms = duration_ms;
    }

    public boolean isExplicit() {
        return explicit;
    }

    public void setExplicit(boolean explicit) {
        this.explicit = explicit;
    }

    public double getDanceability() {
        return danceability;
    }

    public void setDanceability(double danceability) {
        this.danceability = danceability;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        this.energy = energy;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public double getLoudness() {
        return loudness;
    }

    public void setLoudness(double loudness) {
        this.loudness = loudness;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public double getSpeechiness() {
        return speechiness;
    }

    public void setSpeechiness(double speechiness) {
        this.speechiness = speechiness;
    }

    public double getAcousticness() {
        return acousticness;
    }

    public void setAcousticness(double acousticness) {
        this.acousticness = acousticness;
    }

    public double getInstrumentalness() {
        return instrumentalness;
    }

    public void setInstrumentalness(double instrumentalness) {
        this.instrumentalness = instrumentalness;
    }

    public double getLiveness() {
        return liveness;
    }

    public void setLiveness(double liveness) {
        this.liveness = liveness;
    }

    public double getValence() {
        return valence;
    }

    public void setValence(double valence) {
        this.valence = valence;
    }

    public double getTempo() {
        return tempo;
    }

    public void setTempo(double tempo) {
        this.tempo = tempo;
    }

    public int getTime_signature() {
        return time_signature;
    }

    public void setTime_signature(int time_signature) {
        this.time_signature = time_signature;
    }

    public String getTrack_genre() {
        return track_genre;
    }

    public void setTrack_genre(String track_genre) {
        this.track_genre = track_genre;
    }

}
