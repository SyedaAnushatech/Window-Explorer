package P22;

import P22.FileNode1;

public class FileTree1 {
    FileNode1 root;

    public FileTree1() {
        root = new FileNode1("Home", true);
        FileNode1 docs = new FileNode1("Documents", true);
        docs.children.add(new FileNode1("image.png", false));
        root.children.add(docs);
    }
}
