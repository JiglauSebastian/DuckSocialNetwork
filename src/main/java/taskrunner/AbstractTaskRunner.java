package taskrunner;

public abstract class AbstractTaskRunner implements TaskRunner {
    protected TaskRunner decoratedRunner;
    public AbstractTaskRunner(TaskRunner decoratedRunner) { this.decoratedRunner = decoratedRunner; }
    @Override
    public void executeOneTask() { decoratedRunner.executeOneTask(); }
    @Override
    public void addTask(Task t) { decoratedRunner.addTask(t); }
    @Override
    public boolean hasTask() { return decoratedRunner.hasTask(); }
}