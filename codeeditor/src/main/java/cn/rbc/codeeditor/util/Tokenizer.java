/*
 * Copyright (c) 2013 Tah Wei Hoon.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License Version 2.0,
 * with full text available at http://www.apache.org/licenses/LICENSE-2.0.html
 *
 * This software is provided "as is". Use at your own risk.
 */
package cn.rbc.codeeditor.util;

import cn.rbc.codeeditor.lang.Language;
import cn.rbc.codeeditor.lang.LanguageNonProg;

import java.util.ArrayList;
import java.util.List;

import android.util.*;
import cn.rbc.codeeditor.view.*;

/**
 * Does lexical analysis of a text for C-like languages.
 * The programming language syntax used is set as a static class variable.
 */
public class Tokenizer {
    public final static int
	UNKNOWN = -1,
    NORMAL = 0,
    KEYWORD = 1,
    OPERATOR = 2,
	NOTE = 3,
    NAME = 4,
    NUMBER = 5,
	KEYNAME = 6,
	TYPE = 7;
	final static int NUM_HEX = 1;
	final static int NUM_FLOAT = 2;
	final static int NUM_EXP = 4;
    /**
     * A word that starts with a special symbol, inclusive.
     * Examples:
     * :ruby_symbol
     */
    public final static int SINGLE_SYMBOL_WORD = 10;
    public final static int FUNCTION = 60, CLASSNAME = 61, BUILTIN = 62, SELF = 63, DECORATOR = 64, VARIABLE = 65,
        CONTROL = 66, NAMESPACE = 67, STREAM = 68, INCLUDE_PATH = 69, CONSTANT = 70;

    /** True only for the Visual Studio / VS Code themes: finer token classes (see ColorSchemePreset). */
    public static volatile boolean vsStyle = false;
    private static final java.util.Set<String> CONTROL_WORDS = new java.util.HashSet<>(java.util.Arrays.asList((
        "return if else for while do switch case default break continue goto try catch throw finally except raise using"
        + " import from with yield await elif pass assert del public private protected co_return co_await co_yield").split(" ")));
    private static final java.util.Set<String> PRIMITIVES = new java.util.HashSet<>(java.util.Arrays.asList((
        "int long short char bool float double void unsigned signed auto wchar_t char8_t char16_t char32_t").split(" ")));

    public static boolean isControl(String w) {
        return CONTROL_WORDS.contains(w);
    }

    public static boolean isPrimitive(String w) {
        return PRIMITIVES.contains(w);
    }

    private static final java.util.Set<String> STD_TYPES = new java.util.HashSet<>(java.util.Arrays.asList((
        "string wstring vector map unordered_map set unordered_set list array deque queue stack pair tuple"
        + " shared_ptr unique_ptr size_t ostream istream ofstream ifstream stringstream function optional").split(" ")));
    /**
     * Tokens that extend from a single start symbol, inclusive, until the end of line.
     * Up to 2 types of symbols are supported per language, denoted by A and B
     * Examples:
     * #include "myCppFile"
     * #this is a comment in Python
     * %this is a comment in Prolog
     */
    public final static int SINGLE_SYMBOL_LINE_A = 20;
    public final static int SINGLE_SYMBOL_LINE_B = 21;
    /**
     * Tokens that extend from a two start symbols, inclusive, until the end of line.
     * Examples:
     * //this is a comment in C
     */
    public final static int DOUBLE_SYMBOL_LINE = 30;
    /**
     * Tokens that are enclosed between a start and end sequence, inclusive,
     * that can span multiple lines. The start and end sequences contain exactly
     * 2 symbols.
     * Examples:
     * {- this is a...
     * ...multi-line comment in Haskell -}
     */
    public final static int DOUBLE_SYMBOL_DELIMITED_MULTILINE = 40;
    /**
     * Tokens that are enclosed by the same single symbol, inclusive, and
     * do not span over more than one line.
     * Examples: 'c', "hello world"
     */
    public final static int SINGLE_SYMBOL_DELIMITED_A = 50;
    public final static int SINGLE_SYMBOL_DELIMITED_B = 51;
   // public final static int MAX_KEYWORD_LENGTH = 63;
    private static Language _globalLanguage = LanguageNonProg.getInstance();

