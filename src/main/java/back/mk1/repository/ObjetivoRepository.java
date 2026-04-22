package back.mk1.repository;

import back.mk1.domain.Objetivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface ObjetivoRepository extends JpaRepository<Objetivo, Long> {
	java.util.List<Objetivo> findByMetaId(Long metaId);
	java.util.List<Objetivo> findByMetaIdAndDeadlineLessThanEqual(Long metaId, Timestamp deadline);
	long countByMetaIdAndDeadlineLessThanEqual(Long metaId, Timestamp deadline);
	List<Objetivo> findByMetaUsuarioId(Long usuarioId);
	List<Objetivo> findByMetaUsuarioIdAndDeadlineGreaterThanEqualAndDeadlineLessThanOrderByDeadlineAsc(Long usuarioId, Timestamp dayStart, Timestamp nextDayStart);
}
