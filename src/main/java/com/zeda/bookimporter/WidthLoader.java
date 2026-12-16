package com.zeda.bookimporter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;

public class WidthLoader {
    public static HashMap<Character, Integer> load() throws IOException {
        HashMap<Character, Integer> widths = new HashMap<>();

        try (
            InputStream input = WidthLoader.class.getResourceAsStream(
                "/assets/bookimporter/widths.txt"
            );
            InputStreamReader reader = new InputStreamReader(input
                ,StandardCharsets.UTF_8);
            BufferedReader bufferedReader = new BufferedReader(reader)
        ) {
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                if (line.isEmpty()) continue;

                int commaIndex = line.lastIndexOf(',');
                String keyStr = line.substring(0, commaIndex);
                String valueStr = line.substring(commaIndex + 1);

                char key = (keyStr.equals("\\r")) ? '\r' : keyStr.charAt(0);
                int value = Integer.parseInt(valueStr);

                widths.put(key, value);
            }
        }

        return widths;
    }
}
