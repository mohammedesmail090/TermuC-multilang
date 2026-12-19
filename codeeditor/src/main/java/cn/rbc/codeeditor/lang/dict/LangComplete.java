package cn.rbc.codeeditor.lang.dict;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Dictionary based completion shared by Java, Rust and Ruby. */
public abstract class LangComplete {
	public static final String METHOD = "2", FUNCTION = "3", FIELD = "5", VARIABLE = "6", CLASS = "7", MODULE = "9", KEYWORD = "14";
	private static final int MAX = 120;

	protected final Map<String, String[]> types = new HashMap<String, String[]>();
	protected final Map<String, String[]> ns = new HashMap<String, String[]>();
	protected final Map<String, String> fields = new HashMap<String, String>();
	protected final Map<String, String> alias = new HashMap<String, String>();
	protected final Set<String> classNames = new LinkedHashSet<String>();
	protected String[] globals = new String[0];
	private boolean loaded;

	protected abstract String[] chunks();
	protected abstract Map<String, String> declared(String all);
	protected abstract Pattern methodPattern();
	protected abstract Pattern classPattern();
	protected abstract String selfWord();
	protected abstract String stringType();
	protected abstract boolean parens();
	/** Type of a call on a known type when the dictionary has no return type. */
	protected String chain(String type, String name) {
		return null;
	}
	/** Candidates for an import/use line, or null if the line is not one. */
	protected List<String[]> importCandidates(String lineBefore, String input) {
		return null;
	}

	private synchronized void load() {
		if (loaded)
			return;
		loaded = true;
		StringBuilder sb = new StringBuilder();
		for (String c : chunks())
			sb.append(c);
		for (String line : sb.toString().split("\n")) {
			int a = line.indexOf('|'), b = a < 0 ? -1 : line.indexOf('|', a + 1);
			if (b < 0)
				continue;
			char k = line.charAt(0);
			String name = line.substring(a + 1, b), rest = line.substring(b + 1);
			if (k == 'C') {
				String simple = name.substring(name.lastIndexOf('.') + 1);
				if (!types.containsKey(simple)) {
					types.put(simple, rest.split(","));
					classNames.add(simple);
				}
			} else if (k == 'T') {
				types.put(name, rest.split(","));
				classNames.add(name);
			} else if (k == 'P' || k == 'N')
				ns.put(name, rest.split(","));
			else if (k == 'A')
				alias.put(name, rest);
			else if (k == 'F')
				fields.put(name, rest);
			else if (k == 'G')
				globals = rest.split(",");
		}
	}

	public void preload() {
		Thread t = new Thread(new Runnable() {
			public void run() {
				load();
			}
		});
		t.setDaemon(true);
		t.start();
	}

	// ----------------------------------------------------------------- helpers

	protected static List<String> all(Pattern p, String text, int group) {
		List<String> out = new ArrayList<String>();
		Matcher m = p.matcher(text);
		while (m.find())
			out.add(m.group(group));
		return out;
	}

	private static String simpleName(String s) {
		int lt = s.indexOf('<');
		s = lt >= 0 ? s.substring(0, lt) : s;
		return s.trim();
	}

	/** The expression that ends just before the dot at index dot. */
	static String exprBefore(String all, int dot) {
		int i = dot - 1;
		int depth = 0;
		while (i >= 0) {
			char c = all.charAt(i);
			if (c == ')' || c == ']') {
				depth++;
			} else if (c == '(' || c == '[') {
				if (depth == 0)
					break;
				depth--;
			} else if (depth > 0) {
				// inside brackets: anything goes
			} else if (c == '"' || c == '\'') {
				int j = all.lastIndexOf(c, i - 1);
				if (j < 0)
					break;
				i = j;
			} else if (!(Character.isLetterOrDigit(c) || c == '_' || c == '.' || c == '@' || c == '$' || c == '?' || c == '!' || c == '<' || c == '>' || c == ':')) {
				break;
			}
			i--;
		}
		String e = all.substring(i + 1, dot).trim();
		// "new Foo()" keeps its keyword
		int k = i;
		while (k >= 0 && all.charAt(k) == ' ')
			k--;
		if (k >= 2 && all.startsWith("new", k - 2) && (k - 3 < 0 || !Character.isLetterOrDigit(all.charAt(k - 3))))
			e = "new " + e;
		return e;
	}

