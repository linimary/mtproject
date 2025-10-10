package org.example;

import java.util.HashMap;
import java.util.Map;
import org.example.utils.LocalVariableInfo;


public class Table {

  private final Map<String, LocalVariableInfo> variables = new HashMap<>();
  private int nextIndex = 1;

  public void addVariable(String name, Class<?> type) {
    if (variables.containsKey(name)) {
      return;
    }
    variables.put(name, new LocalVariableInfo(type, nextIndex++));
  }

  public void addVariable(String name, LocalVariableInfo info) {
    if (variables.containsKey(name)) {
      return;
    }

    if (info.getLocalIndex() <= 0) {
      info = new LocalVariableInfo(info.getLocalType(), nextIndex++);
    } else if (info.getLocalIndex() >= nextIndex) {
      nextIndex = info.getLocalIndex() + 1;
    }
    variables.put(name, info);
  }

  public LocalVariableInfo getVariableInfo(String name) {
    return variables.get(name);
  }

  public boolean containsVariable(String name) {
    return variables.containsKey(name);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder("Variables:\n");
    variables.forEach((name, info) -> sb.append(name)
        .append(" -> ")
        .append(info.getLocalType().getSimpleName())
        .append(" @ ")
        .append(info.getLocalIndex())
        .append("\n"));
    return sb.toString();
  }
}
