package unahur.orchj.ast;

public class IfElseNode extends FlowNode {
    private String conditionTask;
    private String conditionProperty;
    private FlowNode ifBranch;
    private FlowNode elseBranch;

    public IfElseNode(String conditionTask, String conditionProperty, FlowNode ifBranch, FlowNode elseBranch) {
        this.conditionTask = conditionTask;
        this.conditionProperty = conditionProperty;
        this.ifBranch = ifBranch;
        this.elseBranch = elseBranch;
    }

    public String getConditionTask() {
        return conditionTask;
    }

    public void setConditionTask(String conditionTask) {
        this.conditionTask = conditionTask;
    }

    public String getConditionProperty() {
        return conditionProperty;
    }

    public void setConditionProperty(String conditionProperty) {
        this.conditionProperty = conditionProperty;
    }

    public FlowNode getIfBranch() {
        return ifBranch;
    }

    public void setIfBranch(FlowNode ifBranch) {
        this.ifBranch = ifBranch;
    }

    public FlowNode getElseBranch() {
        return elseBranch;
    }

    public void setElseBranch(FlowNode elseBranch) {
        this.elseBranch = elseBranch;
    }
}
