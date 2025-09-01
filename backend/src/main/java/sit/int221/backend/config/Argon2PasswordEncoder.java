package sit.int221.backend.config;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class Argon2PasswordEncoder implements PasswordEncoder {
    
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int ITERATIONS = 3;
    private static final int MEMORY = 65536; // 64MB
    private static final int PARALLELISM = 4;
    
    private final SecureRandom random = new SecureRandom();
    
    @Override
    public String encode(CharSequence rawPassword) {
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        
        Argon2Parameters.Builder builder = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                .withSalt(salt)
                .withIterations(ITERATIONS)
                .withMemoryAsKB(MEMORY / 1024)
                .withParallelism(PARALLELISM);
        
        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(builder.build());
        
        byte[] hash = new byte[HASH_LENGTH];
        generator.generateBytes(rawPassword.toString().toCharArray(), hash);
        
        // Format: $argon2id$v=19$m=65536,t=3,p=4$<base64-salt>$<base64-hash>
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = Base64.getEncoder().encodeToString(hash);
        
        return String.format("$argon2id$v=19$m=%d,t=%d,p=%d$%s$%s", 
                MEMORY, ITERATIONS, PARALLELISM, saltBase64, hashBase64);
    }
    
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            // Parse Argon2 format: $argon2id$v=19$m=65536,t=3,p=4$<salt>$<hash>
            if (!encodedPassword.startsWith("$argon2id$")) {
                return false;
            }
            
            String[] parts = encodedPassword.split("\\$");
            if (parts.length != 6) {
                return false;
            }
            
            // Parse parameters: v=19$m=65536,t=3,p=4
            String params = parts[3];
            String[] paramPairs = params.split(",");
            
            int memory = 65536;
            int iterations = 3;
            int parallelism = 4;
            
            for (String pair : paramPairs) {
                if (pair.startsWith("m=")) {
                    memory = Integer.parseInt(pair.substring(2));
                } else if (pair.startsWith("t=")) {
                    iterations = Integer.parseInt(pair.substring(2));
                } else if (pair.startsWith("p=")) {
                    parallelism = Integer.parseInt(pair.substring(2));
                }
            }
            
            // Decode salt and hash
            String saltBase64 = parts[4];
            String hashBase64 = parts[5];
            
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            byte[] hash = Base64.getDecoder().decode(hashBase64);
            
            // Recreate Argon2 parameters
            Argon2Parameters.Builder builder = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                    .withSalt(salt)
                    .withIterations(iterations)
                    .withMemoryAsKB(memory / 1024)
                    .withParallelism(parallelism);
            
            Argon2BytesGenerator generator = new Argon2BytesGenerator();
            generator.init(builder.build());
            
            byte[] testHash = new byte[HASH_LENGTH];
            generator.generateBytes(rawPassword.toString().toCharArray(), testHash);
            
            return java.util.Arrays.equals(hash, testHash);
            
        } catch (Exception e) {
            return false;
        }
    }
}
