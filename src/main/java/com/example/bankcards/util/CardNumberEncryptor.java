package com.example.bankcards.util;

import com.google.crypto.tink.CleartextKeysetHandle;
import com.google.crypto.tink.DeterministicAead;
import com.google.crypto.tink.JsonKeysetReader;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.daead.DeterministicAeadConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.GeneralSecurityException;

@Component
public class CardNumberEncryptor {

    @Value("${TINK_KEYSET_BASE64}")
    private String keyset;
    private DeterministicAead aead;

    @PostConstruct
    public void init() {
        try {
            DeterministicAeadConfig.register();

            String jsonKeyset = new String(Base64.getDecoder().decode(keyset), StandardCharsets.UTF_8);
            KeysetHandle handle = CleartextKeysetHandle.read(JsonKeysetReader.withString(jsonKeyset));
            this.aead = handle.getPrimitive(DeterministicAead.class);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] encrypt(String cardNumber){
        try {
            return aead.encryptDeterministically(cardNumber.getBytes(StandardCharsets.UTF_8), new byte[0]);
        }catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String decrypt(byte[] encryptedCardNumber){
        try {
            return new String(aead.decryptDeterministically(encryptedCardNumber, new byte[0]), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }
}
