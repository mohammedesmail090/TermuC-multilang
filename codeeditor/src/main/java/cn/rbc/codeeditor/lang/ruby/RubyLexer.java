package cn.rbc.codeeditor.lang.ruby;

import cn.rbc.codeeditor.util.Lexer;
import java.io.IOException;
import java.io.Reader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Regex-based Ruby lexer (no heredocs, %-literals or regex literals). */
public class RubyLexer implements Lexer {
	static final String KEYWORDS = "alias and begin BEGIN break case class def defined? do else elsif end END ensure false for if in module next nil not or redo rescue retry return super then true undef unless until when while yield";
	static final String BUILTINS = " puts print p pp require require_relative include extend prepend attr_accessor attr_reader attr_writer raise loop lambda proc gets format sprintf printf rand sleep exit private public protected catch throw ";
	// 1 newline, 2 space, 3 comment, 4 string, 5 number, 6 symbol/label, 7 @ivar/$gvar, 8 word, 9 other
	private static final Pattern P = Pattern.compile(
		"(\\n)|([^\\S\\n]+)"
		+ "|((?m:^=begin)(?s:.*?)(?:(?m:^=end)[^\\n]*|(?=\\uFFFF)|\\z)|#[^\\n\\uFFFF]*)"
		+ "|(\"(?:\\\\(?s:.)|[^\"\\\\\\uFFFF])*\"?|'(?:\\\\(?s:.)|[^'\\\\\\uFFFF])*'?)"
		+ "|(\\d[\\d_]*(?:\\.\\d[\\d_]*)?(?:[eE][+-]?\\d+)?\\w*)"
		+ "|((?<![:\\w]):[\\p{L}_][\\p{L}\\p{N}_]*[?!=]?|[\\p{L}_][\\p{L}\\p{N}_]*[?!]?:(?=[^:]))"
		+ "|(@@?\\w+|\\$\\w+)"
		+ "|([\\p{L}_][\\p{L}\\p{N}_]*(?:[?!](?!=))?)|((?s:.))");

	private String text = "";
	private Matcher m;
	private int length;
	private boolean afterDef, afterClass;

	public RubyLexer(Reader rd) {
		yyreset(rd);
	}

	@Override
	public void yyreset(Reader rd) {
		StringBuilder sb = new StringBuilder();
		char[] buf = new char[4096];
		try {
			int n;
			while ((n = rd.read(buf)) != -1)
				sb.append(buf, 0, n);
		} catch (IOException e) {
			e.printStackTrace();
		}
		text = sb.toString();
		m = P.matcher(text);
		afterDef = afterClass = false;
		length = 0;
	}

	@Override
	public int yylength() {
		return length;
	}

	@Override
	public String yytext() {
		return m.group();
	}

	@Override
	public int yylex() {
		if (!m.find() || text.charAt(m.start()) == '\uFFFF')
			return EOF;
		length = m.end() - m.start();
		if (m.group(1) != null) {
			afterDef = afterClass = false;
			return NEW_LINE;
		}
		if (m.group(2) != null) return WHITE_SPACE;
		if (m.group(3) != null) return COMMENT;
		if (m.group(4) != null) return STRING_LITERAL;
		if (m.group(5) != null) return INTEGER_LITERAL;
		if (m.group(6) != null) return DECORATOR;
		if (m.group(7) != null) return SELF;
		String w = m.group();
		if (m.group(8) == null) {
			if (w.charAt(0) != '.')
				afterDef = afterClass = false;
			switch (w.charAt(0)) {
				case '(': return LPAREN;
				case ')': return RPAREN;
				case '{': return LBRACE;
				case '}': return RBRACE;
				case '[': return LBRACK;
				case ']': return RBRACK;
				case '.': return DOT;
				case ',': return COMMA;
				case ';': return SEMICOLON;
				default: return OPERATOR;
			}
		}
		if (w.equals("self")) return SELF;
		if (w.equals("def")) {
			afterDef = true;
			return KEYWORD;
		}
		if (w.equals("class") || w.equals("module")) {
			afterClass = true;
			return KEYWORD;
		}
		if ((" " + KEYWORDS + " ").contains(" " + w + " ")) return KEYWORD;
		if (afterDef) {
			afterDef = false;
			return FUNCTION;
		}
		if (afterClass || Character.isUpperCase(w.charAt(0))) {
			afterClass = false;
			return CLASSNAME;
		}
		if (BUILTINS.contains(" " + w + " ")) return BUILTIN;
		int p = m.end();
		return p < text.length() && text.charAt(p) == '(' ? FUNCTION : VARIABLE;
	}
}
