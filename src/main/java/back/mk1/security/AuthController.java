package back.mk1.security;

import back.mk1.domain.Rol;
import back.mk1.domain.Usuario;
import back.mk1.dto.RegisterDto;
import back.mk1.repository.RolRepository;
import back.mk1.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body("Bad credentials");
        }
        // include user id in token so clients/services can read it without DB lookup
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername()).orElse(null);
        Long uid = usuario != null ? usuario.getId() : null;
        String token = jwtUtil.generateToken(request.getUsername(), uid);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDto request) {
        if (usuarioRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        // use DTO mapping to create a domain user, then encode the password before saving
        Usuario u = request.toEntity();
        u.setPwd(passwordEncoder.encode(u.getPwd()));

        // assign a default role
        Rol role = rolRepository.findAll().stream().findFirst().orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_USER");
            return rolRepository.save(r);
        });
        u.setRoles(Collections.singletonList(role));

        usuarioRepository.save(u);
        String token = jwtUtil.generateToken(u.getUsername(), u.getId());
        return ResponseEntity.ok(new AuthResponse(token));
    }
}

