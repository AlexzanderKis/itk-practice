package org.example;

import java.util.HashMap;
import java.util.Map;

public class FrequencyAnalysis {

//    String[] someStrings = {"String", "Map", "Serial",
//            "Iterator", "Iterator",
//            "Builder", "Builder", "Builder"};

    // ключи - элементы
    // значения - сколько раз встретился этот элемент в массиве
    // обобщённость через <T>
    public <T> Map<T, Integer> arrayToMap(T[] elements) {

        if (elements == null) {
            return new HashMap<>();
        }

        Map<T, Integer> map = new HashMap<>();

        for (T elem : elements) {
//            if (map.containsKey(elem)) {
//                map.put(elem, map.get(elem) + 1);
//            } else {
//                map.put(elem, 1);
//            }
            map.put(elem, map.getOrDefault(elem,0)+1);
        }
        return map;
    }

//    @Override
//    public String toString() {
//        return arrayToMap(someStrings).toString();
//    }
}
