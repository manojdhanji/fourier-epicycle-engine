package com.math.fourier.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.math.fourier.model.FourierCoefficient;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class FourierCoefficientLoader {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<FourierCoefficient> loadFromJson(File file) throws IOException {
        return mapper.readValue(file, new TypeReference<List<FourierCoefficient>>() {
        });
    }

    public static List<FourierCoefficient> loadFromResource(String resourceName) throws IOException {
        InputStream is = FourierCoefficientLoader.class.getClassLoader().getResourceAsStream(resourceName);
        if (is == null) {
            throw new FileNotFoundException("Resource not found: " + resourceName);
        }
        return mapper.readValue(is, new TypeReference<List<FourierCoefficient>>() {
        });
    }

}

