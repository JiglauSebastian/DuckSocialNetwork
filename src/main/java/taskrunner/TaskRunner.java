package taskrunner;
public interface TaskRunner {
    void executeOneTask();
    void addTask(Task t);
    boolean hasTask();
}
