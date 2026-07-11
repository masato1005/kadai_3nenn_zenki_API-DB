package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.UserEmotionAndGenre;

public class InputUserEmotion extends JFrame {
    private final GenreSelectGui genre = new GenreSelectGui();
    private final GuiManager guiManager;
    private final JTextField tf;

    public InputUserEmotion(GuiManager guiManager) {
        super("感情を入れてください");

        this.guiManager = guiManager;

        JPanel mainPane = (JPanel) getContentPane();
        mainPane.setLayout(new BoxLayout(mainPane, BoxLayout.X_AXIS));
        JPanel rightPane = new JPanel();
        JPanel leftPane = new JPanel();
        
        mainPane.add(leftPane);
        mainPane.add(rightPane);

        rightPane.setLayout(new BoxLayout(rightPane, BoxLayout.Y_AXIS));
        rightPane.add(genre);
        JButton sendButton = new JButton("送信");
        sendButton.addActionListener(new SendAction());
        rightPane.add(sendButton);

        leftPane.setLayout(new BoxLayout(leftPane, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("今のあなたの感情を入力してください");
        leftPane.add(label);
        tf = new JTextField();
        leftPane.add(tf);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 100);
        setVisible(true);
    }

    class SendAction implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
            List<String> userSelect = genre.getSelectedGenres();
            UserEmotionAndGenre userEmotionAndGenre = new UserEmotionAndGenre();
            
            userEmotionAndGenre.setInput(tf.getText());
            userEmotionAndGenre.setGenre(userSelect);
            
            guiManager.sendUserInput(userEmotionAndGenre);
        }

    }
}
