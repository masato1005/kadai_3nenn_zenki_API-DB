package data;

public class MusicData {
    private String track_id;
    private String title;
    private String artists;
    private String lyrics;
    private double bpm;
    private int popularity;
    private String emotion_json;
    private String genre;
    private double energy;
    private double valence;

    public static MusicData setDataFromDataSetMusicData(DataSetMusicData dataSetMusicDsts) {
        MusicData musicdata = new MusicData();
        musicdata.track_id = dataSetMusicDsts.getTrack_id();
        musicdata.title = dataSetMusicDsts.getTrack_name();
        musicdata.artists = dataSetMusicDsts.getArtists();
        musicdata.bpm = dataSetMusicDsts.getTempo();
        musicdata.popularity = dataSetMusicDsts.getPopularity();
        musicdata.energy = dataSetMusicDsts.getEnergy();
        musicdata.valence = dataSetMusicDsts.getValence();

        return musicdata;
    }

    public String getTrack_id() {
        return track_id;
    }

    public void setTrack_id(String track_id) {
        this.track_id = track_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtists() {
        return artists;
    }

    public void setArtists(String artists) {
        this.artists = artists;
    }

    public double getBpm() {
        return bpm;
    }

    public void setBpm(double bpm) {
        this.bpm = bpm;
    }

    public int getPopularity() {
        return popularity;
    }

    public void setPopularity(int popularity) {
        this.popularity = popularity;
    }

    public String getEmotion_json() {
        return emotion_json;
    }

    public void setEmotion_json(String emotion_json) {
        this.emotion_json = emotion_json;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        this.energy = energy;
    }

    public double getValence() {
        return valence;
    }

    public void setValence(double valence) {
        this.valence = valence;
    }
    
}
