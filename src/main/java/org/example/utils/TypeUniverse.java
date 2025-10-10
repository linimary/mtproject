package org.example.utils;

import java.util.HashMap;
import java.util.Map;

public class TypeUniverse {

  private static final Map<String, Class<?>> predefinedTypes = new HashMap<>();

  static {
    predefinedTypes.put("int", int.class);
    predefinedTypes.put("double", double.class);
    predefinedTypes.put("bool", boolean.class);
    predefinedTypes.put("char", char.class);
    predefinedTypes.put("string", String.class);
  }

  public static Class<?> getType(String name) {
    return predefinedTypes.get(name);
  }

  public static boolean isType(String name) {
    return predefinedTypes.containsKey(name);
  }

  public static void addType(String name, Class<?> javaType) {
    predefinedTypes.put(name, javaType);
  }
}
