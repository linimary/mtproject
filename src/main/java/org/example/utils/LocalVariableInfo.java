package org.example.utils;

public class LocalVariableInfo {

  private Class<?> localType;
  private int localIndex;

  public LocalVariableInfo(Class<?> localType, int localIndex) {
    this.localType = localType;
    this.localIndex = localIndex;
  }

  public Class<?> getLocalType() {
    return localType;
  }

  public int getLocalIndex() {
    return localIndex;
  }

  @Override
  public String toString() {
    return "LocalVariableInfo{" +
        "localType=" + localType.getName() +
        ", localIndex=" + localIndex +
        '}';
  }
}
