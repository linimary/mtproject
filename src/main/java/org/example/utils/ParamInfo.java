package org.example.utils;

public record ParamInfo(String name, int index, Class<?> type) {

  @Override
  public String toString() {
    return String.format("ParamInfo{name='%s', index=%d, type=%s}", name, index, type.getName());
  }
}