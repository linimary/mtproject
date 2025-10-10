package org.example;

import java.util.HashMap;
import java.util.Map;

public class Table {

  private final Map<String, Integer> variables = new HashMap<>();
  private int nextIndex = 1;

  public void addVariable(String name) {
    if (variables.containsKey(name)) {
      variables.get(name);
      return;
    }
    int index = nextIndex++;
    variables.put(name, index);
  }

  public int getVariableIndex(String name) {
    return variables.getOrDefault(name, -1);
  }

  public boolean containsVariable(String name) {
    return variables.containsKey(name);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder("Variables:\n");
    for (Map.Entry<String, Integer> entry : variables.entrySet()) {
      sb.append(entry.getKey()).append(" -> ").append(entry.getValue()).append("\n");
    }
    return sb.toString();
  }
}
