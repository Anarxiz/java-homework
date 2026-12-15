package org.example.task3;

import java.util.LinkedHashMap;
import java.util.Map;

public class FrequencyCounter {

    public static void main(String[] args){
        String[] words = {"up", "down", "up", "up", "left"};
        Integer[] numbers = {3, 1, 3, 3, 7, 1};

        System.out.println(FrequencyCounter.frequency(words));
        System.out.println(FrequencyCounter.frequency(numbers));
    }

    public static <T> Map<T, Long> frequency(T[] items){
        Map<T, Long> frequencyCounter = new LinkedHashMap<>();

        if (items == null) {
            return frequencyCounter;
        }

        for (T item : items){
            // null тоже считаю как значение
            frequencyCounter.merge(item, 1L, Long::sum);
        }

        return frequencyCounter;
    }
}
