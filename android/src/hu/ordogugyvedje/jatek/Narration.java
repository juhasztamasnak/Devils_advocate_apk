package hu.ordogugyvedje.jatek;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

final class Narration {
    static String asset(String statement) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(statement.getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder("narration/");
            for (byte b : digest) name.append(String.format(Locale.ROOT, "%02x", b & 255));
            return name.append(".mp3").toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }
}
