package com.benjamin.jiaa.jiaa.utils;

import java.util.ArrayList;
import java.util.List;

public class StringUtils {

    public static boolean isPalindrome(String str) {
        if (str == null) {
            return false;
        }
        return new StringBuilder(str).reverse().toString().equals(str);
    }

    public static List<String> printAllPalindromes(String str) {
        List<String> palindromes = new ArrayList<>();
        List<String> substrings = printAllSubstrings(str);
        for (String s : substrings) {
            if (isPalindrome(s)) {
                palindromes.add(s);
            }
        }
        return palindromes;
    }

    public static List<String> printAllSubstrings(String str) {
        
        List<String> substrings = new ArrayList<>();
        int length = str.length();
        for (int i = 0; i < length; i++) {
            for (int j = i + 1; j <= length; j++) {
                substrings.add(str.substring(i, j));
            }
        }
        return substrings;
    };

    public static String listToString(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    };

    public static void main(String[] args) {
        String testString = "abc";
        List<String> substrings = printAllSubstrings(testString);
        System.out.println(listToString(substrings));
        String palindromeTest = "racecar";
        System.out.println("Is '" + palindromeTest + "' a palindrome? " + isPalindrome(palindromeTest));
        List<String> palindromes = printAllPalindromes(palindromeTest);
        System.out.println("All palindromes in '" + palindromeTest + "':");
        System.out.println(listToString(palindromes));
    }

}
