package unahur.orchj.server.llm;

public interface LLMClient {
    /**
     * Generates content using the LLM.
     * @param role The system role (e.g., "You are a poet").
     * @param prompt The user prompt.
     * @return The generated text.
     */
    String generate(String role, String prompt) throws Exception;

    /**
     * Evaluates a boolean condition using the LLM.
     * @param condition The condition to evaluate (e.g., "tiene errores").
     * @param context The context text to evaluate the condition against.
     * @return true if the condition is met, false otherwise.
     */
    boolean evaluateCondition(String condition, String context) throws Exception;
}
