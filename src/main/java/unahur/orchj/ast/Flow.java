package unahur.orchj.ast;

public class Flow {
    private String name;
    private FlowNode root;

    public Flow(String name, FlowNode root) {
        this.name = name;
        this.root = root;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FlowNode getRoot() {
        return root;
    }

    public void setRoot(FlowNode root) {
        this.root = root;
    }
}
