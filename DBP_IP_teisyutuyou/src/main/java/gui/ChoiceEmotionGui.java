package gui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ChoiceEmotionGui extends JFrame {
    private static final String[] EMOTIONS = {
            "happy",
            "sad",
            "angry",
            "relaxed",
            "energetic",
            "romantic",
            "hopeful",
            "lonely"
    };

    private final GuiManager guiManager;
    private final JComboBox<String> firstEmotionBox = new JComboBox<>(EMOTIONS);
    private final JComboBox<String> secondEmotionBox = new JComboBox<>(EMOTIONS);
    private final JComboBox<String> thirdEmotionBox = new JComboBox<>(EMOTIONS);

    public ChoiceEmotionGui(GuiManager guiManager) {
        super("Select Emotions");
        this.guiManager = guiManager;

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("First"));
        panel.add(firstEmotionBox);
        panel.add(new JLabel("Second"));
        panel.add(secondEmotionBox);
        panel.add(new JLabel("Third"));
        panel.add(thirdEmotionBox);

        JButton createButton = new JButton("Create Playlist");
        createButton.addActionListener(new CreatePlaylistAction());
        panel.add(new JLabel(""));
        panel.add(createButton);

        add(panel);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(320, 160);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    class CreatePlaylistAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            guiManager.sendRuleBasedEmotion(
                    (String) firstEmotionBox.getSelectedItem(),
                    (String) secondEmotionBox.getSelectedItem(),
                    (String) thirdEmotionBox.getSelectedItem());
            dispose();
        }
    }
}
