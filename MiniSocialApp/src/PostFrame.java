
import javax.swing.*;
import java.awt.*;
import java.util.List;
import utils.FileHandler;

public class PostFrame extends JFrame {
    private JTextArea postArea, displayArea;
    private String username;

    public PostFrame(String username) {
        this.username = username;
        setTitle("Mini Social App - " + username);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Input area for posting ---
        postArea = new JTextArea(4, 40);
        postArea.setLineWrap(true);
        postArea.setWrapStyleWord(true);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        JButton postBtn = new JButton("Post");
        postBtn.addActionListener(e -> addPost());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadPosts());

        // --- Top panel (Post + Refresh) ---
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(new JScrollPane(postArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(postBtn);
        buttonPanel.add(refreshBtn);

        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // --- Center panel (display posts) ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(displayArea), BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        loadPosts();
    }

    private void addPost() {
        String msg = postArea.getText().trim();
        if (!msg.isEmpty()) {
            FileHandler.savePost(username, msg);
            postArea.setText("");
            loadPosts();
        } else {
            JOptionPane.showMessageDialog(this, "Please write something before posting!");
        }
    }

    private void loadPosts() {
        displayArea.setText("");
        List<String[]> posts = FileHandler.getAllPosts();
        if (posts.isEmpty()) {
            displayArea.setText("No posts yet.\n");
        } else {
            for (String[] post : posts) {
                displayArea.append(post[0] + " (" + post[2] + "):\n" + post[1] + "\n\n");
            }
        }
    }
}
