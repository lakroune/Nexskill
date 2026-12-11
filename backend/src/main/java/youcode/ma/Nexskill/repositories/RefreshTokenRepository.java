package youcode.ma.Nexskill.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import youcode.ma.Nexskill.entities.RefreshToken;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);

    List<RefreshToken> findByUtilisateurEmailAndRevokedFalse(String email);
}
