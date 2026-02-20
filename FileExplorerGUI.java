package P22;

import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Stack;

public class FileExplorerGUI extends JFrame {

    JTree tree;
    DefaultTreeModel treeModel;
    DefaultMutableTreeNode copiedNode = null;

    JPanel rightPanel;
    JTextField pathField;
    JTextField searchField;
    DefaultMutableTreeNode root;

    Stack<TreePath> backStack = new Stack<>();
    Stack<TreePath> forwardStack = new Stack<>();
    TreePath currentPath;

    JLabel status;

    public FileExplorerGUI() {

        setTitle("Mini File Explorer");
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Color sidebarBg = new Color(245, 247, 250);
        Color contentBg = new Color(250, 250, 250);
        Color textColor = new Color(33, 37, 41);
        Color accentLight = new Color(198, 224, 255);

        // ================= TOP BAR =================
        JButton backBtn = new JButton("◀");
        JButton forwardBtn = new JButton("▶");
        
        searchField = new JTextField(12);
        JButton searchBtn = new JButton("Search");
        
        pathField = new JTextField("Home");
        pathField.setEditable(false);

        JPanel navPanel = new JPanel();
        navPanel.add(backBtn);
        navPanel.add(forwardBtn);
        navPanel.add(searchField);
        navPanel.add(searchBtn);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(navPanel, BorderLayout.WEST);
        topBar.add(pathField, BorderLayout.CENTER);

        topBar.setBackground(sidebarBg);
        navPanel.setBackground(sidebarBg);

        // ================= TREE =================
        File rootDir = new File(System.getProperty("user.home"));
        root = new DefaultMutableTreeNode(rootDir);
        buildTree(root, rootDir);

        treeModel = new DefaultTreeModel(root);
        tree = new JTree(treeModel);

        DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
        renderer.setOpenIcon(UIManager.getIcon("FileView.directoryIcon"));
        renderer.setClosedIcon(UIManager.getIcon("FileView.directoryIcon"));
        renderer.setLeafIcon(UIManager.getIcon("FileView.fileIcon"));
        renderer.setBackgroundSelectionColor(accentLight);
        renderer.setTextSelectionColor(textColor);

        tree.setCellRenderer(renderer);
        tree.setRowHeight(22);

        JScrollPane leftPane = new JScrollPane(tree);

        // ================= ACTION BAR =================
        JButton addFolder = new JButton("Add Folder");
        JButton addFile = new JButton("Add File");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        JPanel actionBar = new JPanel();
        actionBar.add(addFolder);
        actionBar.add(addFile);
        actionBar.add(delete);
        actionBar.add(refresh);

        // ================= RIGHT PANEL =================
        rightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        rightPanel.setBackground(contentBg);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JPanel(new BorderLayout()) {{
                    add(leftPane, BorderLayout.CENTER);
                    add(actionBar, BorderLayout.SOUTH);
                }},
                rightPanel
        );
        split.setDividerLocation(280);

