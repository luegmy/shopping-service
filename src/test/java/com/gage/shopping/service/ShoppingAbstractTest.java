package com.gage.shopping.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@ExtendWith(MockitoExtension.class)
public abstract class ShoppingAbstractTest {

	public <T> T convertToObject(String pathJson, Class<T> tclass) throws Exception {

		ObjectMapper mapper = new ObjectMapper();
		mapper.registerModule(new Jdk8Module());
		mapper.registerModule(new JavaTimeModule());
		return mapper.readValue(getJsonFromPath(pathJson), tclass);
	}

	private String getJsonFromPath(String pathJson) throws Exception {

		InputStream inputStream = getClass().getClassLoader().getResourceAsStream(pathJson);

		if (inputStream == null) {
			throw new IllegalArgumentException("No se encontró el archivo JSON en: " + pathJson);
		}

		return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
	}

}
