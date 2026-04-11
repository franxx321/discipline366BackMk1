package back.mk1.repository;

import back.mk1.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);

    // fetch user with premios to avoid lazy loading outside a transaction
    @Query("select u from Usuario u left join fetch u.premios where u.id = :id")
    Optional<Usuario> findByIdWithPremios(@Param("id") Long id);
}

