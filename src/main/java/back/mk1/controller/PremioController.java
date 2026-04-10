package back.mk1.controller;

import back.mk1.domain.Premio;
import back.mk1.dto.PremioDto;
import back.mk1.service.PremioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/premios")
public class PremioController {

    @Autowired
    private PremioService premioService;

    @GetMapping
    public List<PremioDto> all() { return premioService.all().stream().map(PremioDto::fromEntity).toList(); }

    @GetMapping("/{id}")
    public ResponseEntity<PremioDto> get(@PathVariable Long id) {
        return premioService.get(id).map(PremioDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public PremioDto create(@RequestBody PremioDto dto) { Premio saved = premioService.save(dto.toEntity()); return PremioDto.fromEntity(saved); }

    @PutMapping("/{id}")
    public ResponseEntity<PremioDto> update(@PathVariable Long id, @RequestBody PremioDto dto) {
        Premio p = dto.toEntity();
        return premioService.update(id, p).map(PremioDto::fromEntity).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!premioService.exists(id)) return ResponseEntity.notFound().build();
        premioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

