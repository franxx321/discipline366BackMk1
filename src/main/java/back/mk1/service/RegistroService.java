package back.mk1.service;

import back.mk1.domain.Premio;
import back.mk1.domain.Registro;
import back.mk1.domain.Usuario;
import back.mk1.repository.RegistroRepository;
import back.mk1.security.CurrentUserService;
import back.mk1.security.UserDetailsServiceImpl;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RegistroService {
    private final RegistroRepository registroRepository;


    private final CurrentUserService currentUserService;

    private final UsuarioService usuarioService;

    private final PremioService premioService;

    public RegistroService(RegistroRepository registroRepository, CurrentUserService currentUserService, UsuarioService usuarioService, PremioService premioService ) {
        this.registroRepository = registroRepository;
        this.currentUserService = currentUserService;
        this.usuarioService = usuarioService;
        this.premioService = premioService;
    }

    public List<Registro> all() { return registroRepository.findAll(); }
    public Optional<Registro> get(Long id) { return registroRepository.findById(id); }
    public Registro save(Registro r) {
        ZoneId zone = ZoneId.systemDefault();

        Instant startToday = LocalDate.now(zone).atStartOfDay(zone).toInstant();
        Instant startYesterday = LocalDate.now(zone).minusDays(1).atStartOfDay(zone).toInstant();
        Instant startDayBeforeYesterday = LocalDate.now(zone).minusDays(2).atStartOfDay(zone).toInstant();

        r.setFechaRegistro(Timestamp.from(Instant.now()));
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        Usuario usuario = (uid == null) ? null : usuarioService.get(uid).orElse(null);
        //TECHDEBT estas lineas van a ser posiblemente el primer cuello de botella que encontremos
        //  si tenemos muchas creaciones de registros
        if ( usuario != null){
            if (usuario.getUltimoRegistro().before(Timestamp.from(startDayBeforeYesterday))) {
                usuario.setRacha(1);
            }
            else if (usuario.getUltimoRegistro().after(Timestamp.from(startYesterday)) && usuario.getUltimoRegistro().before(Timestamp.from(startToday))) {
                usuario.incrementRacha();
                List<Premio> eligiblePremios = premioService.findByRachaMinima(usuario.getRacha());

                // Current premiums
                List<Premio> ownedPremios = usuario.getPremios();
                if (ownedPremios == null) {
                    ownedPremios = new ArrayList<>();
                }

                // Only add the premiums that the user doesn't already own
                boolean unlockedNew = false;
                for (Premio p : eligiblePremios) {
                    if (!ownedPremios.contains(p)) {
                        ownedPremios.add(p);
                        unlockedNew = true;
                    }
                }
                if (unlockedNew) {
                    usuario.setPremios(ownedPremios);
                }
            }

        }

        // If user couldn't be resolved from token, return unauthorized behaviour by throwing
        if (usuario == null) throw new IllegalStateException("Authenticated user not found");
        usuario.setUltimoRegistro(r.getFechaRegistro());
        usuarioService.update(usuario);
        return registroRepository.save(r);
    }
    public Optional<Registro> update(Long id, Registro r) {
        return registroRepository.findById(id).map(existing -> { r.setId(existing.getId()); return registroRepository.save(r); });
    }
    public void delete(Long id) { registroRepository.deleteById(id); }
    public boolean exists(Long id) { return registroRepository.existsById(id); }

    public java.util.List<Registro> findByObjetivoId(Long objetivoId) { return registroRepository.findByObjetivoId(objetivoId); }
}

