package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Mer {
    public List<List<String>> groupAnagrams(String[] strs) {

        Map<String, List<String>> hs = new HashMap<>();

        for (String str : strs) {
            char[] chars = str.toCharArray();
            Arrays.sort(chars);
            String s = String.valueOf(chars);

            if (!hs.containsKey(s)) {
                hs.put(s, new ArrayList<>());
            }

            hs.get(s).add(str);

        }

        return new ArrayList<>(hs.values());
    }
}
