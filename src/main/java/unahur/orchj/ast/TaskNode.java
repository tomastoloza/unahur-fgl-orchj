package unahur.orchj.ast;

public class TaskNode extends FlowNode {
    private String taskName;

    public TaskNode(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
}
