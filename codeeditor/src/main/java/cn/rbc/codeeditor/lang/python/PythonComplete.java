package cn.rbc.codeeditor.lang.python;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local Python completion: stdlib tables plus a light analysis of the current file. */
final class PythonComplete {
	// kinds follow the LSP CompletionItemKind numbers used by the popup icons
	static final String METHOD = "2", FUNCTION = "3", FIELD = "5", VARIABLE = "6", CLASS = "7", MODULE = "9", KEYWORD = "14";
	private static final int MAX = 120;

	private static boolean loaded;
	private static final Map<String, String[]> MOD = new HashMap<String, String[]>();
	private static final Map<String, String[]> CLS = new HashMap<String, String[]>();
	private static final Map<String, String[]> TYP = new HashMap<String, String[]>();
	private static String[] builtins = new String[0];
	private static final Set<String> TOP = new LinkedHashSet<String>();

	private static final String[] THIRD = ("numpy pandas requests flask django matplotlib scipy sklearn tensorflow torch cv2 PIL bs4 "
		+ "selenium sqlalchemy pytest yaml aiohttp fastapi pydantic rich click tqdm").split(" ");
	private static final String[] DECORATORS = ("property staticmethod classmethod abstractmethod dataclass lru_cache cache wraps "
		+ "contextmanager cached_property overload final total_ordering").split(" ");
	private static final String[] DUNDERS = ("__init__ __str__ __repr__ __len__ __getitem__ __setitem__ __delitem__ __iter__ __next__ "
		+ "__contains__ __call__ __enter__ __exit__ __eq__ __ne__ __lt__ __le__ __gt__ __ge__ __hash__ __bool__ __add__ __sub__ "
		+ "__mul__ __truediv__ __getattr__ __setattr__ __del__ __new__ __post_init__").split(" ");
	private static final Pattern NUMBER = Pattern.compile("^-?\\d[\\d_]*(\\.\\d*)?([eE][+-]?\\d+)?[jJ]?$");
	private static final Pattern STRING = Pattern.compile("^[rRbBfFuU]{0,2}[\"'].*");
	private static final Pattern CALL = Pattern.compile("^([A-Za-z_][\\w.]*)\\s*\\(.*");
	private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(.*)$");
	private static final Pattern FROM = Pattern.compile("^\\s*from\\s+([\\w.]+)\\s+import\\s+(.*)$");
	private static final Pattern FROM_MOD = Pattern.compile("^\\s*from\\s+([\\w.]*)$");
	private static final Pattern CLASSDEF = Pattern.compile("^\\s*class\\s+(\\w+)\\s*(\\(([^)]*)\\))?\\s*:.*");
	private static final Pattern DEFLINE = Pattern.compile("^\\s*(?:async\\s+)?def\\s+(\\w+)\\s*\\((.*)");
	private static final Pattern ASSIGN = Pattern.compile("^\\s*(\\w+)\\s*(?::\\s*([^=]+?))?\\s*=(?!=)\\s*(.*)$");
	private static final Pattern SELFASSIGN = Pattern.compile("^\\s*self\\.(\\w+)\\s*(?::\\s*([^=]+?))?\\s*=(?!=)\\s*(.*)$");
	private static final Pattern FORLINE = Pattern.compile("^\\s*(?:async\\s+)?for\\s+([\\w\\s,()]+?)\\s+in\\s.*");
	private static final Pattern WITHAS = Pattern.compile("^\\s*with\\s+(.*?)\\s+as\\s+(\\w+).*");
	private static final Pattern EXCEPTAS = Pattern.compile("^\\s*except\\s+.*\\s+as\\s+(\\w+).*");

	static final class ClassInfo {
		String name;
		int indent, body = -1;
		final Set<String> methods = new LinkedHashSet<String>();
		final Map<String, String> attrs = new LinkedHashMap<String, String>();
		final List<String> bases = new ArrayList<String>();
	}

