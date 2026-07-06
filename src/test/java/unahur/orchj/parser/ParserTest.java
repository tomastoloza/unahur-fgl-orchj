package unahur.orchj.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.FileReader;
import unahur.orchj.ast.SemanticValidator;
import unahur.orchj.ast.SemanticException;

public class ParserTest {
    
    private void parseFile(String filePath) throws Exception {
        SemanticValidator.clear();
        Scanner scanner = new Scanner(new FileReader(filePath));
        Parser parser = new Parser(scanner);
        parser.parse();
    }

    @Test
    public void testValidProgram() {
        try {
            parseFile("src/test/resources/prog1_ok.txt");
            assertTrue("Should parse without exceptions", true);
        } catch (Exception e) {
            fail("Failed with exception: " + e.getMessage());
        }
    }

    @Test
    public void testValidConditional() {
        try {
            parseFile("src/test/resources/prog4_cond_ok.txt");
            assertTrue("Should parse without exceptions", true);
        } catch (Exception e) {
            fail("Failed with exception: " + e.getMessage());
        }
    }

    @Test
    public void testSyntaxError() {
        boolean failed = false;
        try {
            parseFile("src/test/resources/prog2_err_sint.txt");
        } catch (Exception e) {
            failed = true;
        }
        assertTrue("Should throw a syntax error exception", failed);
    }

    @Test
    public void testSemanticError() {
        boolean failed = false;
        try {
            parseFile("src/test/resources/prog3_err_sem.txt");
        } catch (SemanticException e) {
            failed = true;
            assertTrue("Semantic error message should mention QA", e.getMessage().contains("QA"));
        } catch (Exception e) {
            fail("Expected SemanticException, but got " + e.getClass().getSimpleName());
        }
        assertTrue("Should throw a semantic exception", failed);
    }

    @Test
    public void testSemanticErrorUndeclaredTaskInFlow() {
        try {
            parseFile("src/test/resources/prog5_err_sem_task_flow.txt");
            fail("Expected SemanticException because TareaInexistente is not declared");
        } catch (SemanticException e) {
            assertTrue("Error message should mention task referenced in flow was not declared", 
                e.getMessage().contains("referenced in flow was not declared"));
        } catch (Exception e) {
            fail("Expected SemanticException, but got " + e.getClass().getSimpleName());
        }
    }

    @Test
    public void testSemanticErrorUndeclaredConditionTask() {
        try {
            parseFile("src/test/resources/prog6_err_sem_cond_task.txt");
            fail("Expected SemanticException because TareaInexistente in condition is not declared");
        } catch (SemanticException e) {
            assertTrue("Error message should mention task in condition was not declared", 
                e.getMessage().contains("The task in condition 'TareaInexistente' was not declared"));
        } catch (Exception e) {
            fail("Expected SemanticException, but got " + e.getClass().getSimpleName());
        }
    }

    @Test
    public void testParserAgentWithProperties() {
        try {
            parseFile("src/test/resources/prog7_agent_props.txt");
            assertTrue("Should parse agent with rol and modelo successfully", true);
        } catch (Exception e) {
            fail("Failed with exception: " + e.getMessage());
        }
    }

    @Test
    public void testParserEmptyFlowAndBlocks() {
        try {
            parseFile("src/test/resources/prog8_empty_blocks.txt");
            assertTrue("Should parse empty flow and empty condition blocks successfully", true);
        } catch (Exception e) {
            fail("Failed with exception: " + e.getMessage());
        }
    }

    @Test
    public void testLexicalError() {
        try {
            parseFile("src/test/resources/prog9_err_lex.txt");
            fail("Expected SemanticException due to lexical error '@'");
        } catch (SemanticException e) {
            assertTrue("Error message should mention Lexical error", 
                e.getMessage().contains("Lexical error"));
        } catch (Exception e) {
            fail("Expected SemanticException, but got " + e.getClass().getSimpleName());
        }
    }

    @Test
    public void testAllFeaturesOk() {
        try {
            parseFile("src/test/resources/prog10_all_features_ok.txt");
            assertTrue("Should parse all features together successfully", true);
        } catch (Exception e) {
            fail("Failed with exception: " + e.getMessage());
        }
    }
}
