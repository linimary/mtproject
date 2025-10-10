package org.example;

import static org.objectweb.asm.Opcodes.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;

public class Emit {

  private ClassWriter cw;
  private MethodVisitor mv;
  private FieldVisitor fv;
  private int nextLocalIndex = 1;

  public void initProgramClass(String className) {
    cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
    cw.visit(V1_8, ACC_PUBLIC, className, null, "java/lang/Object", null);

    MethodVisitor constructor = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
    constructor.visitCode();
    constructor.visitVarInsn(ALOAD, 0);
    constructor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    constructor.visitInsn(RETURN);
    constructor.visitMaxs(1, 1);
    constructor.visitEnd();

    mv = cw.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
    mv.visitCode();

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
    return nextLocalIndex++;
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

  public void finish() {
    mv.visitInsn(RETURN);
    mv.visitMaxs(4, nextLocalIndex);
    mv.visitEnd();
  }

  public void writeClassToFile(String fileName) throws Exception {
    Files.createDirectories(Paths.get("out/classes"));
    Files.write(Paths.get("out/classes/" + fileName + ".class"), cw.toByteArray());
  }
}