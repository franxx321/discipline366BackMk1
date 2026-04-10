package back.mk1.controller;

import back.mk1.domain.Usuario;
import back.mk1.dto.UsuarioDto;
import back.mk1.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioDto> all() {
        return usuarioService.all().stream().map(UsuarioDto::fromEntity).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDto> get(@PathVariable Long id) {
        return usuarioService.get(id).map(UsuarioDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public UsuarioDto create(@RequestBody UsuarioDto usuarioDto) {
        Usuario u = usuarioDto.toEntity();
        Usuario saved = usuarioService.save(u);
        return UsuarioDto.fromEntity(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDto> update(@PathVariable Long id, @RequestBody UsuarioDto usuarioDto) {
        Usuario u = usuarioDto.toEntity();
        return usuarioService.update(id, u).map(UsuarioDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!usuarioService.exists(id)) return ResponseEntity.notFound().build();
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDto> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) return ResponseEntity.status(401).build();
        return usuarioService.findByUsername(auth.getName())
                .map(UsuarioDto::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(401).build());
    }
}

