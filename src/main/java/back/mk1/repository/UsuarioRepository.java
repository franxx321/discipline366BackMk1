package back.mk1.repository;

import back.mk1.domain.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);

    // fetch user with premios to avoid lazy loading outside a transaction
    @Query("select u from Usuario u left join fetch u.premios where u.id = :id")
    Optional<Usuario> findByIdWithPremios(@Param("id") Long id);

    @Query("SELECT u FROM Usuario u LEFT JOIN u.metas m GROUP BY u ORDER BY MAX(COALESCE(m.currentStreak, 0)) DESC")
    List<Usuario> findAllSortedByMaxStreak();

    @Query(value = "SELECT u FROM Usuario u LEFT JOIN u.metas m GROUP BY u ORDER BY MAX(COALESCE(m.currentStreak, 0)) DESC",
           countQuery = "SELECT count(u) FROM Usuario u")
    Page<Usuario> findAllSortedByMaxStreak(Pageable pageable);
}
