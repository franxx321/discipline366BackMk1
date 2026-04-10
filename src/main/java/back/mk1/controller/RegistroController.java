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
}

