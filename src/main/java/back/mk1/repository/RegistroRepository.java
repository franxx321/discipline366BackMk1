package back.mk1.repository;

import back.mk1.domain.Registro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistroRepository extends JpaRepository<Registro, Long> {
	java.util.List<Registro> findByObjetivoId(Long objetivoId);
}

