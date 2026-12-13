package de.bungee.uifile;

import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.codeInsight.intention.IntentionAction;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.List;

public class UISemicolonValidatorTest extends BasePlatformTestCase {

    private List<String> semicolonErrors(String text) {
        myFixture.configureByText("test.ui", text);
        return myFixture.doHighlighting(HighlightSeverity.ERROR).stream()
            .map(HighlightInfo::getDescription)
            .filter(d -> d != null && d.toLowerCase().contains("semicolon"))
            .toList();
    }

    public void testLongTupleNeedsNoSemicolonsInside() {
        StringBuilder tuple = new StringBuilder("Group {\n  Anchor: (");
        for (int i = 0; i < 40; i++) {
            if (i > 0) {
                tuple.append(", ");
            }
            tuple.append("Width: ").append(i);
        }
        tuple.append(");\n}\n");
        assertEquals(List.of(), semicolonErrors(tuple.toString()));
    }

    public void testMissingSemicolonIsStillReported() {
        assertEquals(1, semicolonErrors("Group {\n  Text: \"Hi\"\n}\n").size());
    }

    public void testCommentedOutCodeIsNotValidated() {
        assertEquals(List.of(), semicolonErrors("/* Group {\n  Text: \"Hi\"\n} */\nGroup {\n  Text: \"Hi\";\n}\n"));
    }

    public void testFixPutsTheSemicolonBeforeATrailingComment() {
        myFixture.configureByText("test.ui", "Group {\n  Text: \"Hi\" // greeting\n}\n");
        myFixture.doHighlighting();
        IntentionAction fix = myFixture.getAllQuickFixes().stream()
            .filter(a -> a.getText().toLowerCase().contains("semicolon"))
            .findFirst().orElseThrow();
        myFixture.launchAction(fix);
        myFixture.checkResult("Group {\n  Text: \"Hi\"; // greeting\n}\n");
    }
}
