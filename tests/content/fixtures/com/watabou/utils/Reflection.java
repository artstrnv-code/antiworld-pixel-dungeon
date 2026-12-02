package com.watabou.utils;
public class Reflection { public static <T> T newInstance(Class<T> cls){try{return cls.getConstructor().newInstance();}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}} }
