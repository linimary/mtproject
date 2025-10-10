package org.example;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import org.example.token.BooleanToken;
import org.example.token.CharToken;
import org.example.token.CommentToken;
import org.example.token.DoubleToken;
import org.example.token.EOFToken;
import org.example.token.IdentToken;
import org.example.token.KeywordToken;
import org.example.token.NumberToken;
import org.example.token.OtherToken;
import org.example.token.SpecialSymbolToken;
import org.example.token.StringToken;
import org.example.token.Token;

public class Scanner {

  private static final char EOF = '\u001a';
  private static final char CR = '\r';
  private static final char LF = '\n';
  private static final char ESCAPE = '\\';
  private static final String KEYWORDS =
      " int double char bool string if else while for return break continue class printf scanf ";
  private static final String SPECIAL_SYMBOLS_1 = "%()*,;[]{}~";
  private static final String SPECIAL_SYMBOLS_2 = "!&|+-<=>";
  private static final String SPECIAL_SYMBOLS_2_PAIRS = " != && || ++ -- <= == >= ";

  private final Reader reader;
  private char ch;
  private int line;
  private int column;
  private boolean skipComments = true;

  public boolean isSkipComments() {
    return skipComments;
  }

  public void setSkipComments(boolean skipComments) {
    this.skipComments = skipComments;
  }

  public Scanner(Reader reader) throws IOException {
    this.reader = reader;
    this.line = 1;
    this.column = 0;
    readNextChar();
  }

  public Scanner(String source) throws IOException {
    this(new StringReader(source));
  }

  private void readNextChar() throws IOException {
    int ch1 = reader.read();
    column++;
    ch = (ch1 < 0) ? EOF : (char) ch1;
    if (ch == CR) {
      line++;
      column = 0;
    } else if (ch == LF) {
      column = 0;
    }
  }

  private char unEscape(char c) {
    return switch (c) {
      case 't' -> '\t';
      case 'n' -> '\n';
      case 'r' -> '\r';
      case 'f' -> '\f';
      case '\'' -> '\'';
      case '"' -> '\"';
      case '0' -> '\0';
      case ESCAPE -> ESCAPE;
      default -> c;
    };
  }

  public Token next() throws IOException {
    int startColumn;
    int startLine;

    while (true) {
      startColumn = column;
      startLine = line;

      if (Character.isLetter(ch) || ch == '_' || ch == '.') {
        StringBuilder sb = new StringBuilder();

        while (Character.isLetterOrDigit(ch) || ch == '_' || ch == '.') {
          sb.append(ch);
          readNextChar();
        }

        String id = sb.toString();

        if (id.equals("true") || id.equals("false")) {
          return new BooleanToken(startLine, startColumn, id.equals("true"));
        } else if (KEYWORDS.contains(" " + id + " ")) {
          return new KeywordToken(startLine, startColumn, id);
        }

        return new IdentToken(startLine, startColumn, id);

      } else if (Character.isDigit(ch)) {
        StringBuilder sb = new StringBuilder();

        while (Character.isDigit(ch)) {
          sb.append(ch);
          readNextChar();
        }

        if (ch == '.') {
          sb.append(ch);
          readNextChar();

          while (Character.isDigit(ch)) {
            sb.append(ch);
            readNextChar();
          }

          return new DoubleToken(startLine, startColumn,
              Double.parseDouble(sb.toString()));
        }

        return new NumberToken(startLine, startColumn, Long.parseLong(sb.toString()));

      } else if (ch == '\'') {
        readNextChar();
        char ch1 = ch;

        if (ch == ESCAPE) {
          readNextChar();
          ch1 = unEscape(ch);
        }

        readNextChar();

        if (ch == '\'') {
          readNextChar();
        }

        return new CharToken(startLine, startColumn, ch1);

      } else if (ch == '"') {
        StringBuilder sb = new StringBuilder();
        readNextChar();

        while (ch != '"' && ch != EOF) {
          char ch1 = ch;

          if (ch == ESCAPE) {
            readNextChar();
            ch1 = unEscape(ch);
          }

          sb.append(ch1);
          readNextChar();
        }
        readNextChar();

        return new StringToken(startLine, startColumn, sb.toString());

      } else if (SPECIAL_SYMBOLS_1.indexOf(ch) >= 0) {
        char ch1 = ch;
        readNextChar();

        return new SpecialSymbolToken(startLine, startColumn, String.valueOf(ch1));

      } else if (SPECIAL_SYMBOLS_2.indexOf(ch) >= 0) {
        char ch1 = ch;
        readNextChar();
        char ch2 = ch;

        if (SPECIAL_SYMBOLS_2_PAIRS.contains(" " + ch1 + ch2 + " ")) {
          readNextChar();
          return new SpecialSymbolToken(startLine, startColumn, "" + ch1 + ch2);
        }

        return new SpecialSymbolToken(startLine, startColumn, String.valueOf(ch1));

      } else if (Character.isWhitespace(ch)) {
        readNextChar();
        continue;

      } else if (ch == '/') {
        char ch1 = ch;
        readNextChar();

        if (ch == '/') {
          if (skipComments) {

            while (ch != CR && ch != LF && ch != EOF) {
              readNextChar();
            }

            readNextChar();
          } else {
            StringBuilder sb = new StringBuilder();

            while (ch != CR && ch != LF && ch != EOF) {
              sb.append(ch);
              readNextChar();
            }
            readNextChar();

            return new CommentToken(startLine, startColumn, sb.toString(), true);
          }
        } else if (ch == '*') {
          if (skipComments) {
            readNextChar();

            do {
              while (ch != '*' && ch != EOF) {
                readNextChar();
              }
              readNextChar();
            } while (ch != '/' && ch != EOF);

            readNextChar();
          } else {
            StringBuilder sb = new StringBuilder();
            readNextChar();

            do {
              while (ch != '*' && ch != EOF) {
                sb.append(ch);
                readNextChar();
              }
              readNextChar();
            } while (ch != '/' && ch != EOF);

            readNextChar();

            return new CommentToken(startLine, startColumn, sb.toString(), false);
          }
        } else {
          return new SpecialSymbolToken(startLine, startColumn, String.valueOf(ch1));
        }
        continue;

      } else if (ch == EOF) {
        return new EOFToken(startLine, startColumn);

      } else {
        String s = String.valueOf(ch);
        readNextChar();
        return new OtherToken(startLine, startColumn, s);
      }
    }
  }
}
