package unahur.orchj.server;

import unahur.orchj.ast.*;
import unahur.orchj.server.llm.LLMClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExecutionEngine {
    private final LLMClient llmClient;
    private final Map<String, Task> tasks;
    private final Map<String, String> agents;
    
    private String lastOutput = "";
    private final List<String> executionLogs = new ArrayList<>();

    public ExecutionEngine(LLMClient llmClient, Map<String, Task> tasks, Map<String, String> agents) {
        this.llmClient = llmClient;
        this.tasks = tasks;
        this.agents = agents;
    }

    public List<String> run(Flow mainFlow) throws Exception {
        executionLogs.clear();
        lastOutput = "";
        
        executionLogs.add("[SISTEMA] Iniciando ejecución del flujo: " + mainFlow.getName());
        executeNode(mainFlow.getRoot());
        executionLogs.add("[SISTEMA] Ejecución completada.");
        
        return executionLogs;
    }

    private void executeNode(FlowNode node) throws Exception {
        if (node == null) return;

        if (node instanceof TaskNode) {
            TaskNode taskNode = (TaskNode) node;
            executeTask(taskNode.getTaskName());
            executeNode(taskNode.getNextNode());
            
        } else if (node instanceof IfElseNode) {
            IfElseNode ifNode = (IfElseNode) node;
            
            // Build condition string
            String conditionStr = ifNode.getConditionTask();
            if (ifNode.getConditionProperty() != null && !ifNode.getConditionProperty().isEmpty()) {
                conditionStr += "." + ifNode.getConditionProperty();
            }

            executionLogs.add("[SISTEMA] Evaluando condición: " + conditionStr);
            boolean isTrue = llmClient.evaluateCondition(conditionStr, lastOutput);
            
            if (isTrue) {
                executionLogs.add("[SISTEMA] Condición VERDADERA. Ejecutando rama 'si'.");
                executeNode(ifNode.getIfBranch());
            } else {
                executionLogs.add("[SISTEMA] Condición FALSA. Ejecutando rama 'sino'.");
                executeNode(ifNode.getElseBranch());
            }
            
            // After branching, continue with the next sequential node
            executeNode(ifNode.getNextNode());
        }
    }

    private void executeTask(String taskName) throws Exception {
        Task task = tasks.get(taskName);
        if (task == null) {
            throw new Exception("Error interno del motor: Tarea " + taskName + " no encontrada.");
        }

        String role = agents.get(task.getOwner());
        if (role == null) {
            throw new Exception("Error interno del motor: Agente responsable " + task.getOwner() + " no encontrado.");
        }

        String prompt = task.getPrompt();
        
        // Inject last output into prompt if it exists (OrchJ Context Passing)
        if (!lastOutput.isEmpty()) {
            prompt += "\n\nContexto previo:\n" + lastOutput;
        }

        executionLogs.add("[AGENTE " + task.getOwner() + " / " + role + "] Tarea asignada: " + taskName);
        executionLogs.add("> Prompt: " + prompt);
        
        // Execute LLM
        String response = llmClient.generate(role, prompt);
        
        executionLogs.add("< Respuesta:\n" + response + "\n");
        
        // Update context for next task
        this.lastOutput = response;
    }
}
