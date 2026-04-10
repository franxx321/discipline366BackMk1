package back.mk1.controller;

import back.mk1.domain.Rol;
import back.mk1.dto.RolDto;
import back.mk1.service.RolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RolController {

    @Autowired
    private RolService rolService;

    @GetMapping
    public List<RolDto> all() { return rolService.all().stream().map(RolDto::fromEntity).toList(); }

    @GetMapping("/{id}")
    public ResponseEntity<RolDto> get(@PathVariable Long id) {
        return rolService.get(id).map(RolDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public RolDto create(@RequestBody RolDto dto) { Rol saved = rolService.save(dto.toEntity()); return RolDto.fromEntity(saved); }

    @PutMapping("/{id}")
    public ResponseEntity<RolDto> update(@PathVariable Long id, @RequestBody RolDto dto) {
        Rol r = dto.toEntity();
        return rolService.update(id, r).map(RolDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!rolService.exists(id)) return ResponseEntity.notFound().build();
        rolService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

