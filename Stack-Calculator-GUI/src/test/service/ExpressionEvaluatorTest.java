package service;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class ExpressionEvaluatorTest{
 private final ExpressionEvaluator e=new ExpressionEvaluator();
 @Test void precedenceAndParentheses(){assertEquals(30,e.evaluate("(12 + 3) * 2").value());assertEquals(14,e.evaluate("2+3*4").value());}
 @Test void unaryAndPower(){assertEquals(-8,e.evaluate("-2^3").value());assertEquals(512,e.evaluate("2^3^2").value());assertEquals(-3,e.evaluate("1+-4").value());}
 @Test void rejectsMalformedAndDivisionByZero(){assertThrows(IllegalArgumentException.class,()->e.evaluate("(2+3"));assertThrows(IllegalArgumentException.class,()->e.evaluate("2+*3"));assertThrows(ArithmeticException.class,()->e.evaluate("4/0"));}
 @Test void producesCompletePostfixAndReductionSteps() {
  var result = e.evaluate("(2 + 3) * 4");
  assertEquals("2 3 + 4 *", result.postfix());
  assertTrue(result.steps().stream().anyMatch(step -> step.action().contains("Apply operator +")));
  assertTrue(result.steps().stream().anyMatch(step -> step.action().contains("Apply operator *")));
 }
 @Test void exposesStackSteps(){var r=e.evaluate("2+3");assertFalse(r.steps().isEmpty());assertEquals(5,r.value());}
}
