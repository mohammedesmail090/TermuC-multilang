package cn.rbc.codeeditor.view;

import java.util.HashMap;

/** Named editor palettes. */
public final class ColorSchemePreset extends ColorScheme {
	// id, dark, then: background foreground keyword function class builtin variable self string number comment type operator decorator
	private static final String[][] DATA = {
		{"vs", "1", "1E1E1E D4D4D4 569CD6 DCDCAA 4EC9B0 DCDCAA 9CDCFE 569CD6 CE9178 B5CEA8 6A9955 569CD6 D4D4D4 C586C0 C586C0 4EC9B0 9CDCFE CE9178 4FC1FF"},
		{"vsc", "1", "1E1E1E D4D4D4 569CD6 DCDCAA 4EC9B0 DCDCAA 9CDCFE 569CD6 CE9178 B5CEA8 6A9955 569CD6 D4D4D4 C586C0 C586C0 4EC9B0 9CDCFE CE9178 4FC1FF"},
		{"cb", "0", "FFFFFF 000000 00008B 000000 000000 007A33 000000 00008B 0000FF F000F0 737373 00008B FF0000 1E8020"},
		{"cbd", "1", "1E1E1E D4D4D4 569CD6 D4D4D4 D4D4D4 4EC97A D4D4D4 569CD6 6CA8FF FF6BFF 8A8A8A 569CD6 FF6B6B 6ABF4B"},
		{"atom", "1", "282C34 ABB2BF C678DD 61AFEF E5C07B 56B6C2 E06C75 BE5046 98C379 D19A66 7F848E E5C07B 56B6C2 61AFEF"},
		{"atoml", "0", "FAFAFA 383A42 A626A4 4078F2 C18401 0184BC E45649 CA1243 50A14F 986801 A0A1A7 C18401 0184BC 4078F2"},
		{"drac", "1", "282A36 F8F8F2 FF79C6 50FA7B 8BE9FD 8BE9FD F8F8F2 BD93F9 F1FA8C BD93F9 6272A4 8BE9FD FF79C6 FFB86C"},
		{"mono", "1", "272822 F8F8F2 F92672 A6E22E 66D9EF 66D9EF F8F8F2 FD971F E6DB74 AE81FF 75715E 66D9EF F92672 A6E22E"},
		{"nord", "1", "2E3440 D8DEE9 81A1C1 88C0D0 8FBCBB 5E81AC D8DEE9 B48EAD A3BE8C B48EAD 616E88 8FBCBB 81A1C1 D08770"},
		{"tokyo", "1", "1A1B26 C0CAF5 BB9AF7 7AA2F7 2AC3DE 7DCFFF C0CAF5 F7768E 9ECE6A FF9E64 565F89 2AC3DE 89DDFF E0AF68"},
		{"gruv", "1", "282828 EBDBB2 FB4934 B8BB26 FABD2F 8EC07C 83A598 D3869B B8BB26 D3869B 928374 FABD2F FE8019 8EC07C"},
		{"solar", "1", "002B36 93A1A1 859900 268BD2 B58900 2AA198 93A1A1 D33682 2AA198 D33682 586E75 B58900 859900 CB4B16"},
		{"github", "0", "FFFFFF 24292F CF222E 8250DF 953800 0550AE 24292F 0550AE 0A3069 0550AE 6E7781 953800 CF222E 8250DF"},
		{"matrix", "1", "030A03 33DD55 00FF41 7CFFB2 CCFF00 00E5A0 2FBF4F B6FF9E 9ACD32 D4FF7F 2E6B35 ADFF2F 00C853 69F0AE"},
		{"amber", "1", "0D0800 FFB000 FF8C00 FFD866 FFEA00 FFC14D E09A00 FF7043 F4C27A FFF0B3 7A5A10 FFD000 CC8400 FFAB40"},
		{"ocean", "1", "0F172A CBD5E1 38BDF8 A78BFA 34D399 22D3EE E2E8F0 F472B6 FCD34D FB923C 64748B 2DD4BF 94A3B8 F0ABFC"},
		{"cat", "1", "1E1E2E CDD6F4 CBA6F7 89B4FA F9E2AF 89DCEB F2CDCD F38BA8 A6E3A1 FAB387 6C7086 94E2D5 89DCEB F5C2E7"},
		{"rose", "1", "191724 E0DEF4 31748F EBBCBA 9CCFD8 F6C177 C4A7E7 EB6F92 F6C177 EA9A97 6E6A86 9CCFD8 908CAA C4A7E7"},
		{"ever", "1", "2D353B D3C6AA E67E80 A7C080 DBBC7F 7FBBB3 D3C6AA D699B6 83C092 D699B6 859289 DBBC7F E69875 E69875"},
		{"kana", "1", "1F1F28 DCD7BA 957FB8 7E9CD8 7AA89F 7FB4CA C8C093 E46876 98BB6C D27E99 727169 7AA89F C0A36E FFA066"},
		{"ayu", "1", "1F2430 CCCAC2 FFAD66 FFD173 73D0FF 5CCFE6 95E6CB F28779 D5FF80 DFBFFF 707A8C 5CCFE6 F29E74 E6B673"},
		{"owl", "1", "011627 D6DEEB C792EA 82AAFF FFCB8B 7FDBCA D7DBE0 FF869A ECC48D F78C6C 637777 FFCB8B 7FDBCA 82AAFF"},
		{"synth", "1", "262335 FFFFFF FEDE5D 36F9F6 FF7EDB 72F1B8 D1D5FF FE4450 FF8B39 F97E72 848BBD 36F9F6 FEDE5D 72F1B8"},
		{"ghd", "1", "0D1117 E6EDF3 FF7B72 D2A8FF FFA657 79C0FF E6EDF3 FF7B72 A5D6FF 79C0FF 8B949E FFA657 FF7B72 D2A8FF"},
	};
	private static final HashMap<String, ColorScheme> CACHE = new HashMap<>();

