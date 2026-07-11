package gui;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

@SuppressWarnings("ResultOfObjectAllocationIgnored")
public class ChoiceAgainSetting {
    final private GuiManager guiManager;

    public ChoiceAgainSetting(GuiManager guiManager) {
        this.guiManager = guiManager;
        JFrame jFrame = new JFrame("成功");
        JPanel pane = (JPanel) jFrame.getContentPane();
        pane.setLayout(new BoxLayout(pane, BoxLayout.Y_AXIS));
        pane.add(new JLabel("設定画面に戻りますか？"));
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new BoxLayout(buttonPane, BoxLayout.X_AXIS));
        buttonPane.add(new JButton(new GoBack(jFrame)));
        buttonPane.add(new JButton(new NotGoBack(jFrame)));
        pane.add(buttonPane);

        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jFrame.setSize(200, 150);
        jFrame.setVisible(true);
    }

    class GoBack extends AbstractAction {
        JFrame jFrame;

        GoBack(JFrame jFrame) {
            this.jFrame = jFrame;
            putValue(NAME, "戻る");
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            jFrame.dispose();
            new ChoiceSettingOption(guiManager);
        }
    }

    class NotGoBack extends AbstractAction {
        JFrame jFrame;

        NotGoBack(JFrame jFrame) {
            this.jFrame = jFrame;
            putValue(NAME, "閉じる");
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            jFrame.dispose();
        }
    }
}
