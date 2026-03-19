package taskrunner;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PrinterTaskRunner extends AbstractTaskRunner {
    public PrinterTaskRunner(TaskRunner decoratedRunner) { super(decoratedRunner); }
    @Override
    public void executeOneTask() {
        super.executeOneTask();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        System.out.println("Task executed at: " + timestamp);
    }
}
