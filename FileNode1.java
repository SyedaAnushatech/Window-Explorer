package P22;


import java.util.*;

public class FileNode1 {
    String name;
    boolean isFolder;
    List<FileNode1> children = new ArrayList<>();

    public FileNode1(String name, boolean isFolder) {
        this.name = name;
        this.isFolder = isFolder;
    }
}
