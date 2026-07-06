package unahur.orchj.server.llm;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class OllamaClient implements LLMClient {

    private final String urlStr = "http://localhost:11434/api/generate";
    private final String model;
    private final Gson gson;

    public OllamaClient(String model) {
        this.model = model != null && !model.isEmpty() ? model : "qwen2.5:1.5b";
        this.gson = new Gson();
    }

    @Override
    public String generate(String role, String prompt) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("prompt", prompt);
        body.put("system", "Asume el siguiente rol y responde estrictamente cumpliendo sus funciones. Rol: " + role);
        body.put("stream", false);

        String jsonBody = gson.toJson(body);

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json; utf-8");
        con.setRequestProperty("Accept", "application/json");
        con.setDoOutput(true);
        con.setConnectTimeout(10000);
        con.setReadTimeout(300000); // 5 minutes

        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int status = con.getResponseCode();
        
        BufferedReader in = new BufferedReader(new InputStreamReader(
            (status >= 200 && status < 300) ? con.getInputStream() : con.getErrorStream(), 
            StandardCharsets.UTF_8
        ));
        
        StringBuilder responseContent = new StringBuilder();
        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            responseContent.append(inputLine);
        }
        in.close();

        if (status != 200) {
            throw new Exception("Ollama API Error: " + status + " " + responseContent.toString());
        }

        JsonObject jsonResponse = gson.fromJson(responseContent.toString(), JsonObject.class);
        if (jsonResponse.has("response")) {
            return jsonResponse.get("response").getAsString().trim();
        }

        throw new Exception("Unexpected response format from Ollama: " + responseContent.toString());
    }

    @Override
    public boolean evaluateCondition(String condition, String context) throws Exception {
        String prompt = "El siguiente texto es el resultado de una tarea previa:\n\n" +
                "\"\"\"" + context + "\"\"\"\n\n" +
                "Evalúa la siguiente condición basándote en el texto anterior: '" + condition + "'.\n" +
                "Responde ÚNICAMENTE con la palabra 'TRUE' si la condición se cumple, o 'FALSE' si no se cumple. " +
                "No des ninguna explicación extra ni uses signos de puntuación.";

        String response = generate("Evaluador Lógico y Objetivo", prompt).toUpperCase();
        
        return response.contains("TRUE");
    }
}
