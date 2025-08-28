package sit.int221.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sit.int221.backend.entities.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);
    
    @Query("SELECT u FROM User u WHERE u.nickName = :nickName")
    Optional<User> findByNickname(@Param("nickName") String nickName);
    
    @Query("SELECT u FROM User u WHERE u.verificationToken = :verificationToken")
    Optional<User> findByVerificationToken(@Param("verificationToken") String verificationToken);
    
    @Query("SELECT u FROM User u WHERE u.resetToken = :resetToken")
    Optional<User> findByResetToken(@Param("resetToken") String resetToken);
    
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email")
    boolean existsByEmail(@Param("email") String email);
    
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.nickName = :nickName")
    boolean existsByNickname(@Param("nickName") String nickName);
}
