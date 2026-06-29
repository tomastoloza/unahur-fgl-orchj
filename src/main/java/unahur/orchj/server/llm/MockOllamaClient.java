package unahur.orchj.server.llm;

import java.util.HashMap;
import java.util.Map;

public class MockOllamaClient implements LLMClient {

    private final Map<String, String> predefinedResponses = new HashMap<>();
    private final Map<String, Boolean> predefinedConditions = new HashMap<>();

    public void addMockResponse(String promptContains, String response) {
        predefinedResponses.put(promptContains, response);
    }

    public void addMockCondition(String conditionContains, boolean result) {
        predefinedConditions.put(conditionContains, result);
    }

    @Override
    public String generate(String role, String prompt) throws Exception {
        for (Map.Entry<String, String> entry : predefinedResponses.entrySet()) {
            if (prompt.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "MOCK_RESPONSE_FOR: " + prompt;
    }

    @Override
    public boolean evaluateCondition(String condition, String context) throws Exception {
        for (Map.Entry<String, Boolean> entry : predefinedConditions.entrySet()) {
            if (condition.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return false;
    }
}
