package com.telusko.SpringEcom.service;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Base64;

@Service
public class AiImageGenService {

    @Autowired
    private ImageModel imageModel;

    public byte[] generateImage(String imagePrompt) throws IOException {
        OpenAiImageOptions openAiImageOptions = OpenAiImageOptions.builder()
                .N(1)
                .width(1024)
                .height(1024)
                .quality("high")
                .model("gpt-image-1")
                .build();

        ImageResponse imageResponse =  imageModel.call(new ImagePrompt(imagePrompt,openAiImageOptions));
        String b64 = imageResponse.getResult().getOutput().getB64Json();

        return Base64.getDecoder().decode(b64);
    }
}
