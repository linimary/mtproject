package org.example;

import static org.objectweb.asm.Opcodes.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

public class Emit {

  private ClassWriter cw;
  private MethodVisitor mv;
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
  }

  public int defineIntVariable(String name) {
    return nextLocalIndex++;
  }

  public void emitPushInt(int value) {
    mv.visitLdcInsn(value);
  }

  public void emitStoreInt(int index) {
    mv.visitVarInsn(ISTORE, index);
  }

  public void emitLoadInt(int index) {
    mv.visitVarInsn(ILOAD, index);
  }

  public void emitAdd() {
    mv.visitInsn(IADD);
  }

  public void emitSub() {
    mv.visitInsn(ISUB);
  }

  public void emitMul() {
    mv.visitInsn(IMUL);
  }

  public void emitDiv() {
    mv.visitInsn(IDIV);
  }

  public void emitRem() {
    mv.visitInsn(IREM);
  }

  public void emitPrintInt() {
    mv.visitFieldInsn(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
    mv.visitInsn(SWAP);
    mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "println", "(I)V", false);
  }

  public void finish() {
    mv.visitInsn(RETURN);
    mv.visitMaxs(2, nextLocalIndex);
    mv.visitEnd();
  }

  public void writeClassToFile(String fileName) throws Exception {
    Files.createDirectories(Paths.get("out/classes"));
    Files.write(Paths.get("out/classes/" + fileName + ".class"),
        cw.toByteArray());
  }
}
