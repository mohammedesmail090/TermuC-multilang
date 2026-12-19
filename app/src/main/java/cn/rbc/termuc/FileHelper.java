package cn.rbc.termuc;
import java.io.*;
import android.net.*;
import android.content.*;
import android.database.*;
import android.provider.*;
import java.util.*;

import static android.provider.DocumentsContract.Document.*;

public class FileHelper {
	private final static Set<String> CODE_EXTENS;

	static {
		Set<String> exts = new HashSet<>();
		exts.add("c");
		exts.add("h");
		exts.add("hpp");
		exts.add("cpp");
		exts.add("cc");
		exts.add("cxx");
		exts.add("java");
		exts.add("js");
        exts.add("json");
		exts.add("rb");
		exts.add("rs");
		exts.add("py");
		exts.add("pyw");
		CODE_EXTENS = exts;
	}

	public static boolean isTermuxFile(File f) {
		return f.getAbsolutePath().startsWith("/data/data/com.termux");
	}

	public final static List<FileItem> lists(File f, FileFilter filter) {
		if (!isTermuxFile(f)) {
			File[] fs = f.listFiles(filter);
			FileItem[] fis;
			if (fs == null || fs.length == 0)
				fis = new FileItem[0];
			else {
				fis = new FileItem[fs.length];
				for (int i=0,l=fs.length; i<l; i++) {
					File fi = fs[i];
					fis[i] = toFileItem(fi.isDirectory(), fi.getName());
				}
			}
			return Arrays.asList(fis);
		}
		Application app = Application.getInstance();
		ContentResolver sov = app.getContentResolver();
		Uri u = DocumentsContract.buildChildDocumentsUriUsingTree(app.treeUri, f.getAbsolutePath());
		Cursor cur = sov.query(u, new String[]{
			COLUMN_DOCUMENT_ID,
			COLUMN_MIME_TYPE
		},
		null, null, null);
		if (cur == null) return Arrays.asList(new FileItem[0]);
		ArrayList<FileItem> fis = new ArrayList<>(cur.getCount());
		if (cur.moveToFirst())
		do {
			File fi = new File(cur.getString(0));
			if (filter == null || filter.accept(fi))
				fis.add(toFileItem(MIME_TYPE_DIR.equals(cur.getString(1)), fi.getName()));
		} while (cur.moveToNext());
		cur.close();
		return fis;
	}

	private static int languageIcon(String suffix) {
		if (suffix == null)
			return R.drawable.ic_file_24;
		switch (suffix.toLowerCase()) {
			case "py": case "pyw": return R.drawable.ic_lang_py;
			case "java": return R.drawable.ic_lang_java;
			case "rs": return R.drawable.ic_lang_rust;
			case "rb": return R.drawable.ic_lang_ruby;
			case "c": return R.drawable.ic_lang_c;
			case "cpp": case "cc": case "cxx": case "c++": return R.drawable.ic_lang_cpp;
			case "h": case "hpp": case "hh": case "hxx": return R.drawable.ic_lang_h;
		}
		return CODE_EXTENS.contains(suffix) ? R.drawable.ic_code_24 : R.drawable.ic_file_24;
	}

	/** Starter content for a new empty file, chosen by extension; null if there is none. */
	public static String templateFor(String name) {
		int dot = name.lastIndexOf('.');
		if (dot < 0)
			return null;
		String base = name.substring(0, dot);
		switch (name.substring(dot + 1).toLowerCase()) {
			case "py": case "pyw":
				return "print(\"Hello, World!\")\n";
			case "c":
				return "#include <stdio.h>\n\nint main(void) {\n    printf(\"Hello, World!\\n\");\n    return 0;\n}\n";
			case "cpp": case "cc": case "cxx": case "c++":
				return "#include <iostream>\n\nint main() {\n    std::cout << \"Hello, World!\" << std::endl;\n    return 0;\n}\n";
			case "h": case "hpp": case "hh": case "hxx":
				return "#pragma once\n";
			case "java":
				String cls = base.replaceAll("[^A-Za-z0-9_$]", "_");
				if (cls.length() == 0 || Character.isDigit(cls.charAt(0)))
					cls = "_" + cls;
				return "public class " + cls + " {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, World!\");\n    }\n}\n";
			case "rs":
				return "fn main() {\n    println!(\"Hello, World!\");\n}\n";
			case "rb":
				return "puts \"Hello, World!\"\n";
		}
		return null;
	}

