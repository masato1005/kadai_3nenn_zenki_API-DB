package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;

public class GenreSelectGui extends JPanel {
    private final Set<String> selectedGenreKeys = new LinkedHashSet<>();
    private final JButton genreButton = new JButton("Select Genre");
    private final JTree genreTree;

    public GenreSelectGui() {
        super(new BorderLayout());

        genreTree = new JTree(createGenreTreeRoot());
        genreTree.setRootVisible(false);
        genreTree.setShowsRootHandles(true);
        genreTree.setCellRenderer(new CheckBoxTreeCellRenderer(selectedGenreKeys));
        genreTree.addMouseListener(new GenreTreeMouseListener());

        JPopupMenu popupMenu = new JPopupMenu();
        JScrollPane scrollPane = new JScrollPane(genreTree);
        scrollPane.setPreferredSize(new Dimension(300, 360));
        popupMenu.add(scrollPane);

        genreButton.addActionListener(e -> popupMenu.show(genreButton, 0, genreButton.getHeight()));

        add(genreButton, BorderLayout.NORTH);
    }

    public List<String> getSelectedGenres() {
        List<String> genres = new ArrayList<>();
        for (String key : selectedGenreKeys) {
            genres.add(key.substring(key.indexOf('/') + 1));
        }
        return genres;
    }

    public String getSelectedGenresText() {
        return String.join(",", getSelectedGenres());
    }

    private DefaultMutableTreeNode createGenreTreeRoot() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(new GenreNode("Genre", null, false));
        Map<String, DefaultMutableTreeNode> groupNodes = new LinkedHashMap<>();

        try (BufferedReader reader = openGenreCsv()) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",", 2);
                if (columns.length < 2) {
                    continue;
                }

                String group = columns[0].trim();
                String tag = columns[1].trim();
                if (group.isEmpty() || tag.isEmpty()) {
                    continue;
                }

                DefaultMutableTreeNode groupNode = groupNodes.computeIfAbsent(group, key -> {
                    DefaultMutableTreeNode node = new DefaultMutableTreeNode(new GenreNode(key, null, false));
                    root.add(node);
                    return node;
                });
                groupNode.add(new DefaultMutableTreeNode(new GenreNode(tag, group, true)));
            }
        } catch (IOException | IllegalStateException e) {
            addSampleGenres(root);
        }

        return root;
    }

    private BufferedReader openGenreCsv() {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("song_theme_tags.csv");
        if (inputStream == null) {
            throw new IllegalStateException("song_theme_tags.csv was not found.");
        }
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
    }

    private void addSampleGenres(DefaultMutableTreeNode root) {
        DefaultMutableTreeNode popGroup = new DefaultMutableTreeNode(new GenreNode("pop", null, false));
        popGroup.add(new DefaultMutableTreeNode(new GenreNode("j-pop", "pop", true)));
        popGroup.add(new DefaultMutableTreeNode(new GenreNode("anime", "pop", true)));

        DefaultMutableTreeNode rockGroup = new DefaultMutableTreeNode(new GenreNode("rock", null, false));
        rockGroup.add(new DefaultMutableTreeNode(new GenreNode("j-rock", "rock", true)));

        root.add(popGroup);
        root.add(rockGroup);
    }

    private void updateGenreButtonText() {
        List<String> selectedGenres = getSelectedGenres();
        if (selectedGenres.isEmpty()) {
            genreButton.setText("Select Genre");
        } else if (selectedGenres.size() <= 3) {
            genreButton.setText(String.join(", ", selectedGenres));
        } else {
            genreButton.setText(selectedGenres.size() + " genres selected");
        }
    }

    private final class GenreTreeMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            TreePath path = genreTree.getPathForLocation(e.getX(), e.getY());
            if (path == null) {
                return;
            }

            DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();
            GenreNode genreNode = (GenreNode) treeNode.getUserObject();
            if (!genreNode.selectable()) {
                return;
            }

            String key = genreNode.key();
            if (selectedGenreKeys.contains(key)) {
                selectedGenreKeys.remove(key);
            } else {
                selectedGenreKeys.add(key);
            }

            genreTree.repaint();
            updateGenreButtonText();
        }
    }

    private record GenreNode(String label, String group, boolean selectable) {
        String key() {
            return group + "/" + label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final class CheckBoxTreeCellRenderer extends DefaultTreeCellRenderer {
        private final Set<String> selectedGenreKeys;
        private final JCheckBox checkBox = new JCheckBox();

        private CheckBoxTreeCellRenderer(Set<String> selectedGenreKeys) {
            this.selectedGenreKeys = selectedGenreKeys;
            checkBox.setOpaque(false);
        }

        @Override
        public Component getTreeCellRendererComponent(
                JTree tree,
                Object value,
                boolean selected,
                boolean expanded,
                boolean leaf,
                int row,
                boolean hasFocus
        ) {
            DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) value;
            GenreNode genreNode = (GenreNode) treeNode.getUserObject();
            if (genreNode.selectable()) {
                checkBox.setText(genreNode.label());
                checkBox.setSelected(selectedGenreKeys.contains(genreNode.key()));
                return checkBox;
            }

            return super.getTreeCellRendererComponent(
                    tree, value, selected, expanded, leaf, row, hasFocus
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Genre Select");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new GenreSelectGui());
            frame.setSize(360, 120);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
