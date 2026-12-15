package com.ag.tripplanner.converter;

import tools.jackson.databind.util.StdConverter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TemperatureConverter extends StdConverter<String, Integer> {
    private static final Pattern INT_PATTERN = Pattern.compile("-?\\d+");
    @Override
    public Integer convert(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        Matcher matcher = INT_PATTERN.matcher(value);
        boolean hasInt = matcher.find();
        if(hasInt){
            return Integer.parseInt(matcher.group(0));
        }
        return 0;
    }
}
