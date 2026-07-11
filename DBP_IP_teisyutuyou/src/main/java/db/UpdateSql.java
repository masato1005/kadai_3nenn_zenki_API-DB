package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@SuppressWarnings({ "CallToPrintStackTrace", "FieldMayBeFinal" })
public class UpdateSql {
    private final String updateLyricsByTitleSql = "UPDATE musicdata SET lyrics = ? WHERE track_id = ?";
    private final String updateEmotionByIdSql = "UPDATE musicdata SET emotion_json = ? WHERE track_id = ?";
    private final String updateEmotionAndGenreByIdSql = "UPDATE musicdata SET emotion_json = ?, genre = ? WHERE track_id = ?";

    private SqlManager sqlManager;
    private Connection connection;

    private PreparedStatement updateLyricsByIdPs;
    private PreparedStatement updateEmotionByIdPs;
    private PreparedStatement updateEmotionAndGenreByIdPs;

    public UpdateSql(Connection connection, SqlManager sqlManager) {
        this.connection = connection;
        this.sqlManager = sqlManager;
        defineStatement();
    }

    private void defineStatement() {
        try {
            updateLyricsByIdPs = connection.prepareStatement(updateLyricsByTitleSql);
            updateEmotionByIdPs = connection.prepareStatement(updateEmotionByIdSql);
            updateEmotionAndGenreByIdPs = connection.prepareStatement(updateEmotionAndGenreByIdSql);
        } catch (SQLException e) {
            System.out.println("statementの設定に失敗しました");
            e.printStackTrace();
        }
    }

    public void addLyricsByIdBatch(String lyrics, String id) {
        try {
            updateLyricsByIdPs.setString(1, lyrics);
            updateLyricsByIdPs.setString(2, id);
            updateLyricsByIdPs.addBatch();
        } catch (SQLException e) {
            System.out.println("Batchへの追加に失敗しました");
            e.printStackTrace();
        }
    }

    public void addEmotionByIdBatch(String emotion, String id) {
        try {
            updateEmotionByIdPs.setString(1, emotion);
            updateEmotionByIdPs.setString(2, id);
            updateEmotionByIdPs.addBatch();
        } catch (SQLException e) {
            System.out.println("Batchへの追加に失敗しました");
            e.printStackTrace();
        }
    }

    public void addEmotionAndGenreByIdBatch(String emotion, String genre, String id) {
        try {
            updateEmotionAndGenreByIdPs.setString(1, emotion);
            updateEmotionAndGenreByIdPs.setString(2, genre);
            updateEmotionAndGenreByIdPs.setString(3, id);
            updateEmotionAndGenreByIdPs.addBatch();
        } catch (SQLException e) {
            System.out.println("Batchへの追加に失敗しました");
            e.printStackTrace();
        }
    }

    public void doLyricsByIdBatch() {
        doBatch(updateLyricsByIdPs);
    }

    public void doEmotionByIdBatch() {
        doBatch(updateEmotionByIdPs);
    }

    public void doEmotionAndGenreByIdBatch() {
        doBatch(updateEmotionAndGenreByIdPs);
    }

    private void doBatch(PreparedStatement ps) {
        try {
            ps.executeBatch();
            ps.clearBatch();
            sqlManager.commit();
        } catch (SQLException e) {
            sqlManager.rollback();
            System.out.println("Batchの送信に失敗しました");
            System.out.println("ロールバックしました");
            sqlManager.printSQLException(e);

            try {
                ps.clearBatch();
            } catch (SQLException clearException) {
                System.out.println("Batchのクリアに失敗しました");
                sqlManager.printSQLException(clearException);
            }
        }
    }
}
