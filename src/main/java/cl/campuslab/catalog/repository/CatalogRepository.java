
package cl.campuslab.catalog.repository;

import cl.campuslab.catalog.entity.CatalogResource;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CatalogRepository
        extends JpaRepository<CatalogResource, Long> {

    List<CatalogResource> findByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM CatalogResource r WHERE r.id = :id")
    Optional<CatalogResource> buscarParaActualizar(
            @Param("id") Long id
    );
}
