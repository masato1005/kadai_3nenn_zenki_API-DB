package collectData;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

import data.DataSetMusicData;
import data.MusicData;
import db.SqlManager;

@SuppressWarnings({"CallToPrintStackTrace"})
public class GetMusicDataFromDataSet {
    private final int BATCH_SIZE = 1000;
    private final SqlManager sqlManager;

    private CsvToBean<DataSetMusicData> csvToBeen;

    public GetMusicDataFromDataSet(SqlManager sqlManager) {
        this.sqlManager = sqlManager;
    }

    public void readFile() {
        try {
            Reader reader = Files.newBufferedReader(
                    Path.of("src/main/resources/archive/spotify-tracks-dataset-detailed.csv"),
                    StandardCharsets.UTF_8);

            csvToBeen = new CsvToBeanBuilder<DataSetMusicData>(
                    reader)
                    .withType(DataSetMusicData.class)
                    .build();
            System.out.println("正しくファイルを読み込めました");
        } catch (IOException e) {
            System.out.println("ファイルの読み込みに失敗しました");
            e.printStackTrace();
        }
    }

    public void readDataSet() {
        int addCounter = 1;
        for (DataSetMusicData dataSetMusicData : csvToBeen) {
            if (checkJapanSong(dataSetMusicData)) {
                sqlManager.addMusicDataInsertBatch(MusicData.setDataFromDataSetMusicData(dataSetMusicData));

                if (addCounter % BATCH_SIZE == 0) {
                    sqlManager.doInsertBatch();
                }
                addCounter++;
            }
        }
        sqlManager.doInsertBatch();
        System.out.println("データを保存できました");
    }

    private boolean checkJapanSong(DataSetMusicData dataSetMusicData) {
        String track_genre = dataSetMusicData.getTrack_genre();
        return track_genre.equals("j-pop") || track_genre.equals("j-rock") || track_genre.equals("anime")
                || track_genre.equals("j-dance") || track_genre.equals("j-idol");
    }

}
