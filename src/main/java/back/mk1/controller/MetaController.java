package back.mk1.controller;

import back.mk1.domain.Meta;
import back.mk1.dto.MetaDto;
import back.mk1.dto.MetaLightDto;
import back.mk1.service.MetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metas")
public class MetaController {

    @Autowired
    private MetaService metaService;

    @GetMapping
    public List<MetaDto> all() { return metaService.all().stream().map(MetaDto::fromEntity).toList(); }

    @GetMapping("/light")
    public List<MetaLightDto> myMetasLight() {
        return metaService.findByCurrentUser().stream().map(MetaLightDto::fromEntity).toList();
    }
    @GetMapping("/{id}")
    public ResponseEntity<MetaDto> get(@PathVariable Long id) {
        return metaService.get(id).map(MetaDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public MetaDto create(@RequestBody MetaDto dto) {
        Meta meta = dto.toEntity();
        Meta saved = metaService.save(meta);
        return MetaDto.fromEntity(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetaDto> update(@PathVariable Long id, @RequestBody MetaDto dto) {
        Meta m = dto.toEntity();
        return metaService.update(id, m).map(MetaDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!metaService.exists(id)) return ResponseEntity.notFound().build();
        metaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