        status = new JLabel(" Ready");
        status.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // ================= TREE SELECTION =================
        tree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node =
                    (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (node != null) {
                if (currentPath != null && !currentPath.equals(tree.getSelectionPath())) {
                    backStack.push(currentPath);
                    forwardStack.clear();
                }
                currentPath = tree.getSelectionPath();
                showChildren(node);
                updatePath(node);
            }
        });

        // ================= BUTTON ACTIONS =================
        addFolder.addActionListener(e -> createFolder());
        addFile.addActionListener(e -> createFile());
        delete.addActionListener(e -> deleteNode());

        refresh.addActionListener(e -> {
            root.removeAllChildren();
            buildTree(root, rootDir);
            treeModel.reload();
        });

        backBtn.addActionListener(e -> {
            if (!backStack.isEmpty()) {
                forwardStack.push(tree.getSelectionPath());
                TreePath p = backStack.pop();
                tree.setSelectionPath(p);
            }
        });

        forwardBtn.addActionListener(e -> {
            if (!forwardStack.isEmpty()) {
                backStack.push(tree.getSelectionPath());
                TreePath p = forwardStack.pop();
                tree.setSelectionPath(p);
            }
        });

        searchBtn.addActionListener(e -> search());

        // ================= ADD COMPONENTS =================
        add(topBar, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    // ================= METHODS =================

    void buildTree(DefaultMutableTreeNode node, File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    DefaultMutableTreeNode child = new DefaultMutableTreeNode(f);
                    node.add(child);
                    if (f.isDirectory()) buildTree(child, f);
                }
            }
        }
    }

    void showChildren(DefaultMutableTreeNode node) {
        rightPanel.removeAll();

        for (int i = 0; i < node.getChildCount(); i++) {
            DefaultMutableTreeNode child =
                    (DefaultMutableTreeNode) node.getChildAt(i);

            File file = (File) child.getUserObject();

            Icon icon = file.isDirectory()
                    ? UIManager.getIcon("FileView.directoryIcon")
                    : UIManager.getIcon("FileView.fileIcon");

            JPanel item = new JPanel();
            item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
            item.setPreferredSize(new Dimension(100, 90));
            item.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            item.setBackground(Color.WHITE);

            JLabel iconLabel = new JLabel(icon);
            iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel name = new JLabel(file.getName());
            name.setAlignmentX(Component.CENTER_ALIGNMENT);

            item.add(iconLabel);
            item.add(name);

            item.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        try {
                            if (file.isDirectory()) {
                                TreePath path = new TreePath(child.getPath());
                                tree.setSelectionPath(path);
                                tree.expandPath(path);
                            } else {
                                Desktop.getDesktop().open(file);
                            }
                        } catch (Exception ex) {
                            status.setText(" Error opening file");
                        }
                    }
                }
            });

            rightPanel.add(item);
        }

        rightPanel.revalidate();
        rightPanel.repaint();
    }

    void updatePath(DefaultMutableTreeNode node) {
        File file = (File) node.getUserObject();
        pathField.setText(file.getAbsolutePath());
    }

    void createFolder() {
        TreePath path = tree.getSelectionPath();
        if (path == null) return;

        String name = JOptionPane.showInputDialog("Folder name:");
        if (name == null) return;

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) path.getLastPathComponent();
        File parent = (File) node.getUserObject();

        File f = new File(parent, name);
        if (f.mkdir()) {
            treeModel.insertNodeInto(new DefaultMutableTreeNode(f), node, node.getChildCount());
        }
    }

    void createFile() {
        TreePath path = tree.getSelectionPath();
        if (path == null) return;

        String name = JOptionPane.showInputDialog("File name:");
        if (name == null) return;

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) path.getLastPathComponent();
        File parent = (File) node.getUserObject();

        try {
            File f = new File(parent, name);
            if (f.createNewFile()) {
                treeModel.insertNodeInto(new DefaultMutableTreeNode(f), node, node.getChildCount());
            }
        } catch (Exception ignored) {}
    }

    void deleteNode() {
        TreePath path = tree.getSelectionPath();
        if (path == null) return;

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) path.getLastPathComponent();
        File f = (File) node.getUserObject();

        if (f.delete()) treeModel.removeNodeFromParent(node);
    }

    void search() {
        String key = searchField.getText().toLowerCase();
        if (key.isEmpty()) return;

        DefaultMutableTreeNode found = searchNode(root, key);
        if (found != null) {
            TreePath p = new TreePath(found.getPath());
            tree.setSelectionPath(p);
            tree.scrollPathToVisible(p);
        }
    }

    DefaultMutableTreeNode searchNode(DefaultMutableTreeNode node, String key) {
        File f = (File) node.getUserObject();
        if (f.getName().toLowerCase().contains(key)) return node;

        for (int i = 0; i < node.getChildCount(); i++) {
            DefaultMutableTreeNode found =
                    searchNode((DefaultMutableTreeNode) node.getChildAt(i), key);
            if (found != null) return found;
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new FileExplorerGUI().setVisible(true));
    }
}
