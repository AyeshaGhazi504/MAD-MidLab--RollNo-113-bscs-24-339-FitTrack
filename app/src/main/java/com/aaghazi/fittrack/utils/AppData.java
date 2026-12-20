package com.aaghazi.fittrack.utils;

/** Holds the last calculated result so the Tips tab and the notification can use it. */
public class AppData {
    public static int lastCategoryIndex = -1; // -1 means nothing calculated yet
    public static String lastName = "";

    private AppData() { }
}