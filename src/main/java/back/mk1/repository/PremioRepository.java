package back.mk1.repository;

import back.mk1.domain.Premio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PremioRepository extends JpaRepository<Premio, Long> {

    List<Premio> findByRachaRequeridaLessThanEqual(Integer racha);
}

