package ru.lanwen.verbalregex;

import org.junit.Test;

import static org.junit.Assert.*;
import static ru.lanwen.verbalregex.VerbalExpression.regex;

public class LookaroundTest {
    @Test
    public void literalLookaroundsDoNotConsumeDelimiters() {
        VerbalExpression expression = regex().lookBehind("$").digit().oneOrMore()
                .lookAhead(".").build();

        assertEquals("42", expression.getText("cost $42.00"));
        assertFalse(expression.test("cost 42.00"));
        assertFalse(expression.test("cost $42!"));
    }

    @Test
    public void negativeLookaroundsExcludeLiteralNeighbors() {
        VerbalExpression expression = regex().negativeLookBehind("+").find("id")
                .negativeLookAhead("?").build();

        assertTrue(expression.test("an id!"));
        assertFalse(expression.test("+id"));
        assertFalse(expression.test("id?"));
    }

    @Test
    public void nestedAssertionsPreserveCaptureNumbers() {
        VerbalExpression expression = regex().lookBehind(regex().digit())
                .capture().find("x").endCapture().lookAhead(regex().digit()).build();

        assertEquals("x", expression.getText("1x2", 1));
        assertFalse(expression.test("axb"));
    }

    @Test
    public void negativeAssertionsAcceptBuilders() {
        VerbalExpression expression = regex().negativeLookBehind(regex().digit())
                .find("x").negativeLookAhead(regex().digit()).build();

        assertTrue(expression.test("axb"));
        assertFalse(expression.test("1xb"));
        assertFalse(expression.test("ax2"));
    }

    @Test
    public void lookaroundModifiersStayLocal() {
        VerbalExpression.Builder suffix = regex().find("B").withAnyCase();
        VerbalExpression expression = regex().find("a").lookAhead(regex(suffix)).build();

        assertTrue(expression.test("ab"));
        assertFalse(expression.test("Ab"));
        assertFalse(regex().find("a").negativeLookAhead(suffix).build().test("ab"));
    }

    @Test
    public void nestedBuildersCanOverrideOrInheritOuterModifiers() {
        VerbalExpression.Builder exact = regex().find("A").withAnyCase(false);
        VerbalExpression expression = regex().lookBehind(exact).find("B").withAnyCase().build();

        assertTrue(expression.test("Ab"));
        assertFalse(expression.test("ab"));
        assertTrue(regex().find("a").lookAhead(regex().find("B")).withAnyCase().build().test("ab"));
        assertFalse(regex().negativeLookBehind(regex().find("A").withAnyCase()).find("b").build().test("ab"));
    }

    @Test
    public void nestedBuildersCanDisableMultilineMatching() {
        VerbalExpression expression = regex().lookAhead(regex().startOfLine().find("x")
                .searchOneLine(true)).find("x").build();

        assertTrue(expression.test("x"));
        assertFalse(expression.test("a\nx"));
    }
}
