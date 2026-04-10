package back.mk1.controller;

import back.mk1.domain.Permiso;
import back.mk1.dto.PermisoDto;
import back.mk1.service.PermisoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permisos")
public class PermisoController {

    @Autowired
    private PermisoService permisoService;

    @GetMapping
    public List<PermisoDto> all() { return permisoService.all().stream().map(PermisoDto::fromEntity).toList(); }

    @GetMapping("/{id}")
    public ResponseEntity<PermisoDto> get(@PathVariable Long id) {
        return permisoService.get(id).map(PermisoDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public PermisoDto create(@RequestBody PermisoDto dto) { Permiso saved = permisoService.save(dto.toEntity()); return PermisoDto.fromEntity(saved); }

    @PutMapping("/{id}")
    public ResponseEntity<PermisoDto> update(@PathVariable Long id, @RequestBody PermisoDto dto) {
        Permiso p = dto.toEntity();
        return permisoService.update(id, p).map(PermisoDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!permisoService.exists(id)) return ResponseEntity.notFound().build();
        permisoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

