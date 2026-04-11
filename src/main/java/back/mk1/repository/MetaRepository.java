package back.mk1.repository;

import back.mk1.domain.Meta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetaRepository extends JpaRepository<Meta, Long> {
	java.util.List<Meta> findByUsuarioId(Long usuarioId);
}

