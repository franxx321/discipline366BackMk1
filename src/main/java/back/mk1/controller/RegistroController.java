package back.mk1.controller;

import back.mk1.domain.Registro;
import back.mk1.dto.RegistroDto;
import back.mk1.service.RegistroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registros")
public class RegistroController {

    @Autowired
    private RegistroService registroService;
    @Autowired
    private back.mk1.service.ObjetivoService objetivoService;
    @Autowired
    private back.mk1.security.CurrentUserService currentUserService;
    @Autowired
    private back.mk1.service.MetaService metaService;

    @GetMapping
    public List<RegistroDto> all() { return registroService.all().stream().map(RegistroDto::fromEntity).toList(); }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroDto> get(@PathVariable Long id) {
        return registroService.get(id).map(RegistroDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public RegistroDto create(@RequestBody RegistroDto dto) { Registro saved = registroService.save(dto.toEntity()); return RegistroDto.fromEntity(saved); }

    @PutMapping("/{id}")
    public ResponseEntity<RegistroDto> update(@PathVariable Long id, @RequestBody RegistroDto dto) {
        Registro r = dto.toEntity();
        return registroService.update(id, r).map(RegistroDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!registroService.exists(id)) return ResponseEntity.notFound().build();
        registroService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/objetivo/{objetivoId}")
    public ResponseEntity<java.util.List<RegistroDto>> byObjetivo(@PathVariable Long objetivoId) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();

        var objOpt = objetivoService.get(objetivoId);
        if (objOpt.isEmpty()) return ResponseEntity.notFound().build();
        var obj = objOpt.get();
        if (obj.getMeta() == null) return ResponseEntity.notFound().build();

        // fetch meta via MetaService to ensure usuario is loaded and ownership can be checked reliably
        var metaOpt = metaService.get(obj.getMeta().getId());
        if (metaOpt.isEmpty()) return ResponseEntity.notFound().build();
        var meta = metaOpt.get();
        if (meta.getUsuario() == null || !uid.equals(meta.getUsuario().getId())) return ResponseEntity.status(403).build();

        java.util.List<RegistroDto> list = registroService.findByObjetivoId(objetivoId).stream().map(RegistroDto::fromEntity).toList();
        return ResponseEntity.ok(list);
    }
}

