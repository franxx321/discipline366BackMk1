package back.mk1.repository;

import back.mk1.domain.objetivos.Objetivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjetivoRepository extends JpaRepository<Objetivo, Long> {
	java.util.List<Objetivo> findByMetaId(Long metaId);
}

