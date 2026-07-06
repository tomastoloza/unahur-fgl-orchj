package unahur.orchj.server;

import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import unahur.orchj.ast.Flow;
import unahur.orchj.ast.FlowNode;
import unahur.orchj.ast.IfElseNode;
import unahur.orchj.ast.Task;
import unahur.orchj.ast.TaskNode;
import unahur.orchj.server.llm.MockOllamaClient;

public class ExecutionEngineTest {

    private Map<String, String> agents;
    private Map<String, Task> tasks;
    private MockOllamaClient mockClient;
    private ExecutionEngine engine;

    @Before
    public void setUp() {
        agents = new HashMap<>();
        tasks = new HashMap<>();
        mockClient = new MockOllamaClient();
        engine = new ExecutionEngine(mockClient, tasks, agents);
    }

    @Test
    public void testSequentialExecution() throws Exception {
        // Setup AST
        agents.put("Dev", "Programador");
        agents.put("QA", "Revisor");

        tasks.put("T1", new Task("T1", "Dev", "Escribe codigo"));
        tasks.put("T2", new Task("T2", "QA", "Revisa codigo"));

        FlowNode root = new TaskNode("T1");
        root.setNextNode(new TaskNode("T2"));

        Flow flow = new Flow("MainFlow", root);

        // Setup Mock
        mockClient.addMockResponse("Escribe codigo", "Codigo fuente generado");
        mockClient.addMockResponse("Revisa codigo", "Codigo aprobado sin errores");

        // Execute
        List<String> logs = engine.run(flow);

        // Verify
        boolean foundT1Response = false;
        boolean foundT2Response = false;
        for (String log : logs) {
            if (log.contains("< Respuesta:\nCodigo fuente generado\n")) foundT1Response = true;
            if (log.contains("< Respuesta:\nCodigo aprobado sin errores\n")) foundT2Response = true;
        }

        assertTrue("Expected T1 response in logs", foundT1Response);
        assertTrue("Expected T2 response in logs", foundT2Response);
    }

    @Test
    public void testConditionalExecutionTrue() throws Exception {
        // Setup AST
        agents.put("Bot", "Robot");

        tasks.put("Check", new Task("Check", "Bot", "Checkea el sistema"));
        tasks.put("Fix", new Task("Fix", "Bot", "Arregla el sistema"));
        tasks.put("Pass", new Task("Pass", "Bot", "Sistema OK"));

        FlowNode root = new TaskNode("Check");
        
        FlowNode ifBranch = new TaskNode("Fix");
        FlowNode elseBranch = new TaskNode("Pass");
        
        IfElseNode ifNode = new IfElseNode("Check", "tiene_errores", ifBranch, elseBranch);
        root.setNextNode(ifNode);

        Flow flow = new Flow("ConditionalFlow", root);

        // Setup Mock
        mockClient.addMockResponse("Checkea el sistema", "Se encontraron 3 errores criticos");
        mockClient.addMockResponse("Arregla el sistema", "Errores parcheados");
        mockClient.addMockCondition("Check.tiene_errores", true); // Evalua a TRUE

        // Execute
        List<String> logs = engine.run(flow);

        // Verify
        String fullLog = String.join("\n", logs);
        assertTrue(fullLog.contains("Condición VERDADERA"));
        assertTrue(fullLog.contains("Tarea asignada: Fix"));
        assertTrue(!fullLog.contains("Tarea asignada: Pass"));
    }
}