	static final class Info {
		final Map<String, String> modules = new HashMap<String, String>();
		final Map<String, String> from = new HashMap<String, String>();
		final Map<String, ClassInfo> classes = new LinkedHashMap<String, ClassInfo>();
		final Set<String> funcs = new LinkedHashSet<String>();
		final Map<String, String> vars = new LinkedHashMap<String, String>();
		final Set<String> names = new LinkedHashSet<String>();
		ClassInfo current;
	}

	private static synchronized void load() {
		if (loaded)
			return;
		loaded = true;
		StringBuilder sb = new StringBuilder();
		for (String c : PyData.CHUNKS)
			sb.append(c);
		for (String line : sb.toString().split("\n")) {
			int a = line.indexOf('|'), b = a < 0 ? -1 : line.indexOf('|', a + 1);
			if (b < 0)
				continue;
			char k = line.charAt(0);
			String name = line.substring(a + 1, b);
			String[] mem = line.substring(b + 1).split(",");
			if (k == 'M')
				MOD.put(name, mem);
			else if (k == 'C')
				CLS.put(name, mem);
			else if (k == 'T')
				TYP.put(name, mem);
			else if (k == 'B')
				builtins = mem;
			else if (k == 'L')
				for (String m : mem)
					TOP.add(m);
		}
		for (String t : THIRD)
			TOP.add(t);
	}

	/** Warm the tables on a background thread. */
	static void preload() {
		Thread t = new Thread(new Runnable() {
			public void run() {
				load();
			}
		});
		t.setDaemon(true);
		t.start();
	}

	// ---------------------------------------------------------------- analysis

