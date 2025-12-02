package org.example;

import static org.objectweb.asm.Opcodes.DCONST_0;
import static org.objectweb.asm.Opcodes.DNEG;
import static org.objectweb.asm.Opcodes.DRETURN;
import static org.objectweb.asm.Opcodes.INEG;
import static org.objectweb.asm.Opcodes.INVOKESTATIC;
import static org.objectweb.asm.Opcodes.IRETURN;
import static org.objectweb.asm.Opcodes.ACC_PUBLIC;
import static org.objectweb.asm.Opcodes.ACC_STATIC;
import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.DADD;
import static org.objectweb.asm.Opcodes.DCMPL;
import static org.objectweb.asm.Opcodes.DDIV;
import static org.objectweb.asm.Opcodes.DLOAD;
import static org.objectweb.asm.Opcodes.DMUL;
import static org.objectweb.asm.Opcodes.DSTORE;
import static org.objectweb.asm.Opcodes.DSUB;
import static org.objectweb.asm.Opcodes.DUP;
import static org.objectweb.asm.Opcodes.DUP2;
import static org.objectweb.asm.Opcodes.DUP2_X1;
import static org.objectweb.asm.Opcodes.GETSTATIC;
import static org.objectweb.asm.Opcodes.GOTO;
import static org.objectweb.asm.Opcodes.I2D;
import static org.objectweb.asm.Opcodes.IADD;
import static org.objectweb.asm.Opcodes.IAND;
import static org.objectweb.asm.Opcodes.ICONST_0;
import static org.objectweb.asm.Opcodes.ICONST_1;
import static org.objectweb.asm.Opcodes.ICONST_M1;
import static org.objectweb.asm.Opcodes.IDIV;
import static org.objectweb.asm.Opcodes.IFEQ;
import static org.objectweb.asm.Opcodes.IFGE;
import static org.objectweb.asm.Opcodes.IFGT;
import static org.objectweb.asm.Opcodes.IFLE;
import static org.objectweb.asm.Opcodes.IFLT;
import static org.objectweb.asm.Opcodes.IFNE;
import static org.objectweb.asm.Opcodes.ILOAD;
import static org.objectweb.asm.Opcodes.IMUL;
import static org.objectweb.asm.Opcodes.INVOKESPECIAL;
import static org.objectweb.asm.Opcodes.INVOKEVIRTUAL;
import static org.objectweb.asm.Opcodes.IOR;
import static org.objectweb.asm.Opcodes.IREM;
import static org.objectweb.asm.Opcodes.ISTORE;
import static org.objectweb.asm.Opcodes.ISUB;
import static org.objectweb.asm.Opcodes.IXOR;
import static org.objectweb.asm.Opcodes.NEW;
import static org.objectweb.asm.Opcodes.POP2;
import static org.objectweb.asm.Opcodes.PUTSTATIC;
import static org.objectweb.asm.Opcodes.RETURN;
import static org.objectweb.asm.Opcodes.SWAP;
import static org.objectweb.asm.Opcodes.V1_8;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.example.tablesymbol.FunctionInfo;
import org.example.utils.LocalVariableInfo;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

public class Emit {

  private ClassWriter cw;
  private MethodVisitor mv;
  private FieldVisitor fv;
  private Table table;
  private int nextLocalIndex = 1;
  private String className;

  private MethodVisitor currentFunctionMv = null;
  private Class<?> currentFunctionReturnType = null;

  private MethodVisitor mainMv;

  public void initProgramClass(String className) {
    this.className = className;
    cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
    cw.visit(V1_8, ACC_PUBLIC, className, null, "java/lang/Object", null);

    MethodVisitor constructor = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
    constructor.visitCode();
    constructor.visitVarInsn(ALOAD, 0);
    constructor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    constructor.visitInsn(RETURN);
    constructor.visitMaxs(1, 1);
    constructor.visitEnd();

    mainMv = cw.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
    mainMv.visitCode();
    mv = mainMv;

    fv = cw.visitField(ACC_PUBLIC + ACC_STATIC, "scanner", "Ljava/util/Scanner;", null, null);
    fv.visitEnd();

    MethodVisitor clinit = cw.visitMethod(ACC_STATIC, "<clinit>", "()V", null, null);
    clinit.visitCode();
    clinit.visitTypeInsn(NEW, "java/util/Scanner");
    clinit.visitInsn(DUP);
    clinit.visitFieldInsn(GETSTATIC, "java/lang/System", "in", "Ljava/io/InputStream;");
    clinit.visitMethodInsn(INVOKESPECIAL, "java/util/Scanner", "<init>", "(Ljava/io/InputStream;)V",
        false);
    clinit.visitFieldInsn(PUTSTATIC, className, "scanner", "Ljava/util/Scanner;");
    clinit.visitInsn(RETURN);
    clinit.visitMaxs(2, 0);
    clinit.visitEnd();
  }

