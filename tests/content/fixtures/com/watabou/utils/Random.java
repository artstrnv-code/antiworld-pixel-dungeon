package com.watabou.utils;
public class Random { public static int depth, pushes; public static float Float(){return .5f;} public static void pushGenerator(long seed){depth++; pushes++;} public static void popGenerator(){depth--;} }
