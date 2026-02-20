package P22;


import java.util.Stack;

public class NavigationManager1 {
    Stack<String> back = new Stack<>();
    Stack<String> forward = new Stack<>();
    String current = "Home";

    public void open(String folder) {
        back.push(current);
        current = folder;
        forward.clear();
    }

    public String back() {
        if (!back.isEmpty()) {
            forward.push(current);
            current = back.pop();
        }
        return current;
    }

    public String forward() {
        if (!forward.isEmpty()) {
            back.push(current);
            current = forward.pop();
        }
        return current;
    }
}
