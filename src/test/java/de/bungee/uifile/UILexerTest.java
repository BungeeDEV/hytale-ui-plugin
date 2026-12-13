package de.bungee.uifile;

import com.intellij.psi.tree.IElementType;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import de.bungee.uifile.lexer.UILexer;

import java.util.ArrayList;
import java.util.List;

public class UILexerTest extends BasePlatformTestCase {

    private static List<IElementType> tokens(String text) {
        UILexer lexer = new UILexer();
        lexer.start(text, 0, text.length(), 0);
        List<IElementType> result = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            if (lexer.getTokenType() != UILexer.WHITE_SPACE) {
                result.add(lexer.getTokenType());
            }
            lexer.advance();
        }
        assertEquals("token start at the end", text.length(), lexer.getTokenStart());
        return result;
    }

    public void testBlockCommentIsOneCommentToken() {
        assertEquals(List.of(UILexer.COMMENT, UILexer.COMPONENT, UILexer.LBRACE, UILexer.RBRACE),
            tokens("/* Text: \"x\"\n Anchor: (Width: 1) */ Group { }"));
    }

    public void testUnterminatedBlockCommentRunsToTheEnd() {
        assertEquals(List.of(UILexer.COMPONENT, UILexer.COMMENT), tokens("Group /* Text: \"x\";"));
    }

    public void testLineCommentAndKeywords() {
        assertEquals(List.of(UILexer.COMMENT, UILexer.PROPERTY, UILexer.COLON, UILexer.NUMBER,
                UILexer.SEMICOLON, UILexer.IDENTIFIER),
            tokens("// note\nWidth: 10; Foo"));
    }
}
