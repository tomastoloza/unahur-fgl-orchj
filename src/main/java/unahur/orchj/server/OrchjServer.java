package unahur.orchj.server;

import static spark.Spark.*;
import com.google.gson.Gson;
import unahur.orchj.ast.SemanticValidator;
import unahur.orchj.ast.SemanticException;
import unahur.orchj.ast.Flow;
import unahur.orchj.parser.Parser;
import unahur.orchj.parser.Scanner;
import unahur.orchj.server.llm.LLMClient;
import unahur.orchj.server.llm.OllamaClient;

import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrchjServer {
    public static void main(String[] args) {
        port(8080);
        
        // CORS configuration
        options("/*", (request, response) -> {
            String accessControlRequestHeaders = request.headers("Access-Control-Request-Headers");
            if (accessControlRequestHeaders != null) {
                response.header("Access-Control-Allow-Headers", accessControlRequestHeaders);
            }
            String accessControlRequestMethod = request.headers("Access-Control-Request-Method");
            if (accessControlRequestMethod != null) {
                response.header("Access-Control-Allow-Methods", accessControlRequestMethod);
            }
            return "OK";
        });
        
        before((request, response) -> response.header("Access-Control-Allow-Origin", "*"));

        Gson gson = new Gson();
        LLMClient llmClient = new OllamaClient("qwen2.5:1.5b"); // Usa modelo local por defecto

        post("/api/compile", (req, res) -> {
            res.type("application/json");
            Map<String, Object> response = new HashMap<>();
            
            try {
                // Read code from request body
                Map<String, Object> body = gson.fromJson(req.body(), Map.class);
                String code = body != null && body.get("code") != null ? String.valueOf(body.get("code")) : null;
                boolean isAuto = false;
                if (body != null && body.containsKey("isAuto")) {
                    Object isAutoObj = body.get("isAuto");
                    if (isAutoObj instanceof Boolean) {
                        isAuto = (Boolean) isAutoObj;
                    } else if (isAutoObj != null) {
                        isAuto = Boolean.parseBoolean(String.valueOf(isAutoObj));
                    }
                }
                
                if (code == null || code.trim().isEmpty()) {
                    response.put("success", false);
                    response.put("error", "Code is empty");
                    return gson.toJson(response);
                }

                // Clear previous state
                SemanticValidator.clear();

                // Run Parser
                Scanner scanner = new Scanner(new StringReader(code));
                Parser parser = new Parser(scanner);
                parser.parse();
                
                // If this is just an auto-compile for syntax checking, stop here
                if (isAuto) {
                    response.put("success", true);
                    response.put("message", "Compilation successful! No errors found.");
                    return gson.toJson(response);
                }

                // Otherwise, Execute!
                Map<String, Flow> flows = SemanticValidator.getFlows();
                if (flows.isEmpty()) {
                    response.put("success", true);
                    response.put("message", "Compilación exitosa, pero no hay ningún flujo para ejecutar.");
                    return gson.toJson(response);
                }

                // Ejecutamos el primer flujo que encontremos
                Flow mainFlow = flows.values().iterator().next();
                
                ExecutionEngine engine = new ExecutionEngine(
                    llmClient, 
                    SemanticValidator.getTasks(), 
                    SemanticValidator.getAgents()
                );
                
                List<String> logs = engine.run(mainFlow);

                response.put("success", true);
                response.put("message", "Ejecución completada con éxito.");
                response.put("logs", logs);
                
            } catch (SemanticException e) {
                response.put("success", false);
                response.put("error", e.getMessage());
            } catch (Exception e) {
                response.put("success", false);
                response.put("error", e.getMessage() != null ? e.getMessage() : "Syntax or Lexical Error");
                e.printStackTrace();
            } catch (Error e) {
                response.put("success", false);
                response.put("error", e.getMessage() != null ? e.getMessage() : "Error occurred");
            }
            
            return gson.toJson(response);
        });

        System.out.println("OrchJ Server running on http://localhost:8080");
    }
}
