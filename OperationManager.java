package P22;




import java.util.*;

public class OperationManager  {
    Queue<FileOperation1> queue = new LinkedList<>();

    public void add(String t, String n) {
        queue.add(new FileOperation1(t, n));
    }
}

