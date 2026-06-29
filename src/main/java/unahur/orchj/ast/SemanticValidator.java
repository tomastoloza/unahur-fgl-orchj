package unahur.orchj.ast;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

public class SemanticValidator {
    private static final Map<String, String> agents = new HashMap<>(); // name -> role
    private static final Map<String, Task> tasks = new HashMap<>(); // name -> Task
    private static final Map<String, Flow> flows = new HashMap<>();

    private SemanticValidator() {
        // Hide utility class constructor
    }

    public static void clear() {
        agents.clear();
        tasks.clear();
        flows.clear();
    }

    public static Map<String, String> getAgents() {
        return agents;
    }

    public static Map<String, Task> getTasks() {
        return tasks;
    }

    public static Map<String, Flow> getFlows() {
        return flows;
    }

    public static void registerAgent(String name, String role) {
        agents.put(name, role);
    }

    public static void registerTask(String name, String owner, String prompt) {
        tasks.put(name, new Task(name, owner, prompt));
    }

    public static void registerFlow(String name, Flow flow) {
        flows.put(name, flow);
    }

    public static void validate() {
        // Validar tareas: los responsables deben existir
        for (Task t : tasks.values()) {
            if (!agents.containsKey(t.getOwner())) {
                throw new SemanticException("Semantic Error: The agent owner '" + t.getOwner() + "' in task '" + t.getName() + "' was not declared.");
            }
        }

        // Validar flujos: las tareas en el flujo deben existir
        for (Map.Entry<String, Flow> entry : flows.entrySet()) {
            Flow f = entry.getValue();
            Set<String> visited = new HashSet<>();
            validateFlowNode(f.getRoot(), visited);
        }
    }

    private static void validateFlowNode(FlowNode node, Set<String> visited) {
        if (node == null) return;

        if (node instanceof TaskNode) {
            TaskNode nt = (TaskNode) node;
            if (!tasks.containsKey(nt.getTaskName())) {
                throw new SemanticException("Semantic Error: The task '" + nt.getTaskName() + "' referenced in flow was not declared.");
            }
            /*if (visited.contains(nt.getTaskName())) {
                throw new SemanticException("Semantic Error: Infinite cycle detected involving task '" + nt.getTaskName() + "'.");
            }*/
            visited.add(nt.getTaskName());
            validateFlowNode(nt.getNextNode(), visited);
            visited.remove(nt.getTaskName()); // backtrack for other paths
        } else if (node instanceof IfElseNode) {
            IfElseNode nss = (IfElseNode) node;
            if (!tasks.containsKey(nss.getConditionTask())) {
                throw new SemanticException("Semantic Error: The task in condition '" + nss.getConditionTask() + "' was not declared.");
            }
            validateFlowNode(nss.getIfBranch(), visited);
            validateFlowNode(nss.getElseBranch(), visited);
            validateFlowNode(nss.getNextNode(), visited);
        }
    }
}
