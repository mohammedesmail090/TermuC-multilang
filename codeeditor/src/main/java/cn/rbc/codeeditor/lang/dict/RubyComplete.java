package cn.rbc.codeeditor.lang.dict;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RubyComplete extends LangComplete {
	private static final RubyComplete ME = new RubyComplete();
	public static RubyComplete get() {
		return ME;
	}

	private static final Pattern ASSIGN = Pattern.compile("(?m)^\\s*(@{0,2}\\w+)\\s*=(?![=~>])\\s*(.+)$");
	private static final Pattern DEF = Pattern.compile("\\bdef\\s+(?:self\\.)?(\\w+[?!]?)");
	private static final Pattern CLASSDEF = Pattern.compile("\\b(?:class|module)\\s+(\\w+)");
	private static final Pattern NUM = Pattern.compile("^-?\\d[\\d_]*(\\.\\d+)?([eE][+-]?\\d+)?$");

	protected String[] chunks() {
		return RubyData.CHUNKS;
	}

	private String infer(String rhs) {
		rhs = rhs.trim();
		if (rhs.length() == 0)
			return null;
		char c = rhs.charAt(0);
		if (c == '[' || rhs.startsWith("%w") || rhs.startsWith("%i") || rhs.startsWith("Array.new"))
			return "Array";
		if (c == '{' || rhs.startsWith("Hash.new"))
			return "Hash";
		if (c == '"' || c == '\'' || rhs.startsWith("gets") || rhs.startsWith("String.new"))
			return "String";
		if (c == ':')
			return "Symbol";
		if (c == '(' && rhs.contains(".."))
			return "Range";
		if (NUM.matcher(rhs).matches())
			return rhs.contains(".") ? "Float" : "Integer";
		Matcher m = Pattern.compile("^([A-Z]\\w*)\\.(new|now|open)\\b").matcher(rhs);
		if (m.find()) {
			String t = m.group(1);
			return types.containsKey(t) ? t : "$local";
		}
		return null;
	}

	protected Map<String, String> declared(String all) {
		Map<String, String> vars = new LinkedHashMap<String, String>();
		Matcher m = ASSIGN.matcher(all);
		while (m.find()) {
			String t = infer(m.group(2));
			if (t != null || !vars.containsKey(m.group(1)))
				vars.put(m.group(1), t);
		}
		return vars;
	}

	protected Pattern methodPattern() {
		return DEF;
	}

	protected Pattern classPattern() {
		return CLASSDEF;
	}

	protected String selfWord() {
		return "self";
	}

	protected String stringType() {
		return "String";
	}

	protected boolean parens() {
		return false;
	}

	@Override
	protected String chain(String t, String name) {
		if (name.equals("to_s") || name.equals("upcase") || name.equals("downcase") || name.equals("strip") || name.equals("chomp")
				|| name.equals("capitalize") || name.equals("gsub") || name.equals("sub") || name.equals("join") || name.equals("reverse") && "String".equals(t)
				|| name.equals("inspect") || name.equals("center") || name.equals("ljust") || name.equals("rjust"))
			return "String";
		if (name.equals("to_i") || name.equals("length") || name.equals("size") || name.equals("count") || name.equals("ord") || name.equals("sum") && !"Array".equals(t))
			return "Integer";
		if (name.equals("to_f"))
			return "Float";
		if (name.equals("to_sym"))
			return "Symbol";
		if (name.equals("to_a") || name.equals("map") || name.equals("select") || name.equals("reject") || name.equals("sort") || name.equals("sort_by")
				|| name.equals("uniq") || name.equals("compact") || name.equals("flatten") || name.equals("take") || name.equals("drop")
				|| name.equals("split") || name.equals("chars") || name.equals("lines") || name.equals("keys") || name.equals("values")
				|| name.equals("filter") || name.equals("collect") || name.equals("shuffle") || name.equals("reverse") && "Array".equals(t))
			return "Array";
		if (name.equals("to_h"))
			return "Hash";
		return null;
	}
}
