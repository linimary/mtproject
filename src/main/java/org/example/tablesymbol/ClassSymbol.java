package org.example.tablesymbol;

import org.example.token.IdentToken;
import org.objectweb.asm.ClassWriter;

public class ClassSymbol extends TableSymbol {

  public ClassWriter classWriter;

  public ClassSymbol(IdentToken token, ClassWriter classWriter) {
    super(token.line, token.column, token.value);
    this.classWriter = classWriter;
  }
}
