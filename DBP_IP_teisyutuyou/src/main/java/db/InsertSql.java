package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import data.MusicData;

@SuppressWarnings({"CallToPrintStackTrace","FieldMayBeFinal"})
public class InsertSql {
    private final String insertSql = """
            INSERT INTO musicdata (
                track_id,
                title,
                artists,
                lyrics,
                bpm,
                popularity,
                emotion_json,
                genre,
                energy,
                valence
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (track_id)
            DO NOTHING;
            """;

    private SqlManager sqlManager;
    private Connection connection;
    private PreparedStatement insertPs;

    public InsertSql(Connection connection, SqlManager sqlManager) {
        this.connection = connection;
        this.sqlManager = sqlManager;
        defineStatement();
    }

    private void defineStatement() {
        try {
            insertPs = connection.prepareStatement(insertSql);
        } catch (SQLException e) {
            System.out.println("statementの設定に失敗しました");
            e.printStackTrace();
        }
    }

    public void addMusicDataBatch(MusicData musicData) {
        try {
            insertPs.setString(1, musicData.getTrack_id());
            insertPs.setString(2, musicData.getTitle());
            insertPs.setString(3, musicData.getArtists());
            insertPs.setString(4, musicData.getLyrics());
            insertPs.setDouble(5, musicData.getBpm());
            insertPs.setInt(6, musicData.getPopularity());
            insertPs.setString(7, musicData.getEmotion_json());
            insertPs.setString(8, musicData.getGenre());
            insertPs.setDouble(9, musicData.getEnergy());
            insertPs.setDouble(10, musicData.getValence());
            insertPs.addBatch();
        } catch (SQLException e) {
            System.out.println("Batchへの追加に失敗しました");
            e.printStackTrace();
        }
    }

    public int doBatch() {
        try {
            int[] result = insertPs.executeBatch();
            insertPs.clearBatch();
            sqlManager.commit();
            return countInsertedData(result);
        } catch (SQLException e) {
            sqlManager.rollback();
            System.out.println("Batchの送信に失敗しました。");
            System.out.println("ロールバックします");
            sqlManager.printSQLException(e);

            try {
                insertPs.clearBatch();
            } catch (SQLException clearException) {
                System.out.println("Batchのクリアに失敗しました");
                sqlManager.printSQLException(clearException);
            }
        }

        return 0;
    }

    private int countInsertedData(int[] result) {
        int counter = 0;
        for (int count : result) {
            if (count > 0 || count == Statement.SUCCESS_NO_INFO) {
                counter++;
            }
        }
        return counter;
    }
}
