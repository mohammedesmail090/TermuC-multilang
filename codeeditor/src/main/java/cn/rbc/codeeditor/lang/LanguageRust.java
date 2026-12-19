package cn.rbc.codeeditor.lang;

import cn.rbc.codeeditor.util.CharSeqReader;
import cn.rbc.codeeditor.util.Lexer;

public class LanguageRust extends Language {
	private static Language _theOne = null;

	public static Language getInstance() {
		if (_theOne == null)
			_theOne = new LanguageRust();
		return _theOne;
	}

	private LanguageRust() {
		setKeywords(RustLexer.KEYWORDS.split(" "));
	}

	@Override
	public boolean isProgLang() {
		return true;
	}

	@Override
	public Lexer newLexer(CharSeqReader reader) {
		return new RustLexer(reader);
	}

	@Override
	public java.util.List<String> complete(String input) {
		int dot = input.lastIndexOf('.');
		String prefix = input.substring(dot + 1).toLowerCase();
		java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
		String[][] lists = dot < 0
			? new String[][]{getUserWord(), getKeywords(), "String Vec Option Some None Result Ok Err Box HashMap HashSet i32 i64 u8 u32 u64 usize f32 f64 bool char str println!() print!() format!() vec![] panic!() assert!() assert_eq!()".split(" ")}
			: new String[][]{"len() is_empty() push() pop() insert() remove() get() contains() iter() map() filter() collect() sum() unwrap() expect() is_some() is_none() is_ok() to_string() to_owned() clone() parse() trim() split() chars() as_str() read_line()".split(" "), getUserWord()};
		for (String[] list : lists)
			for (String w : list)
				if (w.toLowerCase().startsWith(prefix))
					out.add(w);
		out.remove(input.substring(dot + 1));
		return new java.util.ArrayList<>(out);
	}

	@Override
	public java.util.List<String[]> completeItems(String input, CharSequence doc, int caret) {
		return cn.rbc.codeeditor.lang.dict.RustComplete.get().complete(input, doc, caret, getKeywords(), getUserWord());
	}
}
