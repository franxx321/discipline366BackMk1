package back.mk1.repository;

import back.mk1.domain.Objetivo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public interface ObjetivoRepository extends JpaRepository<Objetivo, Long> {

	@EntityGraph(attributePaths = {"meta"})
	Optional<Objetivo> findWithMetaById(Long id);
	java.util.List<Objetivo> findByMetaId(Long metaId);
	java.util.List<Objetivo> findByMetaIdAndStreakDeadlineLessThanEqual(Long metaId, Timestamp deadline);
	long countByMetaIdAndStreakDeadlineLessThanEqual(Long metaId, Timestamp deadline);
	List<Objetivo> findByMetaUsuarioId(Long usuarioId);
	List<Objetivo> findByMetaUsuarioIdAndStreakDeadlineGreaterThanEqualAndStreakDeadlineLessThanOrderByStreakDeadlineAsc(Long usuarioId, Timestamp dayStart, Timestamp nextDayStart);
}