    LexCallback _callback = null;
    private Document _hDoc;
    private LexThread _workerThread = null;

    public Tokenizer(LexCallback callback) {
        _callback = callback;
    }

    synchronized public static Language getLanguage() {
        return _globalLanguage;
    }

    synchronized public static void setLanguage(Language lang) {
        _globalLanguage = lang;
    }

    public void tokenize(Document hDoc) {
        if (!Tokenizer.getLanguage().isProgLang()) {
			List<Pair> tokens = new ArrayList<>();
			tokens.add(new Pair(0, Tokenizer.NORMAL));
			tokenizeDone(tokens);
            return;
		}

        //tokenize will modify the state of hDoc; make a copy
        setDocument(hDoc);
        if (_workerThread == null) {
            _workerThread = new LexThread();
            _workerThread.start();
        } else
            _workerThread.restart();
    }

    void tokenizeDone(List<Pair> result) {
        if (_callback != null)
            _callback.lexDone(result);
        _workerThread = null;
    }

    public void cancelTokenize() {
        if (_workerThread != null) {
            _workerThread.abort();
            _workerThread = null;
        }
    }

    public synchronized Document getDocument() {
        return _hDoc;
    }

    public synchronized void setDocument(Document hDoc) {
        _hDoc = hDoc;
    }

    public interface LexCallback {
        public void lexDone(List<Pair> results);
    }

    private class LexThread extends Thread {
        /**
         * can be set by another thread to stop the scan immediately
         */
        private final Flag _abort;
        private boolean rescan = false;
        /**
         * A collection of Pairs, where Pair.first is the start
         * position of the token, and Pair.second is the type of the token.
         */
        private ArrayList<Pair> _tokens;

        public LexThread() {
            _abort = new Flag();
        }

        @Override
        public void run() {
            do {
                rescan = false;
                _abort.clear();
                tokenize();
            } while (rescan);

            if (!_abort.isSet())
                // lex complete
                tokenizeDone(_tokens);
        }

        public void restart() {
            rescan = true;
            _abort.set();
        }

        public void abort() {
            _abort.set();
        }

