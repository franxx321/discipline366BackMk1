package back.mk1.controller;

import back.mk1.domain.Objetivo;
import back.mk1.dto.ObjetivoDiaDto;
import back.mk1.dto.ObjetivoDto;
import back.mk1.dto.ObjetivoLightDto;
import back.mk1.service.ObjetivoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/objetivos")
public class ObjetivoController {

    @Autowired
    private ObjetivoService objetivoService;
    @Autowired
    private back.mk1.security.CurrentUserService currentUserService;
    @Autowired
    private back.mk1.service.MetaService metaService;

    @GetMapping
    public List<ObjetivoDto> all() { return objetivoService.all().stream().map(ObjetivoDto::fromEntity).toList(); }

    @GetMapping("/dia")
    public ResponseEntity<List<ObjetivoDiaDto>> byDay(@RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();

        List<ObjetivoDiaDto> list = objetivoService.findByUsuarioIdAndFecha(uid, fecha);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/meta/{metaId}/light")
    public ResponseEntity<java.util.List<ObjetivoLightDto>> byMetaLight(@PathVariable Long metaId) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();

        // verify meta exists and is owned by current user
        var metaOpt = metaService.get(metaId);
        if (metaOpt.isEmpty()) return ResponseEntity.notFound().build();
        var meta = metaOpt.get();
        if (meta.getUsuario() == null || !uid.equals(meta.getUsuario().getId())) return ResponseEntity.status(403).build();

        java.util.List<Objetivo> objetivos = objetivoService.findByMetaId(metaId);

        java.util.List<ObjetivoLightDto> list = objetivos.stream().map(ObjetivoLightDto::fromEntity).toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ObjetivoDto> get(@PathVariable Long id) {
        return objetivoService.get(id).map(ObjetivoDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ObjetivoDto create(@RequestBody ObjetivoDto dto) {
        // creation of specific Objetivo subtype should be handled in service; here we return NotImplemented if necessary
        return ObjetivoDto.fromEntity(objetivoService.save(dto.toEntity()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ObjetivoDto> update(@PathVariable Long id, @RequestBody ObjetivoDto dto) {
        // update via DTO to entity mapping of abstract type is not implemented here
        return objetivoService.update(id, dto.toEntity()).map(ObjetivoDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!objetivoService.exists(id)) return ResponseEntity.notFound().build();
        objetivoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

