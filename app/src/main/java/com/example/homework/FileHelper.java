package com.example.homework;

import android.content.Context;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class FileHelper {

    private static final String BLACKLIST_FILE = "blacklist.txt";
    private static final String WHITELIST_FILE = "whitelist.txt";
    private static final int MIN_SUFFIX_MATCH = 7;

    public static final int RESULT_OK = 0;
    public static final int RESULT_EMPTY = 1;
    public static final int RESULT_ALREADY_EXISTS = 2;
    public static final int RESULT_EXISTS_IN_OTHER_LIST = 3;
    public static final int RESULT_INVALID_INDEX = 4;

    // Normalize number
    public static String normalize(String number) {
        if (number == null) return "";
        return number.replaceAll("[^0-9]", "");
    }

    //  Add number (FIXED: normalize BEFORE saving)
    public static void addNumber(Context context, String filename, String number) {
        try {
            String cleanNumber = normalize(number);
            if (cleanNumber.isEmpty()) return;

            FileOutputStream fos = context.openFileOutput(filename, Context.MODE_APPEND);
            fos.write((cleanNumber + "\n").getBytes());
            fos.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Read numbers
    public static List<String> readNumbers(Context context, String filename) {
        List<String> numbers = new ArrayList<>();
        try {
            FileInputStream fis = context.openFileInput(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));

            String line;
            while ((line = reader.readLine()) != null) {
                numbers.add(line.trim());
            }

            reader.close();
            fis.close();
        } catch (Exception e) {
            // file may not exist
        }
        return numbers;
    }

    public static void writeNumbers(Context context, String filename, List<String> numbers) {
        try {
            FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE);
            for (String number : numbers) {
                String cleanNumber = normalize(number);
                if (!cleanNumber.isEmpty()) {
                    fos.write((cleanNumber + "\n").getBytes());
                }
            }
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String otherListFile(String filename) {
        if (filename == null) return null;
        if (BLACKLIST_FILE.equals(filename)) return WHITELIST_FILE;
        if (WHITELIST_FILE.equals(filename)) return BLACKLIST_FILE;
        return null;
    }

    public static int tryAddNumberUnique(Context context, String filename, String rawNumber) {
        String cleanNumber = normalize(rawNumber);
        if (cleanNumber.isEmpty()) return RESULT_EMPTY;

        if (containsNumber(context, filename, cleanNumber)) {
            return RESULT_ALREADY_EXISTS;
        }

        String other = otherListFile(filename);
        if (other != null && containsNumber(context, other, cleanNumber)) {
            return RESULT_EXISTS_IN_OTHER_LIST;
        }

        addNumber(context, filename, cleanNumber);
        return RESULT_OK;
    }

    public static boolean updateNumberAt(Context context, String filename, int index, String newNumber) {
        return tryUpdateNumberAtUnique(context, filename, index, newNumber) == RESULT_OK;
    }

    public static int tryUpdateNumberAtUnique(Context context, String filename, int index, String rawNumber) {
        List<String> numbers = readNumbers(context, filename);
        if (index < 0 || index >= numbers.size()) return RESULT_INVALID_INDEX;

        String cleanNumber = normalize(rawNumber);
        if (cleanNumber.isEmpty()) return RESULT_EMPTY;

        String current = normalize(numbers.get(index));
        if (!current.equals(cleanNumber)) {
            String other = otherListFile(filename);
            if (other != null && containsNumber(context, other, cleanNumber)) {
                return RESULT_EXISTS_IN_OTHER_LIST;
            }
            for (int i = 0; i < numbers.size(); i++) {
                if (i == index) continue;
                if (numbersMatch(normalize(numbers.get(i)), cleanNumber)) {
                    return RESULT_ALREADY_EXISTS;
                }
            }
        }

        numbers.set(index, cleanNumber);
        writeNumbers(context, filename, numbers);
        return RESULT_OK;
    }

    public static boolean removeNumberAt(Context context, String filename, int index) {
        List<String> numbers = readNumbers(context, filename);
        if (index < 0 || index >= numbers.size()) return false;

        numbers.remove(index);
        writeNumbers(context, filename, numbers);
        return true;
    }

    // Compare numbers (CORRECT)
    public static boolean containsNumber(Context context, String filename, String number) {

        String input = normalize(number);
        if (input.isEmpty()) return false;

        List<String> numbers = readNumbers(context, filename);

        for (String n : numbers) {
            String stored = normalize(n);
            if (numbersMatch(stored, input)) {
                return true;
            }
        }

        return false;
    }

    private static boolean numbersMatch(String a, String b) {
        if (a == null || b == null) return false;
        if (a.isEmpty() || b.isEmpty()) return false;
        if (a.equals(b)) return true;

        int commonLength = Math.min(a.length(), b.length());
        if (commonLength < MIN_SUFFIX_MATCH) return false;

        int suffixLength = Math.min(commonLength, 10);
        String aSuffix = a.substring(a.length() - suffixLength);
        String bSuffix = b.substring(b.length() - suffixLength);

        if (aSuffix.equals(bSuffix)) return true;

        // Fallback when one format has an extra leading 0/country prefix.
        suffixLength = Math.min(commonLength, 8);
        if (suffixLength < MIN_SUFFIX_MATCH) return false;

        aSuffix = a.substring(a.length() - suffixLength);
        bSuffix = b.substring(b.length() - suffixLength);
        return aSuffix.equals(bSuffix);
    }


    public static boolean shouldAllow(Context context, String rawNumber) {
        if (containsNumber(context, getBlacklistFile(), rawNumber)) {
            return false;
        }
        return containsNumber(context, getWhitelistFile(), rawNumber);
    }

    public static String getBlacklistFile() {
        return BLACKLIST_FILE;
    }

    public static String getWhitelistFile() {
        return WHITELIST_FILE;
    }
}