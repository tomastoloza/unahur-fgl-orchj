package unahur.orchj.ast;

public abstract class FlowNode {
    private FlowNode nextNode;

    public FlowNode getNextNode() {
        return nextNode;
    }

    public void setNextNode(FlowNode nextNode) {
        this.nextNode = nextNode;
    }

    public void setNextLast(FlowNode next) {
        if (this.nextNode == null) {
            this.nextNode = next;
        } else {
            this.nextNode.setNextLast(next);
        }
    }
}
