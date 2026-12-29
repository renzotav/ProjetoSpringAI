package com.renzo.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.google.genai.transcription.GoogleGenAiTranscriptionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
public class GenAiTranscriptionModelIT {

    @Autowired
    GoogleGenAiTranscriptionModel googleGenAiTranscriptionModel;

    @ParameterizedTest
    @CsvSource({
            "Gravação.m4a, R$ 100",
            "Gravação (2).m4a, R$ 50"
    })
    public void should_containExpectedKeywords_when_audioFilesAreProcessed(String fileName, String expectedKeyWord){
        ClassPathResource recording = new ClassPathResource("audio/" + fileName);

        String response = googleGenAiTranscriptionModel.transcribe(recording);

        assertThat(response).contains(expectedKeyWord);
        System.out.println(response);
    }
}
