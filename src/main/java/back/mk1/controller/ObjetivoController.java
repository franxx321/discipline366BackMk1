package back.mk1.controller;

import back.mk1.domain.objetivos.Objetivo;
import back.mk1.dto.ObjetivoDto;
import back.mk1.service.ObjetivoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/objetivos")
public class ObjetivoController {

    @Autowired
    private ObjetivoService objetivoService;

    @GetMapping
    public List<ObjetivoDto> all() { return objetivoService.all().stream().map(ObjetivoDto::fromEntity).toList(); }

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