	public static void writeTemplate(File f) throws IOException {
		String t = templateFor(f.getName());
		if (t == null)
			return;
		OutputStream os = openOutputStream(f);
		try {
			os.write(t.getBytes("UTF-8"));
		} finally {
			os.close();
		}
	}

	private static FileItem toFileItem(boolean dir, String n) {
		int icon;
		if (dir)
			icon = R.drawable.ic_folder_24;
		else {
            int i = n.lastIndexOf(".");
			String suffix = i >= 0 ? n.substring(i+1) : null;
			icon = languageIcon(suffix);
		}
		return new FileItem(icon, n);
	}

	public final static InputStream openInputStream(File f) throws IOException {
		if (!isTermuxFile(f))
			return new FileInputStream(f);
		Application app = Application.getInstance();
		Uri uri = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		ContentResolver crv = app.getContentResolver();
		if (null == crv.query(uri, null, null, null, null)) {
			uri = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getParent());
			uri = DocumentsContract.createDocument(crv, uri, "text/plain", f.getName());
		}
		return crv.openInputStream(uri);
	}

	public final static OutputStream openOutputStream(File f) throws IOException {
		if (!isTermuxFile(f))
			return new FileOutputStream(f);
		Application app = Application.getInstance();
		Uri uri = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		ContentResolver crv = app.getContentResolver();
		if (null == crv.query(uri, null, null, null, null)) {
			uri = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getParent());
			uri = DocumentsContract.createDocument(crv, uri, "text/plain", f.getName());
		}
		return crv.openOutputStream(uri, "wt");
	}

	public final static long lastModified(File f) {
		if (!isTermuxFile(f))
			return f.lastModified();
		Application app = Application.getInstance();
		Uri uri = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		Cursor cur = app.getContentResolver().query(uri, new String[]{
			COLUMN_LAST_MODIFIED
		}, null, null, null);
		if (cur == null || !cur.moveToFirst()) return 0;
		long l = cur.getLong(0);
		cur.close();
		return l;
	}

	public final static long length(File f) {
		if (!isTermuxFile(f)) {
			return f.length();
		}
		Application app = Application.getInstance();
		Uri u = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		Cursor cur = app.getContentResolver().query(u, new String[]{
			COLUMN_SIZE
		}, null, null, null);
		long l = 0;
		if (cur != null) {
			if (cur.moveToFirst()) {
				l = cur.getLong(0);
			}
			cur.close();
		}
		return l;
	}

	public final static boolean isDirectory(File f) {
		if (!isTermuxFile(f))
			return f.isDirectory();
		Application app = Application.getInstance();
		Uri u = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		Cursor cur = app.getContentResolver().query(u, new String[]{
														COLUMN_MIME_TYPE
													}, null, null, null);
		boolean isd = false;
		if (cur != null) {
			if (cur.moveToFirst())
				isd = MIME_TYPE_DIR.equals(cur.getString(0));
			cur.close();
		}
		return isd;
	}

	public final static boolean isFile(File f) {
		if (!isTermuxFile(f))
			return f.isFile();
		Application app = Application.getInstance();
		Uri u = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		Cursor cur = app.getContentResolver().query(u, new String[]{
			COLUMN_MIME_TYPE
		}, null, null, null);
		boolean isd = false;
		if (cur != null) {
			if (cur.moveToFirst())
				isd = !MIME_TYPE_DIR.equals(cur.getString(0));
			cur.close();
		}
		return isd;
	}

	public final static Object[] queryFile(File f, String[] projs) {
		if (isTermuxFile(f)) {
			Application app = Application.getInstance();
			Uri u = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
			Cursor cur = app.getContentResolver().query(u, projs, null, null, null);
			Object[] ret = null;
			if (cur == null) return ret;
			if (cur.moveToFirst()) {
				ret = new Object[projs.length];
				for (int i=0;i<projs.length;i++) {
					Object j;
					switch (cur.getType(i)) {
						case Cursor.FIELD_TYPE_INTEGER:
							j = cur.getLong(i);
							break;
						case Cursor.FIELD_TYPE_FLOAT:
							j = cur.getDouble(i);
							break;
						case Cursor.FIELD_TYPE_STRING:
							j = cur.getString(i);
							break;
						default:
							j = null;
							break;
					}
					ret[i] = j;
				}
			}
			cur.close();
			return ret;
		}
		Object[] ret = new Object[projs.length];
		for (int i=0;i<projs.length;i++) {
			switch (projs[i]) {
				case COLUMN_DISPLAY_NAME:
					ret[i] = f.getName();
					break;
				case COLUMN_SIZE:
					ret[i] = f.length();
					break;
				case COLUMN_LAST_MODIFIED:
					ret[i] = f.lastModified();
					break;
				case COLUMN_DOCUMENT_ID:
					ret[i] = f.getAbsolutePath();
					break;
				case COLUMN_MIME_TYPE:
					ret[i] = f.isDirectory() ? MIME_TYPE_DIR : "text/plain";
					break;
			}
		}
		return ret;
	}

	public final static boolean removeFiles(File f) {
		if (!isTermuxFile(f)) {
			return removeCommonFiles(f);
		}
		Application app = Application.getInstance();
		Uri u = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		ContentResolver crv = app.getContentResolver();
		Cursor cur = crv.query(u, new String[] {
			COLUMN_DOCUMENT_ID,
			COLUMN_MIME_TYPE
		}, null, null, null);
		if (cur != null) {
			try {
				if (cur.moveToFirst()) {
					if (MIME_TYPE_DIR.equals(cur.getString(1)))
						removeTermuxFiles(crv, app.treeUri, f.getAbsolutePath());
					return DocumentsContract.deleteDocument(crv, DocumentsContract.buildDocumentUriUsingTree(app.treeUri, cur.getString(0)));
				}
			} catch (FileNotFoundException fne) {
				fne.printStackTrace();
			} finally {
				cur.close();
			}
		}
		return false;
	}

	private static boolean removeCommonFiles(File dir) {
		File[] fl = dir.listFiles();
		if (fl != null)
			for (File f:fl)
				removeCommonFiles(f);
		return dir.delete();
	}

	private static boolean removeTermuxFiles(ContentResolver crv, Uri tree, String dir) throws FileNotFoundException {
		Uri u = DocumentsContract.buildChildDocumentsUriUsingTree(tree, dir);
		Cursor cur = crv.query(u, new String[]{
			COLUMN_DOCUMENT_ID,
			COLUMN_MIME_TYPE
		}, null, null, null);
		boolean ret = true;
		if (cur != null) {
			if(cur.moveToFirst())
				do {
					String docId = cur.getString(0);
					if (MIME_TYPE_DIR.equals(cur.getString(1)))
						removeTermuxFiles(crv, tree, docId);
					ret &= DocumentsContract.deleteDocument(crv, DocumentsContract.buildDocumentUriUsingTree(tree, docId));
				} while(cur.moveToNext());
			cur.close();
		}
		return ret;
	}

	public static boolean createFile(File f, boolean isDir) throws IOException {
		if (!isTermuxFile(f)) {
			return isDir ? f.mkdir() : f.createNewFile();
		}
		Application app = Application.getInstance();
		ContentResolver crv = app.getContentResolver();
		Uri parent = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getParent());
		return null != DocumentsContract.createDocument(crv, parent, isDir ? MIME_TYPE_DIR : "text/plain", f.getName());
	}

	public static boolean rename(File f, String n) {
		if (!isTermuxFile(f)) {
			return f.renameTo(new File(f.getParentFile(), n));
		}
		Application app = Application.getInstance();
		ContentResolver crv = app.getContentResolver();
		Uri file = DocumentsContract.buildDocumentUriUsingTree(app.treeUri, f.getAbsolutePath());
		try {
			return null != DocumentsContract.renameDocument(crv, file, n);
		} catch (FileNotFoundException fne) {
			return false;
		} catch (UnsupportedOperationException uo) {
			return false;
		}
	}
}
