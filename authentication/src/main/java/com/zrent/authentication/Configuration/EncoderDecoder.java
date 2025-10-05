package com.zrent.authentication.Configuration;
import java.util.Base64;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EncoderDecoder {
     public String encode(String input) {
        return Base64.getEncoder().encodeToString(input.getBytes());
    }
    public String decode(String encoded) {
        byte[] decodedBytes = Base64.getDecoder().decode(encoded);
        return new String(decodedBytes);
    }
}
