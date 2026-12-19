package cn.rbc.termuc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** File and folder icons from the Material Icon Theme (MIT license, see LICENSES/). */
final class FileIcons {
	private static final Map<String, Integer> E = new HashMap<String, Integer>();   // extension
	private static final Map<String, Integer> N = new HashMap<String, Integer>();   // whole file name
	private static final Map<String, Integer> F = new HashMap<String, Integer>();   // folder name
	private static final Set<Integer> FOLDERS = new HashSet<Integer>();
	static {
		E.put("7z", R.drawable.mi_zip);
		E.put("apk", R.drawable.mi_android);
		E.put("asm", R.drawable.mi_assembly);
		E.put("avi", R.drawable.mi_video);
		E.put("bash", R.drawable.mi_console);
		E.put("bat", R.drawable.mi_console);
		E.put("bmp", R.drawable.mi_image);
		E.put("bz2", R.drawable.mi_zip);
		E.put("c", R.drawable.mi_c);
		E.put("c++", R.drawable.mi_cpp);
		E.put("cc", R.drawable.mi_cpp);
		E.put("cfg", R.drawable.mi_settings);
		E.put("cjs", R.drawable.mi_javascript);
		E.put("class", R.drawable.mi_javaclass);
		E.put("cmake", R.drawable.mi_cmake);
		E.put("cmd", R.drawable.mi_console);
		E.put("conf", R.drawable.mi_settings);
		E.put("cpp", R.drawable.mi_cpp);
		E.put("cs", R.drawable.mi_csharp);
		E.put("css", R.drawable.mi_css);
		E.put("csv", R.drawable.mi_table);
		E.put("cxx", R.drawable.mi_cpp);
		E.put("dart", R.drawable.mi_dart);
		E.put("db", R.drawable.mi_database);
		E.put("doc", R.drawable.mi_word);
		E.put("docx", R.drawable.mi_word);
		E.put("env", R.drawable.mi_tune);
		E.put("erb", R.drawable.mi_ruby);
		E.put("ex", R.drawable.mi_elixir);
		E.put("exs", R.drawable.mi_elixir);
		E.put("fish", R.drawable.mi_console);
		E.put("flac", R.drawable.mi_audio);
		E.put("gif", R.drawable.mi_image);
		E.put("go", R.drawable.mi_go);
		E.put("gradle", R.drawable.mi_gradle);
		E.put("gz", R.drawable.mi_zip);
		E.put("h", R.drawable.mi_h);
		E.put("hh", R.drawable.mi_hpp);
		E.put("hpp", R.drawable.mi_hpp);
		E.put("hs", R.drawable.mi_haskell);
		E.put("htm", R.drawable.mi_html);
		E.put("html", R.drawable.mi_html);
		E.put("hxx", R.drawable.mi_hpp);
		E.put("ico", R.drawable.mi_image);
		E.put("ini", R.drawable.mi_settings);
		E.put("ipynb", R.drawable.mi_jupyter);
		E.put("jar", R.drawable.mi_jar);
		E.put("java", R.drawable.mi_java);
		E.put("jpeg", R.drawable.mi_image);
		E.put("jpg", R.drawable.mi_image);
		E.put("js", R.drawable.mi_javascript);
		E.put("json", R.drawable.mi_json);
		E.put("jsonc", R.drawable.mi_json);
		E.put("jsx", R.drawable.mi_react);
		E.put("kt", R.drawable.mi_kotlin);
		E.put("kts", R.drawable.mi_kotlin);
		E.put("less", R.drawable.mi_less);
		E.put("lock", R.drawable.mi_lock);
		E.put("log", R.drawable.mi_log);
		E.put("lua", R.drawable.mi_lua);
		E.put("md", R.drawable.mi_markdown);
		E.put("mdx", R.drawable.mi_mdx);
		E.put("mjs", R.drawable.mi_javascript);
		E.put("mk", R.drawable.mi_makefile);
		E.put("mkv", R.drawable.mi_video);
		E.put("mov", R.drawable.mi_video);
		E.put("mp3", R.drawable.mi_audio);
		E.put("mp4", R.drawable.mi_video);
		E.put("ogg", R.drawable.mi_video);
		E.put("pdf", R.drawable.mi_pdf);
		E.put("php", R.drawable.mi_php);
		E.put("pl", R.drawable.mi_prolog);
		E.put("png", R.drawable.mi_image);
		E.put("ppt", R.drawable.mi_powerpoint);
		E.put("pptx", R.drawable.mi_powerpoint);
		E.put("properties", R.drawable.mi_settings);
		E.put("proto", R.drawable.mi_proto);
		E.put("ps1", R.drawable.mi_powershell);
		E.put("py", R.drawable.mi_python);
		E.put("pyi", R.drawable.mi_python);
		E.put("pyw", R.drawable.mi_python);
		E.put("r", R.drawable.mi_r);
		E.put("rar", R.drawable.mi_zip);
		E.put("rb", R.drawable.mi_ruby);
		E.put("rs", R.drawable.mi_rust);
		E.put("s", R.drawable.mi_assembly);
		E.put("sass", R.drawable.mi_sass);
		E.put("scala", R.drawable.mi_scala);
		E.put("scss", R.drawable.mi_sass);
		E.put("sh", R.drawable.mi_console);
		E.put("sql", R.drawable.mi_database);
		E.put("sqlite", R.drawable.mi_database);
		E.put("svelte", R.drawable.mi_svelte);
		E.put("svg", R.drawable.mi_svg);
		E.put("swift", R.drawable.mi_swift);
		E.put("tar", R.drawable.mi_zip);
		E.put("toml", R.drawable.mi_toml);
		E.put("ts", R.drawable.mi_typescript);
		E.put("tsx", R.drawable.mi_react_ts);
		E.put("txt", R.drawable.mi_document);
		E.put("vb", R.drawable.mi_visualstudio);
		E.put("vue", R.drawable.mi_vue);
		E.put("wasm", R.drawable.mi_webassembly);
		E.put("wav", R.drawable.mi_audio);
		E.put("webp", R.drawable.mi_image);
		E.put("xls", R.drawable.mi_table);
		E.put("xlsx", R.drawable.mi_table);
		E.put("xml", R.drawable.mi_xml);
		E.put("xsl", R.drawable.mi_xml);
		E.put("xz", R.drawable.mi_zip);
		E.put("yaml", R.drawable.mi_yaml);
		E.put("yml", R.drawable.mi_yaml);
		E.put("zig", R.drawable.mi_zig);
		E.put("zip", R.drawable.mi_zip);
		E.put("zsh", R.drawable.mi_console);
		N.put(".gitattributes", R.drawable.mi_git);
		N.put(".gitignore", R.drawable.mi_git);
		N.put("androidmanifest.xml", R.drawable.mi_android);
		N.put("cmakelists.txt", R.drawable.mi_cmake);
		N.put("docker-compose.yml", R.drawable.mi_docker);
		N.put("dockerfile", R.drawable.mi_docker);
		N.put("gemfile", R.drawable.mi_gemfile);
		N.put("gradle.properties", R.drawable.mi_gradle);
		N.put("gradlew", R.drawable.mi_gradle);
		N.put("license", R.drawable.mi_license);
		N.put("license.md", R.drawable.mi_license);
		N.put("makefile", R.drawable.mi_makefile);
		N.put("package-lock.json", R.drawable.mi_nodejs);
		N.put("package.json", R.drawable.mi_nodejs);
		N.put("pyproject.toml", R.drawable.mi_python_misc);
		N.put("readme", R.drawable.mi_readme);
		N.put("readme.md", R.drawable.mi_readme);
		N.put("requirements.txt", R.drawable.mi_python_misc);
		N.put("tsconfig.json", R.drawable.mi_tsconfig);
		F.put(".git", R.drawable.mi_folder_git);
		F.put(".github", R.drawable.mi_folder_github);
		F.put("android", R.drawable.mi_folder_android);
		F.put("app", R.drawable.mi_folder_app);
		F.put("assets", R.drawable.mi_folder_resource);
		F.put("bin", R.drawable.mi_folder_dist);
		F.put("build", R.drawable.mi_folder_dist);
		F.put("components", R.drawable.mi_folder_components);
		F.put("config", R.drawable.mi_folder_config);
		F.put("core", R.drawable.mi_folder_core);
		F.put("data", R.drawable.mi_folder_database);
		F.put("dist", R.drawable.mi_folder_dist);
		F.put("docs", R.drawable.mi_folder_docs);
		F.put("images", R.drawable.mi_folder_images);
		F.put("include", R.drawable.mi_folder_include);
		F.put("lib", R.drawable.mi_folder_lib);
		F.put("node_modules", R.drawable.mi_folder_node);
		F.put("out", R.drawable.mi_folder_dist);
		F.put("public", R.drawable.mi_folder_public);
		F.put("res", R.drawable.mi_folder_resource);
		F.put("resources", R.drawable.mi_folder_resource);
		F.put("scripts", R.drawable.mi_folder_scripts);
		F.put("src", R.drawable.mi_folder_src);
		F.put("static", R.drawable.mi_folder_resource);
		F.put("target", R.drawable.mi_folder_target);
		F.put("templates", R.drawable.mi_folder_template);
		F.put("test", R.drawable.mi_folder_test);
		F.put("tests", R.drawable.mi_folder_test);
		F.put("utils", R.drawable.mi_folder_utils);
		F.put("vendor", R.drawable.mi_folder_lib);
		FOLDERS.add(R.drawable.mi_folder);
		FOLDERS.add(R.drawable.mi_folder_android);
		FOLDERS.add(R.drawable.mi_folder_app);
		FOLDERS.add(R.drawable.mi_folder_components);
		FOLDERS.add(R.drawable.mi_folder_config);
		FOLDERS.add(R.drawable.mi_folder_core);
		FOLDERS.add(R.drawable.mi_folder_database);
		FOLDERS.add(R.drawable.mi_folder_dist);
		FOLDERS.add(R.drawable.mi_folder_docs);
		FOLDERS.add(R.drawable.mi_folder_git);
		FOLDERS.add(R.drawable.mi_folder_github);
		FOLDERS.add(R.drawable.mi_folder_images);
		FOLDERS.add(R.drawable.mi_folder_include);
		FOLDERS.add(R.drawable.mi_folder_lib);
		FOLDERS.add(R.drawable.mi_folder_node);
		FOLDERS.add(R.drawable.mi_folder_public);
		FOLDERS.add(R.drawable.mi_folder_resource);
		FOLDERS.add(R.drawable.mi_folder_scripts);
		FOLDERS.add(R.drawable.mi_folder_src);
		FOLDERS.add(R.drawable.mi_folder_target);
		FOLDERS.add(R.drawable.mi_folder_template);
		FOLDERS.add(R.drawable.mi_folder_test);
		FOLDERS.add(R.drawable.mi_folder_utils);
	}

	static final int FILE = R.drawable.mi_file;
	static final int FOLDER = R.drawable.mi_folder;

	static int forFolder(String name) {
		Integer i = F.get(name.toLowerCase(Locale.ROOT));
		return i != null ? i : FOLDER;
	}

	static int forFile(String name) {
		String n = name.toLowerCase(Locale.ROOT);
		Integer i = N.get(n);
		if (i != null)
			return i;
		int dot = n.indexOf('.');
		while (dot >= 0 && dot < n.length() - 1) {   // "a.test.js" tries "test.js" then "js"
			i = E.get(n.substring(dot + 1));
			if (i != null)
				return i;
			dot = n.indexOf('.', dot + 1);
		}
		return FILE;
	}

	static boolean isFolder(int icon) {
		return FOLDERS.contains(icon) || icon == R.drawable.ic_folder_24;
	}
}
