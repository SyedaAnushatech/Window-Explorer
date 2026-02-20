package P22;



import java.util.*;

public class SearchIndex {
    HashMap<String, String> map = new HashMap<>();

    public void add(String name, String path) {
        map.put(name, path);
    }
}