        /**
         * Scans the document referenced by _lexManager for tokens.
         * The result is stored internally.
         */
        private void tokenize() {
			Language language = Tokenizer.getLanguage();
			ArrayList<Pair> tokens = new ArrayList<>();
			Lexer lexer=language.newLexer(new CharSeqReader(_hDoc));
			int type=-1, ltype=-1, ttype=-1, ltp=-1;
			boolean include = false; // inside an #include line
			int idx=0;
			String identifier=null;//存储标识符
			language.clearUserWord();
			while (type!=Lexer.EOF && !_abort.isSet()){
				try {
					type=lexer.yylex();
					// keep the whole "#include <name>" line in the preprocessor color
					if (type == Lexer.PRETREATMENT_LINE && lexer.yytext().contains("include"))
						include = true;
					else if (type == Lexer.NEW_LINE || lexer.yytext().indexOf('\n') >= 0)
						include = false;

					if (type!=ltp) {
						switch (type)
						{
							case Lexer.KEYWORD:
                                ltype = vsStyle && CONTROL_WORDS.contains(lexer.yytext()) ? CONTROL : KEYWORD;
								break;
							case Lexer.TYPE:
                                ltype = TYPE;
								break;
							case Lexer.COMMENT:
                                ltype = DOUBLE_SYMBOL_DELIMITED_MULTILINE;
								break;
								// macro
							case Lexer.PRETREATMENT_LINE:
							case Lexer.DEFINE_LINE:
                                ltype = SINGLE_SYMBOL_LINE_A;
								break;
								// string, char
							case Lexer.STRING_LITERAL:
                                ltype = SINGLE_SYMBOL_DELIMITED_A;
								break;
							case Lexer.CHARACTER_LITERAL:
                                ltype = SINGLE_SYMBOL_DELIMITED_B;
								break;
								// number
							case Lexer.INTEGER_LITERAL:
							case Lexer.FLOATING_POINT_LITERAL:
                                ltype = NUMBER;
								break;
							case Lexer.FUNCTION:
							case Lexer.CLASSNAME:
							case Lexer.VARIABLE:
								identifier=lexer.yytext();
								ltype = type==Lexer.FUNCTION ? FUNCTION : type==Lexer.CLASSNAME ? CLASSNAME : VARIABLE;
								break;
							case Lexer.BUILTIN:
								ltype = BUILTIN;
								break;
							case Lexer.SELF:
								ltype = SELF;
								break;
							case Lexer.DECORATOR:
								ltype = DECORATOR;
								break;
							case Lexer.IDENTIFIER:
								identifier=lexer.yytext();
                                if (language.isType(identifier)) {
                                    ltype = TYPE;
                                    identifier = null;
                                    break;
                                }
                                // C-like languages: a name followed by "(" is a function
                                int p = idx + lexer.yylength();
                                while (p < _hDoc.length() && _hDoc.charAt(p) == ' ')
                                    p++;
                                ltype = p < _hDoc.length() && _hDoc.charAt(p) == '(' ? FUNCTION : VARIABLE;
                                String word = lexer.yytext();
                                if (vsStyle) {
                                    if (word.equals("std"))
                                        ltype = NAMESPACE;
                                    else if (word.equals("cout") || word.equals("cin") || word.equals("cerr")
                                            || word.equals("clog") || word.equals("endl"))
                                        ltype = STREAM;
                                    else if (STD_TYPES.contains(word))
                                        ltype = CLASSNAME;
                                    else if (Character.isUpperCase(word.charAt(0)))
                                        ltype = word.length() > 1 && word.equals(word.toUpperCase()) ? CONSTANT : CLASSNAME;
                                } else if (word.equals("std") || word.equals("cout") || word.equals("cin")
                                        || word.equals("cerr") || word.equals("endl"))
                                    ltype = BUILTIN;
								break;
								// symbols
							case Lexer.LPAREN:// (
							case Lexer.RPAREN:// )
							case Lexer.LBRACK:// [
							case Lexer.RBRACK:// ]
							case Lexer.LBRACE:// {
							case Lexer.RBRACE:// }
							case Lexer.DOT: // .
							case Lexer.COMMA:// ,
							case Lexer.WHITE_SPACE:// ' '
							case Lexer.SEMICOLON:// ;
							case Lexer.OPERATOR:
								if (identifier!=null) {
									language.addUserWord(identifier);
									language.updateUserWord();
									identifier=null;
							    }
                            case Lexer.NEW_LINE:// '\n'
                                ltype = type==Lexer.OPERATOR ? OPERATOR : NOTE;
								break;
							default:
                                ltype = NORMAL;
						}
                        if (include && type != Lexer.COMMENT && type != Lexer.NEW_LINE)
                            ltype = vsStyle ? (type == Lexer.PRETREATMENT_LINE ? SINGLE_SYMBOL_LINE_A : INCLUDE_PATH)
                                            : SINGLE_SYMBOL_LINE_A;
                        if (ltype != ttype) {
                            tokens.add(new Pair(_hDoc.logicalToRealIndex(idx), ltype));
                            ttype = ltype;
                        }
                        ltp = type;
                    }
					idx += lexer.yylength();
				} catch (Exception e) {
					e.printStackTrace();
					idx++;//错误了，索引也要往后挪
				}
			}

			if (tokens.isEmpty()){
				// return value cannot be empty
				tokens.add(new Pair(0, Tokenizer.NORMAL));
			}
			//printList(tokens);
			_tokens = tokens;
        }

    }//end inner class
}
