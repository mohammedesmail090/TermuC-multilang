package cn.rbc.codeeditor.lang.dict;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RustComplete extends LangComplete {
	private static final RustComplete ME = new RustComplete();
	public static RustComplete get() {
		return ME;
	}

	private static final Pattern TYPED = Pattern.compile("\\b(\\w+)\\s*:\\s*&?(?:'\\w+\\s+)?(?:mut\\s+)?([A-Za-z_]\\w*)");
	private static final Pattern LET = Pattern.compile("\\blet\\s+(?:mut\\s+)?(\\w+)\\s*=\\s*([^;\\n]+)");
	private static final Pattern FN = Pattern.compile("\\bfn\\s+(\\w+)");
	private static final Pattern TYPEDEF = Pattern.compile("\\b(?:struct|enum|trait|type|impl)\\s+(\\w+)");
	private static final Pattern USE = Pattern.compile("^\\s*(?:pub\\s+)?use\\s+(.*)$");
	private static final Pattern NUM = Pattern.compile("^-?\\d[\\d_]*(?:\\.\\d+)?(?:[eE][+-]?\\d+)?(?:_?[iuf]\\d+|_?usize|_?isize)?$");

	protected String[] chunks() {
		return RustData.CHUNKS;
	}

	private String infer(String rhs) {
		rhs = rhs.trim();
		while (rhs.startsWith("&"))
			rhs = rhs.substring(1).trim();
		if (rhs.startsWith("mut "))
			rhs = rhs.substring(4).trim();
		if (rhs.startsWith("vec!"))
			return "Vec";
		if (rhs.startsWith("format!") || rhs.endsWith(".to_string()") || rhs.endsWith(".to_owned()"))
			return "String";
		if (rhs.startsWith("\""))
			return "str";
		if (rhs.startsWith("'"))
			return "char";
		if (rhs.equals("true") || rhs.equals("false"))
			return "bool";
		if (rhs.startsWith("Some("))
			return "Option";
		if (rhs.startsWith("Ok(") || rhs.startsWith("Err("))
			return "Result";
		if (rhs.contains(".collect::<Vec"))
			return "Vec";
		if (NUM.matcher(rhs).matches())
			return rhs.contains(".") ? "f64" : "i32";
		Matcher m = Pattern.compile("^([A-Z]\\w*)(?:<[^>]*>)?::").matcher(rhs);
		if (m.find())
			return types.containsKey(m.group(1)) ? m.group(1) : "$local";
		if (rhs.endsWith(".iter()") || rhs.endsWith(".chars()") || rhs.endsWith(".into_iter()") || rhs.endsWith(".lines()"))
			return "Iterator";
		return null;
	}

	protected Map<String, String> declared(String all) {
		Map<String, String> vars = new LinkedHashMap<String, String>();
		Matcher m = TYPED.matcher(all);
		while (m.find()) {
			String t = m.group(2);
			if (types.containsKey(t) || t.equals("Self"))
				vars.put(m.group(1), t.equals("Self") ? "$local" : t);
			else if (Character.isUpperCase(t.charAt(0)))
				vars.put(m.group(1), "$local");
			else
				vars.put(m.group(1), null);
		}
		m = LET.matcher(all);
		while (m.find()) {
			String t = infer(m.group(2));
			if (t != null || !vars.containsKey(m.group(1)))
				vars.put(m.group(1), t);
		}
		return vars;
	}

	protected Pattern methodPattern() {
		return FN;
	}

	protected Pattern classPattern() {
		return TYPEDEF;
	}

	protected String selfWord() {
		return "self";
	}

	protected String stringType() {
		return "str";
	}

	protected boolean parens() {
		return true;
	}

	@Override
	protected String chain(String t, String name) {
		if (name.equals("to_string") || name.equals("to_owned") || name.equals("to_uppercase") || name.equals("to_lowercase")
				|| name.equals("replace") || name.equals("repeat") || name.equals("format"))
			return "String";
		if (name.equals("trim") || name.equals("trim_start") || name.equals("trim_end") || name.equals("as_str"))
			return "str";
		if (name.equals("iter") || name.equals("into_iter") || name.equals("chars") || name.equals("bytes") || name.equals("lines")
				|| name.equals("split") || name.equals("split_whitespace") || name.equals("keys") || name.equals("values")
				|| name.equals("char_indices") || name.equals("windows") || name.equals("chunks"))
			return "Iterator";
		if ("Iterator".equals(t) && (name.equals("map") || name.equals("filter") || name.equals("rev") || name.equals("skip")
				|| name.equals("take") || name.equals("enumerate") || name.equals("zip") || name.equals("chain") || name.equals("peekable")
				|| name.equals("cloned") || name.equals("copied") || name.equals("skip_while") || name.equals("take_while")
				|| name.equals("step_by") || name.equals("filter_map") || name.equals("flat_map") || name.equals("inspect")))
			return "Iterator";
		if (name.equals("clone"))
			return t;
		if (name.equals("len") || name.equals("count"))
			return "i32";
		if (name.equals("entry"))
			return "Entry";
		return null;
	}

	@Override
	protected List<String[]> importCandidates(String lineBefore, String input) {
		Matcher m = USE.matcher(lineBefore);
		if (!m.matches())
			return null;
		String path = m.group(1);
		path = path.substring(Math.max(path.lastIndexOf('{'), path.lastIndexOf(',')) + 1).trim();
		int d = path.lastIndexOf("::");
		String parent = d < 0 ? "" : path.substring(0, d);
		List<String[]> out = new ArrayList<String[]>();
		if (parent.length() == 0) {
			for (String r : new String[]{"std", "core", "alloc", "crate", "self", "super"})
				out.add(new String[]{r, MODULE});
			return out;
		}
		String[] ents = ns.get(parent);
		if (ents != null) {
			for (String e : ents) {
				char last = e.charAt(e.length() - 1);
				String n = last == '(' || last == '+' ? e.substring(0, e.length() - 1) : e;
				out.add(new String[]{n, last == '+' ? CLASS : last == '(' ? FUNCTION : MODULE});
			}
		}
		return out;
	}
}
