package cn.rbc.codeeditor.lang.ruby;

import cn.rbc.codeeditor.lang.Language;
import cn.rbc.codeeditor.util.CharSeqReader;
import cn.rbc.codeeditor.util.Lexer;

public class LanguageRuby extends Language {
	private static Language _theOne = null;

	public static Language getInstance() {
		if (_theOne == null)
			_theOne = new LanguageRuby();
		return _theOne;
	}

	private LanguageRuby() {
		setKeywords(RubyLexer.KEYWORDS.split(" "));
	}

	@Override
	public boolean isProgLang() {
		return true;
	}

	@Override
	public Lexer newLexer(CharSeqReader reader) {
		return new RubyLexer(reader);
	}

	@Override
	public java.util.List<String> complete(String input) {
		int dot = input.lastIndexOf('.');
		String prefix = input.substring(dot + 1).toLowerCase();
		java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
		String[][] lists = dot < 0
			? new String[][]{getUserWord(), getKeywords(), "puts print p pp require require_relative include extend attr_accessor attr_reader attr_writer raise loop lambda proc gets format sprintf rand sleep exit private public protected String Integer Float Array Hash Symbol Time File Dir Struct Comparable Enumerable Kernel Math Object Class Module StandardError ArgumentError RuntimeError".split(" ")}
			: new String[][]{"each map select reject reduce inject join split length size first last push pop shift unshift sort sort_by uniq include? empty? to_s to_i to_f to_a to_h to_sym upcase downcase capitalize strip gsub sub match times upto downto each_with_index each_char each_slice keys values fetch merge nil? is_a? respond_to? freeze new class flatten compact reverse min max sum count find any? all? none? zip take drop group_by partition tally".split(" "), getUserWord()};
		for (String[] list : lists)
			for (String w : list)
				if (w.toLowerCase().startsWith(prefix))
					out.add(w);
		out.remove(input.substring(dot + 1));
		return new java.util.ArrayList<>(out);
	}

	@Override
	public java.util.List<String[]> completeItems(String input, CharSequence doc, int caret) {
		return cn.rbc.codeeditor.lang.dict.RubyComplete.get().complete(input, doc, caret, getKeywords(), getUserWord());
	}
}
