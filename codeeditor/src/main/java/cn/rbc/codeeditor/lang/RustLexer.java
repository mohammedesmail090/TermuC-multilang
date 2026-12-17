package cn.rbc.codeeditor.lang;

import cn.rbc.codeeditor.util.Lexer;
import java.io.IOException;
import java.io.Reader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Regex-based Rust lexer. */
public class RustLexer implements Lexer {
	static final String KEYWORDS = "as async await break const continue crate dyn else enum extern false fn for if impl in let loop match mod move mut pub ref return self Self static struct super trait true type unsafe use where while";
	private static final String TYPES = " i8 i16 i32 i64 i128 isize u8 u16 u32 u64 u128 usize f32 f64 bool char str ";
	// 1 newline, 2 space, 3 comment, 4 string/char, 5 number, 6 attribute, 7 macro, 8 word, 9 symbol
	private static final Pattern P = Pattern.compile(
		"(\\n)|([^\\S\\n]+)|(//[^\\n\\uFFFF]*|/\\*(?s:.*?)(?:\\*/|(?=\\uFFFF)|$))"
		+ "|(b?\"(?:\\\\(?s:.)|[^\"\\\\\\uFFFF])*\"?|'(?:\\\\[^'\\n]+|[^'\\\\\\n])')"
		+ "|(\\d\\w*(?:\\.\\d\\w*)?)|(#!?\\[[^\\]\\n]*\\])|([A-Za-z_]\\w*!(?!=))|([\\p{L}_][\\p{L}\\p{N}_]*)|((?s:.))");

	private String text = "";
	private Matcher m;
	private int length;
	private String previous = "";

	public RustLexer(Reader rd) {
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
		previous = "";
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
		if (m.group(1) != null) return NEW_LINE;
		if (m.group(2) != null) return WHITE_SPACE;
		if (m.group(3) != null) return COMMENT;
		if (m.group(4) != null) return STRING_LITERAL;
		if (m.group(5) != null) return INTEGER_LITERAL;
		if (m.group(6) != null) return DECORATOR;
		if (m.group(7) != null) return BUILTIN;
		String w = m.group();
		if (m.group(8) == null) {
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
		String before = previous;
		previous = w;
		if (w.equals("self")) return SELF;
		if ((" " + KEYWORDS + " ").contains(" " + w + " ")) return KEYWORD;
		if (TYPES.contains(" " + w + " ")) return TYPE;
		if (before.equals("fn")) return FUNCTION;
		if (Character.isUpperCase(w.charAt(0)) && !w.equals(w.toUpperCase())) return CLASSNAME;
		int p = m.end();
		while (p < text.length() && text.charAt(p) == ' ')
			p++;
		return p < text.length() && text.charAt(p) == '(' ? FUNCTION : VARIABLE;
	}
}
