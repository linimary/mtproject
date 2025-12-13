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
      " int double char bool string if else do loop while for return break continue class printf scanf ";
  private static final String SPECIAL_SYMBOLS_1 = "%()*,;[]{}~";
  private static final String SPECIAL_SYMBOLS_2 = "!&|+-<=>";
  private static final String SPECIAL_SYMBOLS_2_PAIRS =
      " != && || ++ -- <= == >= += -= *= /= %=";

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
    int startLine = line;
    int startColumn = column;

    while (true) {
      if (Character.isWhitespace(ch)) {
        readNextChar();
        continue;
      }

      if (ch == EOF) {
        return new EOFToken(startLine, startColumn);
      }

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
      }

      if (Character.isDigit(ch)) {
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
          return new DoubleToken(startLine, startColumn, Double.parseDouble(sb.toString()));
        }
        return new NumberToken(startLine, startColumn, Long.parseLong(sb.toString()));
      }

      if (ch == '\'') {
        readNextChar();
        char value = ch;
        if (ch == ESCAPE) {
          readNextChar();
          value = unEscape(ch);
        }
        readNextChar();
        return new CharToken(startLine, startColumn, value);
      }

      if (ch == '"') {
        StringBuilder sb = new StringBuilder();
        readNextChar();
        while (ch != '"' && ch != EOF) {
          char c = ch;
          if (ch == ESCAPE) {
            readNextChar();
            c = unEscape(ch);
          }
          sb.append(c);
          readNextChar();
        }
        readNextChar();
        return new StringToken(startLine, startColumn, sb.toString());
      }

      if (ch == '/') {
        readNextChar();
        if (ch == '/') {
          StringBuilder sb = new StringBuilder();
          while (ch != CR && ch != LF && ch != EOF) {
            sb.append(ch);
            readNextChar();
          }
          readNextChar();
          if (skipComments) {
            continue;
          }
          return new CommentToken(startLine, startColumn, sb.toString(), true);
        }
        if (ch == '*') {
          readNextChar();
          StringBuilder sb = new StringBuilder();
          do {
            while (ch != '*' && ch != EOF) {
              sb.append(ch);
              readNextChar();
            }
            readNextChar();
          } while (ch != '/' && ch != EOF);
          readNextChar();
          if (skipComments) {
            continue;
          }
          return new CommentToken(startLine, startColumn, sb.toString(), false);
        }
        if (ch == '=') {
          readNextChar();
          return new SpecialSymbolToken(startLine, startColumn, "/=");
        }
        return new SpecialSymbolToken(startLine, startColumn, "/");
      }

      if (ch == '+' || ch == '-' || ch == '*' || ch == '%' || ch == '=' || ch == '!' ||
          ch == '<' || ch == '>' || ch == '&' || ch == '|') {
        char first = ch;
        readNextChar();
        char second = ch;

        String op = null;
        switch (first) {
          case '+':
            if (second == '=') {
              op = "+=";
              readNextChar();
            } else if (second == '+') {
              op = "++";
              readNextChar();
            } else {
              op = "+";
            }
            break;
          case '-':
            if (second == '=') {
              op = "-=";
              readNextChar();
            } else if (second == '-') {
              op = "--";
              readNextChar();
            } else {
              op = "-";
            }
            break;
          case '*':
            if (second == '=') {
              op = "*=";
              readNextChar();
            } else {
              op = "*";
            }
            break;
          case '%':
            if (second == '=') {
              op = "%=";
              readNextChar();
            } else {
              op = "%";
            }
            break;
          case '=':
            if (second == '=') {
              op = "==";
              readNextChar();
            } else {
              op = "=";
            }
            break;
          case '!':
            if (second == '=') {
              op = "!=";
              readNextChar();
            } else {
              op = "!";
            }
            break;
          case '<':
            if (second == '=') {
              op = "<=";
              readNextChar();
            } else {
              op = "<";
            }
            break;
          case '>':
            if (second == '=') {
              op = ">=";
              readNextChar();
            } else {
              op = ">";
            }
            break;
          case '&':
            if (second == '&') {
              op = "&&";
              readNextChar();
            } else {
              op = "&";
            }
            break;
          case '|':
            if (second == '|') {
              op = "||";
              readNextChar();
            } else {
              op = "|";
            }
            break;
        }
        return new SpecialSymbolToken(startLine, startColumn, op);
      }

      if (SPECIAL_SYMBOLS_1.indexOf(ch) >= 0) {
        char s = ch;
        readNextChar();
        return new SpecialSymbolToken(startLine, startColumn, String.valueOf(s));
      }

      char unknown = ch;
      readNextChar();
      return new OtherToken(startLine, startColumn, String.valueOf(unknown));
    }
  }
}
