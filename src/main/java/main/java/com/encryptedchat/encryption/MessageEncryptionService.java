package main.java.com.encryptedchat.encryption;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;


@Service
public class MessageEncryptionService {

    private static final int[] PRIMES_BEFORE_100 = new int[]{2,3,5,7,11,13,17,19,23,29};//,31,37,41,43,47,53,59,61,67,71,73,79,83,89,97};

    public static String encrypt(String text, String cipherKey) {
        int offset = Integer.parseInt(cipherKey) % 26;
        StringBuffer result= new StringBuffer();

        for (int i=0; i<text.length(); i++)
        {
            if (Character.isUpperCase(text.charAt(i)))
            {
                char ch = (char)(((int)text.charAt(i) +
                        offset - 65) % 26 + 65);
                result.append(ch);
            }
            else if (Character.isLowerCase(text.charAt(i)))
            {
                char ch = (char)(((int)text.charAt(i) +
                        offset - 97) % 26 + 97);
                result.append(ch);
            } else {
                result.append(text.charAt(i));
            }
        }
        return result.toString();
    }

    public static String decrypt(String text, String cipherKey) {
        int shift = Integer.parseInt(cipherKey) % 26;
        return encrypt(text, 26-shift + "");
    }


    public HashMap<String, Integer> generateParams (){
        SecureRandom random = new SecureRandom();

        HashMap<String, Integer> params = new HashMap<>();
        params.put("p1", PRIMES_BEFORE_100[random.nextInt(0, PRIMES_BEFORE_100.length - 1)]);
        params.put("p2", PRIMES_BEFORE_100[random.nextInt(0, PRIMES_BEFORE_100.length - 1)]);
        while (Objects.equals(params.get("p2"), params.get("p1"))) {
            params.put("p2", PRIMES_BEFORE_100[random.nextInt(0, PRIMES_BEFORE_100.length - 1)]);
        }
        params.put("secretKey", random.nextInt(2, 20));
        return params;
    }
}
