package taskrunner;

import java.util.LinkedList;
import java.util.Queue;

public class SimpleTaskRunner implements TaskRunner {
    private Queue<Task> tasks = new LinkedList<>();
    @Override
    public void executeOneTask() {
        if (hasTask()) tasks.poll().execute();
    }
    @Override
    public void addTask(Task t) { tasks.add(t); }
    @Override
    public boolean hasTask() { return !tasks.isEmpty(); }
}