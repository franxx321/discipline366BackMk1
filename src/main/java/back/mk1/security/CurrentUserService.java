package back.mk1.security;

import back.mk1.domain.Usuario;
import back.mk1.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;
import java.util.Optional;

import back.mk1.security.JwtUtil;

/**
 * Helper service to obtain the currently authenticated user (domain Usuario) or username
 * from the SecurityContext. Safe to call from any @Service or @Component.
 */
@Service
public class CurrentUserService {

    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;

    public CurrentUserService(UsuarioRepository usuarioRepository, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Return the current username if present in the SecurityContext.
     */
    public Optional<String> getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Optional.empty();
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails) {
            return Optional.of(((UserDetails) principal).getUsername());
        }
        if (principal instanceof String) {
            // In some cases the principal might be the username string
            return Optional.of((String) principal);
        }
        return Optional.empty();
    }

    /**
     * Fetch the domain Usuario for the currently authenticated user.
     */
    public Optional<Usuario> getCurrentUser() {
        return getCurrentUsername().flatMap(usuarioRepository::findByUsername);
    }

    /**
     * Convenience: current user's id if available.
     */
    public Optional<Long> getCurrentUserId() {
        // Try to obtain uid from the JWT token first (avoids DB lookup)
        Optional<Long> fromToken = getCurrentToken().map(jwtUtil::extractUserId).filter(Objects::nonNull);
        if (fromToken.isPresent()) return fromToken;

        // Fallback to DB lookup by username
        return getCurrentUser().map(Usuario::getId);
    }

    /**
     * Return the raw JWT token from the current HTTP request Authorization header, if present.
     * Works when called during an HTTP request thread. Returns Optional.empty() otherwise.
     */
    public Optional<String> getCurrentToken() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return Optional.empty();
        HttpServletRequest req = attrs.getRequest();
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null) return Optional.empty();
        if (authHeader.startsWith("Bearer ")) return Optional.of(authHeader.substring(7));
        return Optional.of(authHeader);
    }
}