  public int defineVariable(String name, Class<?> type) {
    int index = nextLocalIndex;
    if (type == double.class) {
      nextLocalIndex += 2;
    } else {
      nextLocalIndex += 1;
    }
    return index;
  }

  public void emitPushInt(int value) {
    mv.visitLdcInsn(value);
  }

  public void emitPushDouble(double value) {
    mv.visitLdcInsn(value);
  }

  public void emitLoad(Class<?> type, int index) {
    if (type == int.class) {
      mv.visitVarInsn(ILOAD, index);
    } else if (type == double.class) {
      mv.visitVarInsn(DLOAD, index);
    }
  }

  public void emitStore(Class<?> type, int index) {
    if (type == int.class) {
      mv.visitVarInsn(ISTORE, index);
    } else if (type == double.class) {
      mv.visitVarInsn(DSTORE, index);
    }
  }

  public void emitIntToDouble() {
    mv.visitInsn(I2D);
  }

  public void emitAdd(Class<?> type) {
    if (type == int.class) {
      mv.visitInsn(IADD);
    } else {
      mv.visitInsn(DADD);
    }
  }

  public void emitSub(Class<?> type) {
    if (type == int.class) {
      mv.visitInsn(ISUB);
    } else {
      mv.visitInsn(DSUB);
    }
  }

  public void emitMul(Class<?> type) {
    if (type == int.class) {
      mv.visitInsn(IMUL);
    } else {
      mv.visitInsn(DMUL);
    }
  }

  public void emitDiv(Class<?> type) {
    if (type == int.class) {
      mv.visitInsn(IDIV);
    } else {
      mv.visitInsn(DDIV);
    }
  }

  public void emitRem() {
    mv.visitInsn(IREM);
  }

  public void emitBitwiseOr(Class<?> type) {
    mv.visitInsn(IOR);
  }

  public void emitBitwiseAnd(Class<?> type) {
    mv.visitInsn(IAND);
  }

  public void emitBitwiseNot() {
    mv.visitInsn(ICONST_M1);
    mv.visitInsn(IXOR);
  }

  public void emitInc(int index) {
    mv.visitIincInsn(index, 1);
  }

  public void emitDec(int index) {
    mv.visitIincInsn(index, -1);
  }

  public void emitDup(Class<?> type) {
    if (type == double.class) {
      mv.visitInsn(DUP2);
    } else {
      mv.visitInsn(DUP);
    }
  }

