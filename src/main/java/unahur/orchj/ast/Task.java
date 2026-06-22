package unahur.orchj.ast;

public class Task {
    private String name;
    private String owner;
    private String prompt;

    public Task(String name, String owner, String prompt) {
        this.name = name;
        this.owner = owner;
        this.prompt = prompt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
