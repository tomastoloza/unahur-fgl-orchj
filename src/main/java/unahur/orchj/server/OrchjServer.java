package unahur.orchj.server;

import static spark.Spark.*;
import com.google.gson.Gson;
import unahur.orchj.ast.SemanticValidator;
import unahur.orchj.ast.SemanticException;
import unahur.orchj.parser.Parser;
import unahur.orchj.parser.Scanner;

import java.io.StringReader;
import java.util.HashMap;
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

        post("/api/compile", (req, res) -> {
            res.type("application/json");
            Map<String, Object> response = new HashMap<>();
            
            try {
                // Read code from request body
                Map<String, String> body = gson.fromJson(req.body(), Map.class);
                String code = body != null ? body.get("code") : null;
                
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
                
                response.put("success", true);
                response.put("message", "Compilation successful! No errors found.");
                
            } catch (SemanticException e) {
                response.put("success", false);
                response.put("error", e.getMessage());
            } catch (Exception e) {
                response.put("success", false);
                response.put("error", e.getMessage() != null ? e.getMessage() : "Syntax or Lexical Error");
            } catch (Error e) {
                response.put("success", false);
                response.put("error", e.getMessage() != null ? e.getMessage() : "Error occurred");
            }
            
            return gson.toJson(response);
        });

        System.out.println("OrchJ Server running on http://localhost:8080");
    }
}