	private static List<String> splitTop(String e) {
		List<String> out = new ArrayList<String>();
		int depth = 0, start = 0;
		boolean q = false;
		char qc = 0;
		for (int i = 0; i < e.length(); i++) {
			char c = e.charAt(i);
			if (q) {
				if (c == qc)
					q = false;
			} else if (c == '"' || c == '\'') {
				q = true;
				qc = c;
			} else if (c == '(' || c == '[') {
				depth++;
			} else if (c == ')' || c == ']') {
				depth--;
			} else if (c == '.' && depth == 0) {
				out.add(e.substring(start, i));
				start = i + 1;
			}
		}
		out.add(e.substring(start));
		return out;
	}

	private String[] entriesOf(String t) {
		if (t == null)
			return null;
		String real = alias.containsKey(t) ? alias.get(t) : t;
		return types.get(real);
	}

	private String returnType(String t, String name) {
		String[] ents = entriesOf(t);
		if (ents != null)
			for (String e : ents)
				if (e.startsWith(name + "(")) {
					int c = e.indexOf(':');
					if (c > 0) {
						String r = e.substring(c + 1);
						if (!r.equals("Object") && types.containsKey(r))
							return r;
					}
					break;
				}
		return chain(t, name);
	}

	private String eval(String expr, Map<String, String> vars) {
		if (expr.length() == 0)
			return null;
		char f = expr.charAt(0);
		if ((f == '"' || f == '\'') && splitTop(expr).size() == 1)
			return stringType();
		List<String> segs = splitTop(expr);
		String t = null;
		for (int i = 0; i < segs.size(); i++) {
			String seg = segs.get(i).trim();
			boolean call = seg.indexOf('(') >= 0;
			String name = simpleName(call ? seg.substring(0, seg.indexOf('(')) : seg);
			if (i == 0) {
				if (name.startsWith("new ")) {
					t = simpleName(name.substring(4));
				} else if (name.equals(selfWord())) {
					t = "$local";
				} else if (vars.containsKey(name) && vars.get(name) != null) {
					t = vars.get(name);
				} else if (i + 1 < segs.size() && fields.containsKey(name + "." + simpleName(segs.get(i + 1)))) {
					t = fields.get(name + "." + simpleName(segs.get(i + 1)));
					i++;
				} else if (types.containsKey(name) || alias.containsKey(name)) {
					t = name;
				} else if (name.length() > 0 && Character.isDigit(name.charAt(0))) {
					t = name.indexOf('.') >= 0 ? "Float" : "Integer";
				} else {
					t = null;
				}
			} else {
				t = call ? returnType(t, name) : null;
			}
		}
		return t;
	}

	private void addEntries(String[] entries, List<String[]> out) {
		if (entries == null)
			return;
		for (String e : entries) {
			int colon = e.indexOf(':');
			String n = colon > 0 ? e.substring(0, colon) : e;
			if (n.length() == 0)
				continue;
			char last = n.charAt(n.length() - 1);
			if (last == '(')
				out.add(new String[]{n.substring(0, n.length() - 1) + "()", FUNCTION});
			else if (last == '+')
				out.add(new String[]{n.substring(0, n.length() - 1), CLASS});
			else if (!parens() && Character.isLowerCase(n.charAt(0)))
				out.add(new String[]{n, METHOD});
			else
				out.add(new String[]{n, Character.isUpperCase(n.charAt(0)) && n.equals(n.toUpperCase()) ? VARIABLE : FIELD});
		}
	}

	protected boolean skipMethod(String name) {
		return false;
	}

	private List<String> localMethods(String all) {
		List<String> out = new ArrayList<String>();
		for (String n : new LinkedHashSet<String>(all(methodPattern(), all, 1)))
			if (!skipMethod(n))
				out.add(n);
		return out;
	}

	// ------------------------------------------------------------------- entry