	private final boolean dark;
	// Code::Blocks only: red punctuation and orange character literals (0 = not used)
	private int punctuation, character;
	// Visual Studio / VS Code only: extra token classes (0 = not used)
	private boolean vsStyle;
	private int control, namespace, stream, includePath, constant;

	public boolean isVsStyle() {
		return vsStyle;
	}

	@Override
	public boolean boldKeywords() {
		return !vsStyle;
	}

	@Override
	public int getTokenColor(int token) {
		if (token == cn.rbc.codeeditor.util.Tokenizer.NOTE && punctuation != 0)
			return punctuation;
		if (token == cn.rbc.codeeditor.util.Tokenizer.SINGLE_SYMBOL_DELIMITED_B && character != 0)
			return character;
		if (vsStyle) {
			switch (token) {
				case cn.rbc.codeeditor.util.Tokenizer.CONTROL: return control;
				case cn.rbc.codeeditor.util.Tokenizer.NAMESPACE: return namespace;
				case cn.rbc.codeeditor.util.Tokenizer.STREAM: return stream;
				case cn.rbc.codeeditor.util.Tokenizer.INCLUDE_PATH: return includePath;
				case cn.rbc.codeeditor.util.Tokenizer.CONSTANT: return constant;
			}
		}
		return super.getTokenColor(token);
	}

	private ColorSchemePreset(boolean dark, String palette) {
		this.dark = dark;
		String[] h = palette.split(" ");
		int[] c = new int[h.length];
		for (int i = 0; i < h.length; i++)
			c[i] = 0xFF000000 | Integer.parseInt(h[i], 16);
		Colorable[] k = {Colorable.BACKGROUND, Colorable.FOREGROUND, Colorable.KEYWORD, Colorable.FUNCTION,
			Colorable.CLASSNAME, Colorable.BUILTIN, Colorable.VARIABLE, Colorable.SELF, Colorable.STRING,
			Colorable.NUMBER, Colorable.COMMENT, Colorable.TYPE, Colorable.OPERATOR, Colorable.DECORATOR};
		for (int i = 0; i < k.length; i++)
			setColor(k[i], c[i]);
		setColor(Colorable.NAME, c[6]);
		setColor(Colorable.NOTE, c[1]);
		setColor(Colorable.SECONDARY, c[13]);
		setColor(Colorable.BACKGROUND_PURE, dark ? 0xFF000000 : 0xFFFFFFFF);
		setColor(Colorable.CARET_BACKGROUND, c[1]);
		setColor(Colorable.CARET_FOREGROUND, c[0]);
		setColor(Colorable.CARET_DISABLED, c[10]);
		setColor(Colorable.NON_PRINTING_GLYPH, c[10]);
		setColor(Colorable.LINE_HIGHLIGHT, 0x22888888);
		setColor(Colorable.SELECTION_BACKGROUND, dark ? 0xFF404A60 : 0xFFB4D5FE);
		setColor(Colorable.SELECTION_FOREGROUND, c[1]);
		setColor(Colorable.HIGHLIGHT, 0x55888888);
		if (c.length > 14) {
			vsStyle = true;
			control = c[14];
			namespace = c[15];
			stream = c[16];
			includePath = c[17];
			constant = c[18];
		}
	}

	/** Returns null for ids that are not presets (light, dark, system). */
	public static ColorScheme get(String id) {
		ColorScheme s = CACHE.get(id);
		if (s == null)
			for (String[] d : DATA)
				if (d[0].equals(id)) {
					s = new ColorSchemePreset("1".equals(d[1]), d[2]);
					if (id.startsWith("cb")) {
						ColorSchemePreset p = (ColorSchemePreset) s;
						p.punctuation = p.dark ? 0xFFFF6B6B : 0xFFFF0000;
						p.character = p.dark ? 0xFFE5A04B : 0xFFE08000;
					}
					CACHE.put(id, s);
				}
		return s;
	}

	@Override
	public boolean isDark() {
		return dark;
	}
}
