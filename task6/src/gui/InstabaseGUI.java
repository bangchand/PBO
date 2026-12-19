package gui;

import dao.PostDAO;
import dao.SongDAO;
import dao.UserDAO;
import model.Post;
import model.Song;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class InstabaseGUI extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final long SIMULATED_DELAY_MS = 1200L;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private final UserDAO userDAO = new UserDAO();
    private final SongDAO songDAO = new SongDAO();
    private final PostDAO postDAO = new PostDAO();
    private final AtomicInteger workerCounter = new AtomicInteger(0);

    private List<Post> currentPosts = new ArrayList<>();
    private Integer selectedPostId = null;
    private boolean isBusy = false;

    // Editor controls
    private JLabel lblSelectedId;
    private JComboBox<User> cmbUser;
    private JComboBox<String> cmbType;
    private JComboBox<Song> cmbSong;
    private JTextField tfCaption;
    private JLabel lblContent;
    private JTextField tfContent;

    // Action buttons
    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    // Filter controls
    private JTextField tfSearch;
    private JComboBox<String> cmbFilterType;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JCheckBox chkSimulateDelay;

    // Table
    private DefaultTableModel tableModel;
    private JTable table;

    // Status bar
    private JLabel lblStatus;
    private JProgressBar progressBar;

    public InstabaseGUI() {
        super("Instabase Post Manager \u2014 JDBC DAO + Thread + Swing");
        buildUI();
        wireListeners();

        setSize(980, 640);
        setMinimumSize(new Dimension(820, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadInitialData();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Top: Post Editor Form ---
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        formContainer.setBorder(BorderFactory.createTitledBorder("Post Editor (Create / Update)"));

        JPanel formGrid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        lblSelectedId = new JLabel("Mode: New Post");
        lblSelectedId.setFont(lblSelectedId.getFont().deriveFont(Font.BOLD));
        cmbUser = new JComboBox<>();
        cmbType = new JComboBox<>(new String[]{"text", "image", "story"});
        cmbSong = new JComboBox<>();
        tfCaption = new JTextField(24);
        lblContent = new JLabel("Text Content:");
        tfContent = new JTextField(24);

        // Row 0: Mode indicator + Author
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formGrid.add(new JLabel("Editor Mode:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formGrid.add(lblSelectedId, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formGrid.add(new JLabel("Author:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formGrid.add(cmbUser, gbc);

        // Row 1: Post Type + Song
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formGrid.add(new JLabel("Post Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formGrid.add(cmbType, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formGrid.add(new JLabel("Song:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formGrid.add(cmbSong, gbc);

        // Row 2: Caption
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formGrid.add(new JLabel("Caption:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formGrid.add(tfCaption, gbc);

        // Row 3: Dynamic Content / Media URL
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0;
        formGrid.add(lblContent, gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formGrid.add(tfContent, gbc);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        btnSave = new JButton("Save New");
        btnUpdate = new JButton("Update Selected");
        btnDelete = new JButton("Delete Selected");
        btnClear = new JButton("Clear Form");
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        actionPanel.add(btnSave);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnClear);

        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(actionPanel, BorderLayout.SOUTH);

        // --- Center: Filter Bar + Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterPanel.add(new JLabel("Search:"));
        tfSearch = new JTextField(18);
        filterPanel.add(tfSearch);
        filterPanel.add(new JLabel("Type:"));
        cmbFilterType = new JComboBox<>(new String[]{"all", "text", "image", "story"});
        filterPanel.add(cmbFilterType);
        btnSearch = new JButton("Search");
        btnRefresh = new JButton("Refresh");
        chkSimulateDelay = new JCheckBox("Simulate DB delay (1.2s)", true);
        filterPanel.add(btnSearch);
        filterPanel.add(btnRefresh);
        filterPanel.add(chkSimulateDelay);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Author", "Type", "Caption", "Content / Media", "Song", "Likes", "Comments", "Created At"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(230);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(45);
        table.getColumnModel().getColumn(7).setPreferredWidth(65);
        table.getColumnModel().getColumn(8).setPreferredWidth(115);

        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Bottom: Status Bar ---
        JPanel statusPanel = new JPanel(new BorderLayout(10, 0));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 4, 2, 4)
        ));
        lblStatus = new JLabel("Ready");
        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(160, 16));
        progressBar.setVisible(false);
        statusPanel.add(lblStatus, BorderLayout.CENTER);
        statusPanel.add(progressBar, BorderLayout.EAST);

        root.add(formContainer, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void wireListeners() {
        cmbType.addActionListener(e -> updateContentLabel());
        btnSave.addActionListener(e -> savePost());
        btnUpdate.addActionListener(e -> updatePost());
        btnDelete.addActionListener(e -> deletePost());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadPosts("Searching..."));
        btnRefresh.addActionListener(e -> {
            tfSearch.setText("");
            cmbFilterType.setSelectedItem("all");
            loadPosts("Loading...");
        });
        tfSearch.addActionListener(e -> loadPosts("Searching..."));
        cmbFilterType.addActionListener(e -> {
            if (!isBusy) {
                loadPosts("Searching...");
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !isBusy) {
                populateFormFromSelection();
            }
        });
    }

    private void updateContentLabel() {
        String type = (String) cmbType.getSelectedItem();
        if ("image".equals(type)) {
            lblContent.setText("Image URL:");
        } else if ("story".equals(type)) {
            lblContent.setText("Story Media URL:");
        } else {
            lblContent.setText("Text Content:");
        }
    }

    private void setBusy(boolean busy, String statusText) {
        this.isBusy = busy;
        btnSave.setEnabled(!busy);
        btnUpdate.setEnabled(!busy && selectedPostId != null);
        btnDelete.setEnabled(!busy && selectedPostId != null);
        btnClear.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        btnSearch.setEnabled(!busy);
        cmbFilterType.setEnabled(!busy);
        lblStatus.setText(statusText);
        progressBar.setIndeterminate(busy);
        progressBar.setVisible(busy);
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentPosts.size()) {
            return;
        }
        Post p = currentPosts.get(row);
        selectedPostId = p.getPostId();
        lblSelectedId.setText("Editing Post #" + p.getPostId());

        for (int i = 0; i < cmbUser.getItemCount(); i++) {
            if (cmbUser.getItemAt(i).getUserId() == p.getUserId()) {
                cmbUser.setSelectedIndex(i);
                break;
            }
        }

        cmbType.setSelectedItem(p.getPostType());
        updateContentLabel();

        Song targetSong = new Song(p.getSongId(), null, null, 0);
        cmbSong.setSelectedItem(targetSong);

        tfCaption.setText(p.getCaption() != null ? p.getCaption() : "");
        tfContent.setText(p.getContent() != null ? p.getContent() : "");

        btnUpdate.setEnabled(!isBusy);
        btnDelete.setEnabled(!isBusy);
    }

    private void clearForm() {
        selectedPostId = null;
        lblSelectedId.setText("Mode: New Post");
        if (cmbUser.getItemCount() > 0) {
            cmbUser.setSelectedIndex(0);
        }
        cmbType.setSelectedItem("text");
        if (cmbSong.getItemCount() > 0) {
            cmbSong.setSelectedIndex(0);
        }
        tfCaption.setText("");
        tfContent.setText("");
        table.clearSelection();
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        updateContentLabel();
    }

    private void updateTable(List<Post> posts) {
        currentPosts = posts;
        tableModel.setRowCount(0);
        for (Post p : posts) {
            String created = p.getCreationTimestamp() != null
                    ? DATE_FORMAT.format(p.getCreationTimestamp())
                    : "";
            tableModel.addRow(new Object[]{
                    p.getPostId(),
                    "@" + p.getUsername(),
                    p.getPostType(),
                    p.getCaption(),
                    p.getContent(),
                    p.getSongTitle() != null ? p.getSongTitle() : "\u2014",
                    p.getLikeCount(),
                    p.getCommentCount(),
                    created
            });
        }
    }

    private void sleepIfSimulated(boolean simulateDelay) {
        if (simulateDelay) {
            try {
                Thread.sleep(SIMULATED_DELAY_MS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private String formatStatusWithThreads(String message, String workerName) {
        return message + " [Worker: " + workerName + " -> UI: " + Thread.currentThread().getName() + "]";
    }

    // --- DB on a background Thread > SwingUtilities.invokeLater > UI update ---

    private void loadInitialData() {
        final boolean simulateDelay = chkSimulateDelay.isSelected();
        final String workerName = "DB-Init-" + workerCounter.incrementAndGet();
        setBusy(true, "Loading...");

        new Thread(() -> {
            try {
                sleepIfSimulated(simulateDelay);
                final List<User> users = userDAO.findAll();
                final List<Song> songs = songDAO.findAll();
                final List<Post> posts = postDAO.findAll();

                SwingUtilities.invokeLater(() -> {
                    cmbUser.removeAllItems();
                    for (User u : users) {
                        cmbUser.addItem(u);
                    }
                    cmbSong.removeAllItems();
                    cmbSong.addItem(new Song(null, null, null, 0));
                    for (Song s : songs) {
                        cmbSong.addItem(s);
                    }
                    updateTable(posts);
                    setBusy(false, formatStatusWithThreads(
                            "Loaded " + posts.size() + " posts from instabase_db", workerName));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Failed to load data from instabase_db:\n" + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, workerName).start();
    }

    private void loadPosts(String statusText) {
        final String keyword = tfSearch.getText().trim();
        final String typeFilter = (String) cmbFilterType.getSelectedItem();
        final boolean simulateDelay = chkSimulateDelay.isSelected();
        final String workerName = "DB-Load-" + workerCounter.incrementAndGet();

        setBusy(true, statusText);

        new Thread(() -> {
            try {
                sleepIfSimulated(simulateDelay);
                final List<Post> posts = postDAO.search(keyword, typeFilter);

                SwingUtilities.invokeLater(() -> {
                    updateTable(posts);
                    clearForm();
                    setBusy(false, formatStatusWithThreads(
                            "Showing " + posts.size() + " post(s)", workerName));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Failed to load posts:\n" + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, workerName).start();
    }

    private void savePost() {
        User selectedUser = (User) cmbUser.getSelectedItem();
        Song selectedSong = (Song) cmbSong.getSelectedItem();
        String type = (String) cmbType.getSelectedItem();
        String caption = tfCaption.getText().trim();
        String content = tfContent.getText().trim();

        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this, "Please select an author.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (caption.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Caption and content/URL are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final Post newPost = new Post();
        newPost.setUserId(selectedUser.getUserId());
        newPost.setSongId(selectedSong != null ? selectedSong.getSongId() : null);
        newPost.setPostType(type);
        newPost.setCaption(caption);
        newPost.setContent(content);

        final String keyword = tfSearch.getText().trim();
        final String typeFilter = (String) cmbFilterType.getSelectedItem();
        final boolean simulateDelay = chkSimulateDelay.isSelected();
        final String workerName = "DB-Save-" + workerCounter.incrementAndGet();

        // Click handler -> disable buttons -> show label "Saving..."
        setBusy(true, "Saving...");

        new Thread(() -> {
            try {
                sleepIfSimulated(simulateDelay);
                final int newId = postDAO.insertPost(newPost);
                final List<Post> refreshed = postDAO.search(keyword, typeFilter);

                SwingUtilities.invokeLater(() -> {
                    updateTable(refreshed);
                    clearForm();
                    setBusy(false, formatStatusWithThreads("Saved Post #" + newId, workerName));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Failed to save post:\n" + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, workerName).start();
    }

    private void updatePost() {
        if (selectedPostId == null) {
            JOptionPane.showMessageDialog(this, "Select a post row to update.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User selectedUser = (User) cmbUser.getSelectedItem();
        Song selectedSong = (Song) cmbSong.getSelectedItem();
        String type = (String) cmbType.getSelectedItem();
        String caption = tfCaption.getText().trim();
        String content = tfContent.getText().trim();

        if (selectedUser == null || caption.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Author, caption, and content/URL are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final Post updatedPost = new Post();
        updatedPost.setPostId(selectedPostId);
        updatedPost.setUserId(selectedUser.getUserId());
        updatedPost.setSongId(selectedSong != null ? selectedSong.getSongId() : null);
        updatedPost.setPostType(type);
        updatedPost.setCaption(caption);
        updatedPost.setContent(content);

        final int postId = selectedPostId;
        final String keyword = tfSearch.getText().trim();
        final String typeFilter = (String) cmbFilterType.getSelectedItem();
        final boolean simulateDelay = chkSimulateDelay.isSelected();
        final String workerName = "DB-Update-" + workerCounter.incrementAndGet();

        setBusy(true, "Updating...");

        new Thread(() -> {
            try {
                sleepIfSimulated(simulateDelay);
                postDAO.updatePost(updatedPost);
                final List<Post> refreshed = postDAO.search(keyword, typeFilter);

                SwingUtilities.invokeLater(() -> {
                    updateTable(refreshed);
                    clearForm();
                    setBusy(false, formatStatusWithThreads("Updated Post #" + postId, workerName));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Failed to update post:\n" + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, workerName).start();
    }

    private void deletePost() {
        if (selectedPostId == null) {
            JOptionPane.showMessageDialog(this, "Select a post row to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final int postId = selectedPostId;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete Post #" + postId + " and its related subtype/activity records?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        final String keyword = tfSearch.getText().trim();
        final String typeFilter = (String) cmbFilterType.getSelectedItem();
        final boolean simulateDelay = chkSimulateDelay.isSelected();
        final String workerName = "DB-Delete-" + workerCounter.incrementAndGet();

        setBusy(true, "Deleting...");

        new Thread(() -> {
            try {
                sleepIfSimulated(simulateDelay);
                final boolean deleted = postDAO.deletePost(postId);
                final List<Post> refreshed = postDAO.search(keyword, typeFilter);

                SwingUtilities.invokeLater(() -> {
                    updateTable(refreshed);
                    clearForm();
                    String msg = deleted ? "Deleted Post #" + postId : "Post #" + postId + " was already removed";
                    setBusy(false, formatStatusWithThreads(msg, workerName));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete post:\n" + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, workerName).start();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new InstabaseGUI().setVisible(true));
    }
}