  public void emitPrint(Class<?> type) {
    mv.visitFieldInsn(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
    if (type == int.class) {
      mv.visitInsn(SWAP);
      mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "println", "(I)V", false);
    } else {
      mv.visitInsn(DUP2_X1);
      mv.visitInsn(POP2);
      mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "println", "(D)V", false);
    }
  }

  public void emitPrintString(String message) {
    mv.visitFieldInsn(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
    mv.visitLdcInsn(message);
    mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "print", "(Ljava/lang/String;)V",
        false);
  }

  public void emitCallScanInt(String className) {
    mv.visitFieldInsn(GETSTATIC, className, "scanner", "Ljava/util/Scanner;");
    mv.visitMethodInsn(INVOKEVIRTUAL, "java/util/Scanner", "nextInt", "()I", false);
  }

  public void emitLabel(Label label) {
    mv.visitLabel(label);
  }

  public void emitJumpIfFalse(Class<?> condType, Label label) {
    if (condType != int.class) {
      emitIntToDouble();
    }
    mv.visitJumpInsn(IFEQ, label);
  }

  public void emitGoto(Label label) {
    mv.visitJumpInsn(GOTO, label);
  }

  public void emitCompare(String op, Class<?> left, Class<?> right) {
    if (left == double.class || right == double.class) {
      if (left == int.class) {
        emitIntToDouble();
      }
      if (right == int.class) {
        emitIntToDouble();
      }
      mv.visitInsn(DCMPL);
    } else {
      mv.visitInsn(ISUB);
    }

    Label trueLabel = new Label();
    Label endLabel = new Label();

    switch (op) {
      case ">":
        mv.visitJumpInsn(IFGT, trueLabel);
        break;
      case "<":
        mv.visitJumpInsn(IFLT, trueLabel);
        break;
      case "==":
        mv.visitJumpInsn(IFEQ, trueLabel);
        break;
      case "!=":
        mv.visitJumpInsn(IFNE, trueLabel);
        break;
      case ">=":
        mv.visitJumpInsn(IFGE, trueLabel);
        break;
      case "<=":
        mv.visitJumpInsn(IFLE, trueLabel);
        break;
    }

    mv.visitInsn(ICONST_0);
    mv.visitJumpInsn(GOTO, endLabel);
    mv.visitLabel(trueLabel);
    mv.visitInsn(ICONST_1);
    mv.visitLabel(endLabel);
  }

  public void emitBeginFunction(String name, Class<?> paramType, Class<?> returnType) {
    currentFunctionReturnType = returnType;
    currentFunctionMv = cw.visitMethod(
        ACC_PUBLIC + ACC_STATIC,
        name,
        "(" + (paramType == null ? "" : typeToDescriptor(paramType)) + ")" + typeToDescriptor(
            returnType),
        null,
        null
    );
    currentFunctionMv.visitCode();
    mv = currentFunctionMv;

    nextLocalIndex = 0;
  }

  public LocalVariableInfo defineFunctionParameter(String name, Class<?> type) {
    int index = nextLocalIndex;
    nextLocalIndex += (type == double.class ? 2 : 1);
    return new LocalVariableInfo(type, index);
  }

  public void emitEndFunction() {
    if (currentFunctionReturnType == int.class || currentFunctionReturnType == boolean.class) {
      currentFunctionMv.visitInsn(ICONST_0);
      currentFunctionMv.visitInsn(IRETURN);
    } else if (currentFunctionReturnType == double.class) {
      currentFunctionMv.visitInsn(DCONST_0);
      currentFunctionMv.visitInsn(DRETURN);
    } else if (currentFunctionReturnType == void.class) {
      currentFunctionMv.visitInsn(RETURN);
    }

    currentFunctionMv.visitMaxs(4, nextLocalIndex);
    currentFunctionMv.visitEnd();

    mv = mainMv;
    nextLocalIndex = 1;
    currentFunctionMv = null;
    currentFunctionReturnType = null;
  }

  public void emitReturn(Class<?> type) {
    if (type == int.class || type == boolean.class) {
      mv.visitInsn(IRETURN);
    } else if (type == double.class) {
      mv.visitInsn(DRETURN);
    } else if (type == void.class) {
      mv.visitInsn(RETURN);
    }
  }

  public void emitCallFunction(String name) {
    FunctionInfo info = table.getFunctionInfo(name);
    if (info == null) {
      throw new RuntimeException("Unknown function: " + name);
    }

    String paramDesc = info.getParamType() == null ? "" :
        (info.getParamType() == int.class ? "I" :
            info.getParamType() == double.class ? "D" : "Ljava/lang/Object;");

    String returnDesc = (info.getReturnType() == int.class) ? "I" :
        (info.getReturnType() == double.class) ? "D" :
            (info.getReturnType() == void.class) ? "V" : "Ljava/lang/Object;";

    String desc = "(" + paramDesc + ")" + returnDesc;

    mv.visitMethodInsn(INVOKESTATIC, className, name, desc, false);
  }

  public void emitNegate(Class<?> type) {
    if (type == int.class) {
      mv.visitInsn(INEG);
    } else if (type == double.class) {
      mv.visitInsn(DNEG);
    }
  }

  public void emitLogicalNot() {
    Label trueLabel = new Label();
    Label endLabel = new Label();
    mv.visitJumpInsn(IFEQ, trueLabel);
    mv.visitInsn(ICONST_0);
    mv.visitJumpInsn(GOTO, endLabel);
    mv.visitLabel(trueLabel);
    mv.visitInsn(ICONST_1);
    mv.visitLabel(endLabel);
  }

  public void emitLogicalAnd() {
    mv.visitInsn(ICONST_0);
    mv.visitInsn(ISUB);
    mv.visitInsn(ICONST_0);
    mv.visitInsn(ISUB);
    mv.visitInsn(IAND);
  }

  public void emitLogicalOr() {
    mv.visitInsn(ICONST_0);
    mv.visitInsn(ISUB);
    mv.visitInsn(ICONST_0);
    mv.visitInsn(ISUB);
    mv.visitInsn(IOR);
  }

  public void finish() {
    if (mv == mainMv) {
      mv.visitInsn(RETURN);
      mv.visitMaxs(4, nextLocalIndex);
      mv.visitEnd();
    }
  }

  private String typeToDescriptor(Class<?> t) {
    if (t == int.class) {
      return "I";
    }
    if (t == double.class) {
      return "D";
    }
    if (t == void.class) {
      return "V";
    }
    return "Ljava/lang/Object;";
  }

  public void writeClassToFile(String fileName) throws Exception {
    Files.createDirectories(Paths.get("out/classes"));
    Files.write(Paths.get("out/classes/" + fileName + ".class"), cw.toByteArray());
  }

  public void setTable(Table table) {
    this.table = table;
  }
}