	public List<String[]> complete(String input, CharSequence doc, int caret, String[] keywords, String[] userWords) {
		load();
		String text = doc.toString();
		if (caret > text.length())
			caret = text.length();
		int dot = input.lastIndexOf('.');
		String prefix = input.substring(dot + 1);
		String lower = prefix.toLowerCase();
		int ws = Math.max(0, caret - prefix.length());
		int ls = caret > 0 ? text.lastIndexOf('\n', caret - 1) + 1 : 0;
		String lineBefore = text.substring(ls, caret);
		List<String[]> cand = new ArrayList<String[]>();
		boolean byLength = true;
		List<String[]> imp = importCandidates(lineBefore, input);
		if (imp != null) {
			cand = imp;
		} else if (ws >= 2 && text.startsWith("::", ws - 2)) {
			// path access: std::collections::Ha, String::fr
			int e = ws - 2, s = e;
			while (s > 0 && (Character.isLetterOrDigit(text.charAt(s - 1)) || text.charAt(s - 1) == '_' || text.charAt(s - 1) == ':'))
				s--;
			String path = text.substring(s, e);
			String[] ents = ns.get(path);
			if (ents == null)
				ents = entriesOf(path);
			if (ents != null)
				addEntries(ents, cand);
			for (String w : userWords)
				cand.add(new String[]{w, FIELD});
		} else if (ws >= 1 && text.charAt(ws - 1) == '.') {
			Map<String, String> vars = declared(text);
			String t = eval(exprBefore(text, ws - 1), vars);
			if ("$local".equals(t) || t == null) {
				for (String m : localMethods(text))
					cand.add(new String[]{parens() ? m + "()" : m, parens() ? FUNCTION : METHOD});
				if (t == null)
					addEntries(entriesOf("Object"), cand);
				for (String w : userWords)
					cand.add(new String[]{w, FIELD});
			} else {
				addEntries(entriesOf(t), cand);
			}
		} else {
			byLength = false;
			Map<String, String> vars = declared(text);
			for (String v : vars.keySet())
				cand.add(new String[]{v, VARIABLE});
			for (String m : localMethods(text))
				cand.add(new String[]{parens() ? m + "()" : m, parens() ? FUNCTION : METHOD});
			for (String c : all(classPattern(), text, 1))
				cand.add(new String[]{c, CLASS});
			for (String k : keywords)
				cand.add(new String[]{k, KEYWORD});
			addEntries(globals, cand);
			for (String w : userWords)
				cand.add(new String[]{w, VARIABLE});
			if (prefix.length() > 0)
				for (String c : classNames)
					cand.add(new String[]{c, CLASS});
		}
		return rank(cand, prefix, lower, byLength);
	}

	private static List<String[]> rank(List<String[]> cand, String prefix, String lower, boolean byLength) {
		List<String[]> exact = new ArrayList<String[]>(), pre = new ArrayList<String[]>(), prei = new ArrayList<String[]>(), sub = new ArrayList<String[]>();
		Set<String> seen = new HashSet<String>();
		for (String[] c : cand) {
			String label = c[0];
			String name = label.endsWith("()") ? label.substring(0, label.length() - 2) : label;
			if (!seen.add(label))
				continue;
			String n = name.toLowerCase();
			if (name.equals(prefix))
				exact.add(c);
			else if (name.startsWith(prefix))
				pre.add(c);
			else if (n.startsWith(lower))
				prei.add(c);
			else if (lower.length() >= 2 && n.indexOf(lower) > 0)
				sub.add(c);
		}
		if (byLength) {
			Comparator<String[]> cmp = new Comparator<String[]>() {
				public int compare(String[] x, String[] y) {
					return x[0].length() - y[0].length();
				}
			};
			Collections.sort(pre, cmp);
			Collections.sort(prei, cmp);
		}
		List<String[]> out = new ArrayList<String[]>(exact);
		out.addAll(pre);
		out.addAll(prei);
		out.addAll(sub);
		while (out.size() > MAX)
			out.remove(out.size() - 1);
		if (out.size() == 1 && !out.get(0)[0].endsWith("()") && out.get(0)[0].equals(prefix))
			out.clear();
		return out;
	}
}
