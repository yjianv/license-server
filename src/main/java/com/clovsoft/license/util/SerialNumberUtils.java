package com.clovsoft.license.util;

import java.util.Random;

/**
 * @author tommy.yang
 */
public class SerialNumberUtils {
    public static String generateSerialNumber(int length) {
        char[] pattern = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
        String result = "";
        int n = pattern.length;
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            int rnd = random.nextInt(n);
            result += pattern[rnd];
        }
        return result;
    }

    public static String generateComplexSerialNumber(int length) {
        // 去掉了字母 O
        char[] pattern = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'};
        String result = "";
        int n = pattern.length;
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            int rnd = random.nextInt(n);
            result += pattern[rnd];
        }
        return result;
    }
}
