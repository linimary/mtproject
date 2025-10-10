package org.example.utils;

public record FieldInfo(String name, Class<?> type, long arraySize) {

  @Override
  public String toString() {
    if (arraySize > 0) {
      return String.format("FieldInfo{name='%s', type=%s[%d]}", name, type.getSimpleName(),
          arraySize);
    }

    return String.format("FieldInfo{name='%s', type=%s}", name, type.getSimpleName());
  }
}