	private static int indentOf(String s) {
		int n = 0;
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == ' ')
				n++;
			else if (c == '\t')
				n += 4;
			else
				break;
		}
		return n;
	}

	private static String builtinOf(String n) {
		return TYP.containsKey(n) && !n.equals("file") && !n.equals("Pattern") && !n.equals("Match") && !n.equals("Exception") ? "b:" + n : null;
	}

	private static String qualify(Info in, String dotted) {
		int d = dotted.indexOf('.');
		String first = d < 0 ? dotted : dotted.substring(0, d);
		String rest = d < 0 ? "" : dotted.substring(d);
		if (in.modules.containsKey(first))
			return in.modules.get(first) + rest;
		if (in.from.containsKey(first))
			return in.from.get(first) + rest;
		return null;
	}

	private static String callType(Info in, String name) {
		if (in.classes.containsKey(name))
			return "l:" + name;
		String b = builtinOf(name);
		if (b != null)
			return b;
		if (name.equals("input") || name.equals("repr") || name.equals("format"))
			return "b:str";
		if (name.equals("len") || name.equals("ord"))
			return "b:int";
		if (name.equals("sorted") || name.equals("reversed"))
			return "b:list";
		if (name.equals("open"))
			return "b:file";
		String q = qualify(in, name);
		if (q == null)
			return null;
		if (q.equals("re.compile"))
			return "b:Pattern";
		if (q.equals("re.match") || q.equals("re.search") || q.equals("re.fullmatch"))
			return "b:Match";
		if (q.equals("os.getcwd") || q.equals("os.path.join") || q.equals("os.path.basename") || q.equals("os.path.dirname")
				|| q.equals("os.path.abspath") || q.equals("json.dumps") || q.equals("platform.system"))
			return "b:str";
		if (q.equals("os.listdir") || q.equals("glob.glob") || q.equals("sys.argv"))
			return "b:list";
		if (q.equals("time.time") || q.equals("random.random") || q.equals("math.sqrt"))
			return "b:float";
		if (q.equals("random.randint"))
			return "b:int";
		return CLS.containsKey(q) ? "s:" + q : null;
	}

	private static String infer(Info in, String rhs) {
		rhs = rhs.trim();
		if (rhs.length() == 0)
			return null;
		char c = rhs.charAt(0);
		if (c == '[')
			return "b:list";
		if (c == '{') {
			int colon = rhs.indexOf(':'), comma = rhs.indexOf(',');
			return rhs.startsWith("{}") || colon >= 0 && (comma < 0 || colon < comma) ? "b:dict" : "b:set";
		}
		if (c == '(')
			return rhs.indexOf(',') > 0 ? "b:tuple" : null;
		if (STRING.matcher(rhs).matches())
			return rhs.charAt(0) == 'b' || rhs.charAt(0) == 'B' ? "b:bytes" : "b:str";
		if (NUMBER.matcher(rhs).matches())
			return rhs.endsWith("j") || rhs.endsWith("J") ? "b:complex" : rhs.indexOf('.') >= 0 || rhs.indexOf('e') >= 0 ? "b:float" : "b:int";
		if (rhs.startsWith("True") || rhs.startsWith("False"))
			return "b:bool";
		Matcher m = CALL.matcher(rhs);
		if (m.matches())
			return callType(in, m.group(1));
		if (rhs.matches("\\w+"))
			return in.vars.get(rhs);
		return null;
	}

	private static String annType(Info in, String ann) {
		if (ann == null)
			return null;
		ann = ann.trim();
		int br = ann.indexOf('[');
		String base = br >= 0 ? ann.substring(0, br).trim() : ann;
		String lower = base.toLowerCase();
		if (lower.equals("list") || lower.equals("dict") || lower.equals("set") || lower.equals("tuple") || lower.equals("frozenset"))
			return "b:" + lower;
		if (base.equals("str") || base.equals("int") || base.equals("float") || base.equals("bool") || base.equals("bytes"))
			return "b:" + base;
		if (in.classes.containsKey(base))
			return "l:" + base;
		String q = qualify(in, base);
		return q != null && CLS.containsKey(q) ? "s:" + q : null;
	}

	private static Info analyse(String text, int caret) {
		Info in = new Info();
		int caretLine = 0;
		for (int i = 0; i < caret && i < text.length(); i++)
			if (text.charAt(i) == '\n')
				caretLine++;
		String[] lines = text.split("\n", -1);
		List<ClassInfo> stack = new ArrayList<ClassInfo>();
		// first pass: imports, classes, functions (whole file)
		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			String trimmed = line.trim();
			if (trimmed.length() == 0 || trimmed.charAt(0) == '#')
				continue;
			int ind = indentOf(line);
			while (!stack.isEmpty() && ind <= stack.get(stack.size() - 1).indent)
				stack.remove(stack.size() - 1);
			if (i == caretLine)
				in.current = stack.isEmpty() ? null : stack.get(stack.size() - 1);
			ClassInfo top = stack.isEmpty() ? null : stack.get(stack.size() - 1);
			if (top != null && top.body < 0)
				top.body = ind;
			Matcher m = IMPORT.matcher(line);
			if (m.matches()) {
				for (String part : m.group(1).split(",")) {
					String[] as = part.trim().split("\\s+as\\s+");
					String mod = as[0].trim();
					if (mod.length() == 0)
						continue;
					if (as.length > 1)
						in.modules.put(as[1].trim(), mod);
					else {
						int d = mod.indexOf('.');
						String root = d < 0 ? mod : mod.substring(0, d);
						in.modules.put(root, root);
					}
				}
				continue;
			}
			m = FROM.matcher(line);
			if (m.matches()) {
				String mod = m.group(1);
				String names = m.group(2).replace("(", " ").replace(")", " ");
				for (String part : names.split(",")) {
					String[] as = part.trim().split("\\s+as\\s+");
					String n = as[0].trim();
					if (n.length() == 0 || n.equals("*") || n.indexOf(' ') >= 0)
						continue;
					in.from.put(as.length > 1 ? as[1].trim() : n, mod + "." + n);
				}
				continue;
			}
			m = CLASSDEF.matcher(line);
			if (m.matches()) {
				ClassInfo ci = new ClassInfo();
				ci.name = m.group(1);
				ci.indent = ind;
				if (m.group(3) != null)
					for (String b : m.group(3).split(","))
						ci.bases.add(b.trim());
				in.classes.put(ci.name, ci);
				stack.add(ci);
				continue;
			}
			m = DEFLINE.matcher(line);
			if (m.matches()) {
				if (top != null && ind == top.body)
					top.methods.add(m.group(1) + "(");
				else
					in.funcs.add(m.group(1));
				continue;
			}
			if (top != null) {
				m = SELFASSIGN.matcher(line);
				if (m.matches()) {
					String t = m.group(2) != null ? annType(in, m.group(2)) : infer(in, m.group(3));
					top.attrs.put(m.group(1), t == null ? "" : t);
					continue;
				}
				if (ind == top.body) {
					m = ASSIGN.matcher(line);
					if (m.matches()) {
						String t = m.group(2) != null ? annType(in, m.group(2)) : infer(in, m.group(3));
						top.attrs.put(m.group(1), t == null ? "" : t);
					}
				}
			}
		}
		// second pass: variables before the caret and the parameters of the enclosing def
		int ref = Math.min(caretLine, lines.length - 1);
		int refIndent = ref >= 0 ? indentOf(lines[ref]) : 0;
		for (int i = 0; i <= ref; i++) {
			String line = lines[i];
			if (line.trim().length() == 0)
				continue;
			Matcher m = ASSIGN.matcher(line);
			if (m.matches() && !line.trim().startsWith("def ")) {
				String t = m.group(2) != null ? annType(in, m.group(2)) : infer(in, m.group(3));
				in.vars.put(m.group(1), t);
				in.names.add(m.group(1));
				continue;
			}
			m = FORLINE.matcher(line);
			if (m.matches()) {
				for (String n : m.group(1).replace("(", " ").replace(")", " ").split(","))
					if (n.trim().matches("\\w+"))
						in.names.add(n.trim());
				continue;
			}
			m = WITHAS.matcher(line);
			if (m.matches()) {
				in.vars.put(m.group(2), m.group(1).trim().startsWith("open(") ? "b:file" : null);
				in.names.add(m.group(2));
				continue;
			}
			m = EXCEPTAS.matcher(line);
			if (m.matches()) {
				in.vars.put(m.group(1), "b:Exception");
				in.names.add(m.group(1));
			}
		}
		for (int i = ref; i >= 0; i--) {
			String line = lines[i];
			Matcher m = DEFLINE.matcher(line);
			if (m.matches() && indentOf(line) < refIndent) {
				String params = m.group(2);
				int close = params.lastIndexOf(')');
				if (close >= 0)
					params = params.substring(0, close);
				for (String p : params.split(",")) {
					p = p.trim();
					while (p.startsWith("*"))
						p = p.substring(1);
					if (p.length() == 0)
						continue;
					String ann = null;
					int colon = p.indexOf(':');
					if (colon >= 0) {
						ann = p.substring(colon + 1);
						int eq = ann.indexOf('=');
						if (eq >= 0)
							ann = ann.substring(0, eq);
						p = p.substring(0, colon);
					}
					int eq = p.indexOf('=');
					if (eq >= 0)
						p = p.substring(0, eq);
					p = p.trim();
					if (p.matches("\\w+") && !p.equals("self") && !p.equals("cls")) {
						in.names.add(p);
						String t = annType(in, ann);
						if (t != null)
							in.vars.put(p, t);
					}
				}
				break;
			}
		}
		return in;
	}

	// ------------------------------------------------------------- resolution

	private static String rootType(Info in, String name) {
		if ((name.equals("self") || name.equals("cls")) && in.current != null)
			return "l:" + in.current.name;
		if (in.vars.containsKey(name) && in.vars.get(name) != null)
			return in.vars.get(name);
		if (in.modules.containsKey(name))
			return "m:" + in.modules.get(name);
		if (in.from.containsKey(name)) {
			String q = in.from.get(name);
			if (MOD.containsKey(q))
				return "m:" + q;
			return CLS.containsKey(q) ? "s:" + q : null;
		}
		if (in.classes.containsKey(name))
			return "l:" + name;
		String b = builtinOf(name);
		if (b != null)
			return b;
		return TOP.contains(name) ? "m:" + name : null;
	}

	private static boolean has(String[] arr, String entry) {
		if (arr == null)
			return false;
		for (String e : arr)
			if (e.equals(entry))
				return true;
		return false;
	}

	private static String memberType(Info in, String t, String p) {
		if (t == null)
			return null;
		if (t.startsWith("m:")) {
			String mod = t.substring(2);
			if (MOD.containsKey(mod + "." + p))
				return "m:" + mod + "." + p;
			if (has(MOD.get(mod), p + "+") && CLS.containsKey(mod + "." + p))
				return "s:" + mod + "." + p;
			return null;
		}
		if (t.startsWith("l:")) {
			ClassInfo ci = in.classes.get(t.substring(2));
			String a = ci == null ? null : ci.attrs.get(p);
			return a == null || a.length() == 0 ? null : a;
		}
		return null;
	}

	private static void collectLocal(Info in, ClassInfo ci, List<String[]> out, Set<String> seen, int depth) {
		if (ci == null || depth > 4)
			return;
		for (String m : ci.methods)
			if (seen.add(m))
				out.add(new String[]{m.substring(0, m.length() - 1) + "()", METHOD});
		for (String a : ci.attrs.keySet())
			if (seen.add(a))
				out.add(new String[]{a, FIELD});
		for (String b : ci.bases)
			collectLocal(in, in.classes.get(b), out, seen, depth + 1);
	}

	private static void addEntries(String[] entries, List<String[]> out, boolean importing) {
		if (entries == null)
			return;
		for (String e : entries) {
			if (e.length() == 0)
				continue;
			char last = e.charAt(e.length() - 1);
			String n = last == '(' || last == '+' || last == '.' ? e.substring(0, e.length() - 1) : e;
			if (n.length() == 0)
				continue;
			if (importing)
				out.add(new String[]{n, last == '+' ? CLASS : last == '(' ? FUNCTION : last == '.' ? MODULE : VARIABLE});
			else if (last == '(')
				out.add(new String[]{n + "()", FUNCTION});
			else if (last == '+')
				out.add(new String[]{n + "()", CLASS});
			else
				out.add(new String[]{n, last == '.' ? MODULE : VARIABLE});
		}
	}

	private static List<String[]> membersOf(Info in, String t) {
		List<String[]> out = new ArrayList<String[]>();
		if (t == null) {
			// unknown object: the commonest methods plus every name used in the file
			addEntries(TYP.get("str"), out, false);
			addEntries(TYP.get("list"), out, false);
			addEntries(TYP.get("dict"), out, false);
			return out;
		}
		if (t.startsWith("m:"))
			addEntries(MOD.get(t.substring(2)), out, false);
		else if (t.startsWith("s:"))
			addEntries(CLS.get(t.substring(2)), out, false);
		else if (t.startsWith("b:"))
			addEntries(TYP.get(t.substring(2)), out, false);
		else if (t.startsWith("l:"))
			collectLocal(in, in.classes.get(t.substring(2)), out, new HashSet<String>(), 0);
		return out;
	}

	// ------------------------------------------------------------------ entry

	/** input is the text before the caret that belongs to the word, e.g. "os.pa" or "pri". */
	static List<String[]> complete(String input, CharSequence doc, int caret, String[] keywords, String[] userWords) {
		load();
		int dot = input.lastIndexOf('.');
		String prefix = input.substring(dot + 1);
		String lower = prefix.toLowerCase();
		String all = doc.toString();
		int ls = caret > 0 && caret <= all.length() ? all.lastIndexOf('\n', caret - 1) + 1 : 0;
		String before = caret <= all.length() ? all.substring(ls, caret) : "";
		List<String[]> cand = new ArrayList<String[]>();
		boolean byLength = false;
		Matcher m;
		if ((m = FROM.matcher(before)).matches()) {
			addEntries(MOD.get(m.group(1)), cand, true);
			byLength = true;
		} else if ((m = FROM_MOD.matcher(before)).matches() || (m = IMPORT.matcher(before)).matches()) {
			byLength = true;
			String tok = input;
			String parent = tok.indexOf('.') < 0 ? "" : tok.substring(0, tok.lastIndexOf('.') + 1);
			for (String name : new java.util.TreeSet<String>(MOD.keySet())) {
				if (name.startsWith(parent) && name.indexOf('.', parent.length()) < 0)
					cand.add(new String[]{name.substring(parent.length()), MODULE});
			}
			if (parent.length() == 0)
				for (String n : TOP)
					if (!MOD.containsKey(n))
						cand.add(new String[]{n, MODULE});
		} else if (before.matches("^\\s*@\\w*$")) {
			for (String d : DECORATORS)
				cand.add(new String[]{d, FUNCTION});
		} else if (before.matches("^\\s*def\\s+__\\w*$") || before.matches("^\\s+def\\s+\\w*$") && prefix.startsWith("_")) {
			for (String d : DUNDERS)
				cand.add(new String[]{d + "()", METHOD});
		} else {
			Info in = analyse(all, caret);
			if (dot >= 0) {
				String chain = input.substring(0, dot);
				String t;
				if (chain.length() == 0) {
					// literal before the dot: "abc".  [1].  {}.
					int p = caret - prefix.length() - 2;
					char c = p >= 0 && p < all.length() ? all.charAt(p) : ' ';
					t = c == '"' || c == '\'' ? "b:str" : c == ']' ? "b:list" : c == '}' ? "b:dict" : null;
				} else {
					String[] parts = chain.split("\\.");
					t = rootType(in, parts[0]);
					for (int i = 1; i < parts.length; i++)
						t = memberType(in, t, parts[i]);
				}
				cand = membersOf(in, t);
				if (t == null)
					for (String w : userWords)
						cand.add(new String[]{w, FIELD});
			} else {
				for (String n : in.names)
					cand.add(new String[]{n, VARIABLE});
				for (String f : in.funcs)
					cand.add(new String[]{f + "()", FUNCTION});
				for (String c : in.classes.keySet())
					cand.add(new String[]{c + "()", CLASS});
				for (String a : in.modules.keySet())
					cand.add(new String[]{a, MODULE});
				for (String a : in.from.keySet()) {
					String q = in.from.get(a);
					cand.add(new String[]{CLS.containsKey(q) ? a + "()" : a, CLS.containsKey(q) ? CLASS : MOD.containsKey(q) ? MODULE : FUNCTION});
				}
				for (String k : keywords)
					cand.add(new String[]{k, KEYWORD});
				addEntries(builtins, cand, false);
				for (String w : userWords)
					cand.add(new String[]{w, VARIABLE});
				if (in.current != null)
					cand.add(new String[]{"self", VARIABLE});
			}
		}
		// ranking: exact match, then names starting with the text (shortest first for modules), then names containing it
		if (dot >= 0)
			byLength = true;
		List<String[]> exact = new ArrayList<String[]>(), pre = new ArrayList<String[]>(), prei = new ArrayList<String[]>(), sub = new ArrayList<String[]>();
		Set<String> seen = new HashSet<String>();
		boolean underscore = prefix.startsWith("_");
		for (String[] c : cand) {
			String label = c[0];
			String name = label.endsWith("()") ? label.substring(0, label.length() - 2) : label;
			if (!underscore && name.startsWith("_") && !name.startsWith("__init__"))
				continue;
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
			java.util.Comparator<String[]> cmp = new java.util.Comparator<String[]>() {
				public int compare(String[] x, String[] y) {
					return x[0].length() - y[0].length();
				}
			};
			java.util.Collections.sort(pre, cmp);
			java.util.Collections.sort(prei, cmp);
		}
		List<String[]> out = new ArrayList<String[]>(exact);
		out.addAll(pre);
		out.addAll(prei);
		out.addAll(sub);
		while (out.size() > MAX)
			out.remove(out.size() - 1);
		// nothing left to offer when the only match is the word already typed
		if (out.size() == 1 && !out.get(0)[0].endsWith("()") && out.get(0)[0].equals(prefix))
			out.clear();
		return out;
	}
}
