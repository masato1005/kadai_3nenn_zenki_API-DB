package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@SuppressWarnings({ "CallToPrintStackTrace", "FieldMayBeFinal" })
public class DeleteSql {
    private final String deleteByLyricsSql = "DELETE FROM musicdata WHERE lyrics = ?";

    private SqlManager sqlManager;
    private Connection connection;
    private PreparedStatement deleteByLyricsPs;

    public DeleteSql(Connection connection, SqlManager sqlManager) {
        this.connection = connection;
        this.sqlManager = sqlManager;
        defineStatement();
    }

    private void defineStatement() {
        try {
            deleteByLyricsPs = connection.prepareStatement(deleteByLyricsSql);
        } catch (SQLException e) {
            System.out.println("statementの設定に失敗しました");
            e.printStackTrace();
        }
    }

    public boolean addNullLyricsBatch(String lyrics){
        try {
            deleteByLyricsPs.setString(1, lyrics);

            deleteByLyricsPs.addBatch();

            doBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void doBatch() {
        try {
            deleteByLyricsPs.executeBatch();
            deleteByLyricsPs.clearBatch();
            sqlManager.commit();
        } catch (SQLException e) {
            sqlManager.rollback();
            System.out.println("Batchの送信に失敗しました。");
            System.out.println("ロールバックします");
            sqlManager.printSQLException(e);

            try {
                deleteByLyricsPs.clearBatch();
            } catch (SQLException clearException) {
                System.out.println("Batchのクリアに失敗しました");
                sqlManager.printSQLException(clearException);
            }
        }
    }
}
