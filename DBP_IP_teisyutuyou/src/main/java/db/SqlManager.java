package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import data.MusicData;

@SuppressWarnings("CallToPrintStackTrace")
public class SqlManager {
    private final String driverClassName = "org.postgresql.Driver";
    private final String url = System.getenv().getOrDefault(
            "DB_URL", "jdbc:postgresql://localhost/finalkadai");
    private final String user = System.getenv("DB_USER");
    private final String password = System.getenv("DB_PASSWORD");

    private Connection connection;
    private InsertSql insertSql;
    private UpdateSql updateSql;
    private DeleteSql deleteSql;
    private SelectSql selectSql;

    public void connect() {
        try {
            Class.forName(driverClassName);
            connection = DriverManager.getConnection(url, user, password);
            connection.setAutoCommit(false);
            System.out.println("データベースへ接続しました");

            insertSql = new InsertSql(connection, this);
            updateSql = new UpdateSql(connection, this);
            deleteSql = new DeleteSql(connection, this);
            selectSql = new SelectSql(connection, this);
            System.out.println("SQLは正しく設定できました");

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("データベースへの接続に失敗しました");
            e.printStackTrace();
        }
    }

    public void commit() {
        try {
            connection.commit();
            System.out.println("コミットしました");
        } catch (SQLException e) {
            System.out.println("コミットに失敗しました");
            printSQLException(e);
        }

    }

    public void rollback() {
        try {
            connection.rollback();
            System.out.println("ロールバックしました");
        } catch (SQLException e) {
            System.out.println("ロールバックに失敗しました");
            printSQLException(e);
        }
    }

    public void printSQLException(SQLException e) {
        SQLException current = e;
        while (current != null) {
            current.printStackTrace();
            current = current.getNextException();
        }
    }

    public void addMusicDataInsertBatch(MusicData musicData) {
        insertSql.addMusicDataBatch(musicData);
    }

    public List<MusicData> addNotAnalyzedSelectBatch(int limit) {
        return selectSql.addNotAnalyzedBatch(limit);
    }

    public int doInsertBatch() {
        return insertSql.doBatch();
    }

    public void addLyricsByIdUpdateBatch(String lyrics, String id) {
        updateSql.addLyricsByIdBatch(lyrics, id);
    }

    public void doLyricsByIdUpdateBatch() {
        updateSql.doLyricsByIdBatch();
    }

    public List<MusicData> addAllByNullLyricsSelectBatch(int limit) {
        return selectSql.addAllByNullLyricsBatch(limit);
    }

    public List<MusicData> addAllByNotFoundLyricsAfterSelectBatch(int limit, String lastTrackId) {
        return selectSql.addAllByNotFoundLyricsAfterBatch(limit, lastTrackId);
    }

    public void addNullLyricsDeleteBatch(String lyrics) {
        deleteSql.addNullLyricsBatch(lyrics);
    }

    public void doDeleteBatch() {
        deleteSql.doBatch();
    }

    public void addEmotionByIdUpdateBatch(String emotion, String id){
        updateSql.addEmotionByIdBatch(emotion, id);
    }

    public void doEmotionByIdUpdateBatch(){
        updateSql.doEmotionByIdBatch();
    }

    public void addEmotionAndGenreByIdUpdateBatch(String emotion, String genre, String id){
        updateSql.addEmotionAndGenreByIdBatch(emotion, genre, id);
    }

    public void doEmotionAndGenreByIdUpdateBatch(){
        updateSql.doEmotionAndGenreByIdBatch();
    }

    public boolean deleteNotFoundLyrics(String lyrics) {
        return deleteSql.addNullLyricsBatch(lyrics);
    }

    public int selectCountNullLyrics(){
        return selectSql.selectCountNullLyrics();
    }

    public List<MusicData> selectRecommendationMusic(double happy, double sad, double angry, double relaxed,
            double energetic, double romantic, double hopeful, double lonely) {
        return selectSql.selectRecommendationMusic(happy, sad, angry, relaxed, energetic, romantic, hopeful, lonely);
    }

    public List<MusicData> selectRuleBasedRecommendationMusic(String firstEmotion, String secondEmotion,
            String thirdEmotion) {
        return selectSql.selectRuleBasedRecommendationMusic(firstEmotion, secondEmotion, thirdEmotion);
    }
}
