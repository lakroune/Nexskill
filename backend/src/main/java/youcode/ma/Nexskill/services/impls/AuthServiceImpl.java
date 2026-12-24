package youcode.ma.Nexskill.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import youcode.ma.Nexskill.dto.requests.LoginRequest;
import youcode.ma.Nexskill.dto.requests.ForgotPasswordRequest;
import youcode.ma.Nexskill.dto.requests.RefreshTokenRequest;
import youcode.ma.Nexskill.dto.requests.ResetPasswordRequest;
import youcode.ma.Nexskill.dto.requests.VerifyEmailRequest;
import youcode.ma.Nexskill.dto.requests.ResendVerificationRequest;
import youcode.ma.Nexskill.dto.responses.LoginResponse;
import youcode.ma.Nexskill.dto.responses.ForgotPasswordResponse;
import youcode.ma.Nexskill.dto.responses.LogoutResponse;
import youcode.ma.Nexskill.dto.responses.RefreshTokenResponse;
import youcode.ma.Nexskill.dto.responses.ResetPasswordResponse;
import youcode.ma.Nexskill.dto.responses.VerifyEmailResponse;
import youcode.ma.Nexskill.dto.responses.ResendVerificationResponse;
import youcode.ma.Nexskill.dto.responses.ValidateTokenResponse;
import youcode.ma.Nexskill.dto.responses.UtilisateurResponse;
import youcode.ma.Nexskill.entities.Utilisateur;
import youcode.ma.Nexskill.entities.RefreshToken;
import youcode.ma.Nexskill.mappers.UtilisateurMapper;
import youcode.ma.Nexskill.repositories.UtilisateurRepository;
import youcode.ma.Nexskill.repositories.RefreshTokenRepository;
import youcode.ma.Nexskill.services.AuthService;
import youcode.ma.Nexskill.security.JwtService;
import youcode.ma.Nexskill.exceptions.BadRequestException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Utilisateur utilisateur = utilisateurRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable avec l'adresse e-mail : " + authentication.getName()
                ));

        UtilisateurResponse utilisateurResponse = UtilisateurMapper.toResponse(utilisateur);
        String rawRefreshToken = jwtService.generateRefreshToken(authentication);
        var refreshJwt = jwtService.decode(rawRefreshToken);
        refreshTokenRepository.save(new RefreshToken(
                jwtService.hashToken(rawRefreshToken),
                utilisateur,
                LocalDateTime.ofInstant(refreshJwt.getExpiresAt(), ZoneId.systemDefault())
        ));

        return new LoginResponse(
                utilisateurResponse,
                jwtService.generateToken(authentication),
                rawRefreshToken
        );
    }

    @Override
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        utilisateurRepository.findByEmail(request.getEmail());

        return new ForgotPasswordResponse(
                "Si cette adresse existe, un lien de réinitialisation sera envoyé"
        );
    }

    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        try {
            String rawRefreshToken = request.getRefreshToken();
            var jwt = jwtService.decode(rawRefreshToken);
            if (!"refresh".equals(jwt.getClaimAsString("type"))) {
                throw new BadRequestException("Invalid refresh token");
            }

            RefreshToken storedRefreshToken = refreshTokenRepository
                    .findByTokenHashAndRevokedFalse(jwtService.hashToken(rawRefreshToken))
                    .orElseThrow(() -> new BadRequestException("Refresh token revoked or not found"));

            if (storedRefreshToken.isExpired()
                    || !storedRefreshToken.getUtilisateur().getEmail().equals(jwt.getSubject())) {
                throw new BadRequestException("Invalid refresh token");
            }

            List<String> roles = jwt.getClaimAsStringList("roles");
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    jwt.getSubject(),
                    null,
                    roles == null
                            ? List.of()
                            : roles.stream().map(SimpleGrantedAuthority::new).toList()
            );

            return new RefreshTokenResponse(jwtService.generateToken(authentication));
        } catch (BadRequestException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new BadRequestException("Invalid or expired refresh token");
        }
    }

    @Override
    public ResetPasswordResponse resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid password reset request"));

        utilisateur.setPassword(passwordEncoder.encode(request.getNewPassword()));
        utilisateurRepository.save(utilisateur);

        return new ResetPasswordResponse("Mot de passe réinitialisé avec succès");
    }

    @Override
    public VerifyEmailResponse verifyEmail(VerifyEmailRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email verification request"));

        utilisateur.setEmailVerified(true);
        utilisateurRepository.save(utilisateur);

        return new VerifyEmailResponse("Adresse e-mail vérifiée avec succès");
    }

    @Override
    public ResendVerificationResponse resendVerification(ResendVerificationRequest request) {
        utilisateurRepository.findByEmail(request.getEmail());

        return new ResendVerificationResponse(
                "Si cette adresse existe, un nouveau lien de vérification sera envoyé"
        );
    }

    @Override
    public ValidateTokenResponse validateToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BadRequestException("Authorization Bearer token is required");
        }

        try {
            var jwt = jwtService.decode(authorization.substring(7));
            if (!"access".equals(jwt.getClaimAsString("type"))) {
                throw new BadRequestException("Only access tokens can be validated");
            }

            return new ValidateTokenResponse(
                    true,
                    jwt.getSubject(),
                    jwt.getExpiresAt(),
                    "Token is valid"
            );
        } catch (BadRequestException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new BadRequestException("Invalid or expired token");
        }
    }

    @Override
    public LogoutResponse logout(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BadRequestException("Authorization Bearer token is required");
        }

        try {
            var jwt = jwtService.decode(authorization.substring(7));
            if (!"access".equals(jwt.getClaimAsString("type"))) {
                throw new BadRequestException("Only access tokens can be used for logout");
            }
            var activeRefreshTokens = refreshTokenRepository
                    .findByUtilisateurEmailAndRevokedFalse(jwt.getSubject());
            activeRefreshTokens.forEach(refreshToken -> refreshToken.setRevoked(true));
            refreshTokenRepository.saveAll(activeRefreshTokens);
        } catch (RuntimeException exception) {
            throw new BadRequestException("Invalid or expired access token");
        }

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BadRequestException("Authorization Bearer token is required");
        }

        return new LogoutResponse("Déconnexion réussie");
    }
}
