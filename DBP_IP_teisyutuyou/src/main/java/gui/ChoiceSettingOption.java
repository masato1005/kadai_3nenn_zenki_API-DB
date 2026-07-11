package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

@SuppressWarnings("ResultOfObjectAllocationIgnored")
public class ChoiceSettingOption extends JFrame {

    final private GuiManager guiManager;

    public ChoiceSettingOption(GuiManager guiManager) {
        super("設定");

        this.guiManager = guiManager;

        JPanel pane = (JPanel) getContentPane();
        pane.setLayout(new BoxLayout(pane, BoxLayout.Y_AXIS));
        JButton button = new JButton("データセット");
        button.addActionListener(new GetMusicDataFromDataSetAction());
        pane.add(button);
        button = new JButton("APIで曲取得");
        button.addActionListener(new GetMusicDataFromApiAction());
        pane.add(button);
        button = new JButton("歌詞取得");
        button.addActionListener(new GetLyricsAction());
        pane.add(button);
        button = new JButton("歌詞取得2");
        button.addActionListener(new GetLyricsFromLyricsOvhAction());
        pane.add(button);
        button = new JButton("歌詞なしを削除");
        button.addActionListener(new DeleteNotFoundLyricsAction());
        pane.add(button);
        button = new JButton("感情分析");
        button.addActionListener(new SentimentAnalyze());
        pane.add(button);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 300);
        setVisible(true);
    }

    class GetLyricsAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if (guiManager.notionChoicedSetting()) {
                choiceAgainSetting();
            }
        }
    }

    class GetLyricsFromLyricsOvhAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if (guiManager.searchLyricsFromLyricsOvh()) {
                choiceAgainSetting();
            }
        }
    }

    class GetMusicDataFromDataSetAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if (guiManager.setDataToDB()) {
                choiceAgainSetting();
            }
        }
    }

    class GetMusicDataFromApiAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if (guiManager.collectMusicDataFromApi()) {
                choiceAgainSetting();
            }
        }
    }

    class SentimentAnalyze implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if(guiManager.LyricsSentimentAnalysis()){
                choiceAgainSetting();
            }
            
        }

    }

    private void choiceAgainSetting() {
        new  ChoiceAgainSetting(guiManager);
    }

    class DeleteNotFoundLyricsAction implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            if(guiManager.deleteNotFoundLyrics("USELESS")){
                choiceAgainSetting();
            }
        }

    }
}
