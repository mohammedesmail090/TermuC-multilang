package cn.rbc.codeeditor.lang.dict;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JavaComplete extends LangComplete {
	private static final JavaComplete ME = new JavaComplete();
	public static JavaComplete get() {
		return ME;
	}

	private static final Pattern DECL = Pattern.compile("\\b([A-Z]\\w*)(?:<[^;(){}=]*>)?(?:\\[\\])*\\s+(\\w+)\\s*(?:=|;|,|\\)|:)");
	private static final Pattern NEW = Pattern.compile("\\b(?:var\\s+)?(\\w+)\\s*=\\s*new\\s+(\\w+)");
	private static final Pattern PRIM = Pattern.compile("\\b(?:int|long|double|float|boolean|char|byte|short)\\s+(\\w+)\\s*(?:=|;|,|\\))");
	private static final Pattern METHOD_P = Pattern.compile("\\b(\\w+)\\s*\\([^;{}()]*\\)\\s*(?:throws\\s+[\\w., ]+)?\\{");
	private static final Pattern CLASS_P = Pattern.compile("\\b(?:class|interface|enum|record)\\s+(\\w+)");
	private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([\\w.]*)$");
	private static final java.util.Set<String> NOT_METHODS = new java.util.HashSet<String>(java.util.Arrays.asList("if", "for", "while", "switch", "catch", "synchronized", "return", "new"));

	protected String[] chunks() {
		return JavaData.CHUNKS;
	}

	protected Map<String, String> declared(String all) {
		Map<String, String> vars = new LinkedHashMap<String, String>();
		Matcher m = PRIM.matcher(all);
		while (m.find())
			vars.put(m.group(1), null);
		m = DECL.matcher(all);
		while (m.find())
			vars.put(m.group(2), m.group(1));
		m = NEW.matcher(all);
		while (m.find())
			vars.put(m.group(1), m.group(2));
		return vars;
	}

	protected Pattern methodPattern() {
		return METHOD_P;
	}

	protected Pattern classPattern() {
		return CLASS_P;
	}

	protected String selfWord() {
		return "this";
	}

	protected String stringType() {
		return "String";
	}

	protected boolean parens() {
		return true;
	}

	@Override
	protected boolean skipMethod(String name) {
		return NOT_METHODS.contains(name);
	}

	@Override
	protected List<String[]> importCandidates(String lineBefore, String input) {
		Matcher m = IMPORT.matcher(lineBefore);
		if (!m.matches())
			return null;
		String tok = m.group(1);
		int d = tok.lastIndexOf('.');
		String parent = d < 0 ? "" : tok.substring(0, d);
		List<String[]> out = new ArrayList<String[]>();
		if (parent.length() == 0) {
			for (String r : new String[]{"java", "javax", "android", "androidx", "kotlin", "org", "com"})
				out.add(new String[]{r, MODULE});
			return out;
		}
		String[] ents = ns.get(parent);
		if (ents != null)
			for (String c : ents)
				out.add(new String[]{c, CLASS});
		String pre = parent + ".";
		for (String k : ns.keySet())
			if (k.startsWith(pre) && k.indexOf('.', pre.length()) < 0)
				out.add(new String[]{k.substring(pre.length()), MODULE});
		return out;
	}
}
