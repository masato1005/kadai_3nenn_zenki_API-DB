package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import data.MusicData;

@SuppressWarnings({ "CallToPrintStackTrace", "FieldMayBeFinal" })
public class SelectSql {
    private final String selectAllByNullLyricsSql = "SELECT * FROM musicData WHERE Lyrics IS NULL LIMIT ?;";
    private final String selectAllByNotFoundLyricsAfterSql = "SELECT * FROM musicdata WHERE lyrics = 'NOT FOUND' AND track_id > ? ORDER BY track_id LIMIT ?;";
    private final String selectNotAnalyzedSql = "SELECT * FROM musicdata WHERE (emotion_json IS NULL OR genre IS NULL) AND lyrics IS NOT NULL AND lyrics <> 'NOT FOUND' LIMIT ?";
    private final String selectCountNullLyricsSql = "SELECT COUNT(*) FROM musicdata WHERE lyrics IS NULL;";
    private final String selectRecommendationMusicSql = """
                        SELECT *
            FROM (
                SELECT *
                FROM (
                    SELECT *,
                           1.0 - (
                               ABS((emotion_json::jsonb ->> 'happy')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'sad')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'angry')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'relaxed')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'energetic')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'romantic')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'hopeful')::double precision - ?)
                             + ABS((emotion_json::jsonb ->> 'lonely')::double precision - ?)
                           ) / 8.0 AS match_score
                    FROM musicdata
                    WHERE emotion_json IS NOT NULL
                      AND lyrics IS NOT NULL
                      AND lyrics <> 'NOT FOUND'
                      AND lyrics <> 'USELESS'
                      AND lyrics <> 'delete'
                ) scored
                WHERE match_score >= 0.65
                
                LIMIT 50
            ) candidates
            ORDER BY random()
            LIMIT 10;
                        """;
    private final String selectRuleBasedRecommendationMusicSql = """
            SELECT *
            FROM (
                SELECT *
                FROM (
                    SELECT *,
                           (
                               COALESCE((emotion_json::jsonb ->> ?)::double precision, 0.0) * 0.5
                             + COALESCE((emotion_json::jsonb ->> ?)::double precision, 0.0) * 0.3
                             + COALESCE((emotion_json::jsonb ->> ?)::double precision, 0.0) * 0.2
                           ) AS match_score
                    FROM musicdata
                    WHERE emotion_json IS NOT NULL
                      AND lyrics IS NOT NULL
                      AND lyrics <> 'NOT FOUND'
                      AND lyrics <> 'USELESS'
                      AND lyrics <> 'delete'
                ) scored
                WHERE match_score >= 0.60
                
                LIMIT 50
            ) candidates
            ORDER BY random()
            LIMIT 10;
            """;

    @SuppressWarnings("unused")
    private SqlManager sqlManager;
    private Connection connection;
    private PreparedStatement selectAllSqlByNullLyricsPs;
    private PreparedStatement selectAllSqlByNotFoundLyricsAfterPs;
    private PreparedStatement selectNotAnalyzedPs;
    private PreparedStatement selectCountNullLyricsPs;
    private PreparedStatement selectRecommendationMusicPs;
    private PreparedStatement selectRuleBasedRecommendationMusicPs;

    public SelectSql(Connection connection, SqlManager sqlManager) {
        this.connection = connection;
        this.sqlManager = sqlManager;
        defineSql();
    }

    private void defineSql() {
        try {
            selectAllSqlByNullLyricsPs = connection.prepareStatement(selectAllByNullLyricsSql);
            selectAllSqlByNotFoundLyricsAfterPs = connection.prepareStatement(selectAllByNotFoundLyricsAfterSql);
            selectNotAnalyzedPs = connection.prepareStatement(selectNotAnalyzedSql);
            selectCountNullLyricsPs = connection.prepareStatement(selectCountNullLyricsSql);
            selectRecommendationMusicPs = connection.prepareStatement(selectRecommendationMusicSql);
            selectRuleBasedRecommendationMusicPs = connection.prepareStatement(selectRuleBasedRecommendationMusicSql);
        } catch (SQLException e) {
            System.out.println("statementの設定に失敗しました");
            e.printStackTrace();
        }
    }

    public int selectCountNullLyrics() {
        try {
            ResultSet resultSet = selectCountNullLyricsPs.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            return -1;
        }
    }

    public List<MusicData> addAllByNullLyricsBatch(int limit) {
        try {
            selectAllSqlByNullLyricsPs.setInt(1, limit);
            return setResultToMusicData(selectAllSqlByNullLyricsPs);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<MusicData> addAllByNotFoundLyricsAfterBatch(int limit, String lastTrackId) {
        try {
            selectAllSqlByNotFoundLyricsAfterPs.setString(1, lastTrackId);
            selectAllSqlByNotFoundLyricsAfterPs.setInt(2, limit);
            return setResultToMusicData(selectAllSqlByNotFoundLyricsAfterPs);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<MusicData> addNotAnalyzedBatch(int limit) {
        try {
            selectNotAnalyzedPs.setInt(1, limit);
            return setResultToMusicData(selectNotAnalyzedPs);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private List<MusicData> setResultToMusicData(PreparedStatement ps) {
        try {
            List<MusicData> musicDatas;
            try (ResultSet resultSet = ps.executeQuery()) {
                musicDatas = new ArrayList<>();
                while (resultSet.next()) {
                    MusicData musicData = new MusicData();
                    musicData.setTrack_id(resultSet.getString("track_id"));
                    musicData.setTitle(resultSet.getString("title"));
                    musicData.setArtists(resultSet.getString("artists"));
                    musicData.setLyrics(resultSet.getString("lyrics"));
                    musicData.setBpm(resultSet.getDouble("bpm"));
                    musicData.setPopularity(resultSet.getInt("popularity"));
                    musicData.setEmotion_json(resultSet.getString("emotion_json"));
                    musicData.setGenre(resultSet.getString("genre"));
                    musicData.setEnergy(resultSet.getDouble("energy"));
                    musicData.setValence(resultSet.getDouble("valence"));

                    musicDatas.add(musicData);
                }
            }
            return musicDatas;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

    }

    List<MusicData> selectRecommendationMusic(double happy, double sad, double angry, double relaxed,
            double energetic, double romantic, double hopeful, double lonely) {
        try {
            selectRecommendationMusicPs.setDouble(1, happy);
            selectRecommendationMusicPs.setDouble(2, sad);
            selectRecommendationMusicPs.setDouble(3, angry);
            selectRecommendationMusicPs.setDouble(4, relaxed);
            selectRecommendationMusicPs.setDouble(5, energetic);
            selectRecommendationMusicPs.setDouble(6, romantic);
            selectRecommendationMusicPs.setDouble(7, hopeful);
            selectRecommendationMusicPs.setDouble(8, lonely);
            return setResultToMusicData(selectRecommendationMusicPs);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    List<MusicData> selectRuleBasedRecommendationMusic(String firstEmotion, String secondEmotion,
            String thirdEmotion) {
        try {
            selectRuleBasedRecommendationMusicPs.setString(1, firstEmotion);
            selectRuleBasedRecommendationMusicPs.setString(2, secondEmotion);
            selectRuleBasedRecommendationMusicPs.setString(3, thirdEmotion);
            return setResultToMusicData(selectRuleBasedRecommendationMusicPs);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
