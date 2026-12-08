
package cl.campuslab.catalog.service;

import cl.campuslab.catalog.entity.CatalogResource;
import cl.campuslab.catalog.repository.CatalogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class CatalogService {

    private final CatalogRepository repository;

    public CatalogService(CatalogRepository repository) {
        this.repository = repository;
    }

    // 1. Listar recursos activos
    @Transactional(readOnly = true)
    public List<CatalogResource> listarRecursos() {
        return repository.findByActiveTrue();
    }

    // 2. Buscar recurso por ID
    @Transactional(readOnly = true)
    public CatalogResource buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Recurso no encontrado: " + id));
    }

    // 3. Crear recurso
    @Transactional
    public CatalogResource crearRecurso(CatalogResource recurso) {
        recurso.setId(null);
        recurso.setActive(true);

        validarRecurso(recurso);

        return repository.save(recurso);
    }

    // 4. Actualizar recurso
    @Transactional
    public CatalogResource actualizarRecurso(
            Long id, CatalogResource datos) {

        CatalogResource recurso = buscarPorId(id);

        recurso.setName(datos.getName());
        recurso.setType(datos.getType());
        recurso.setStock(datos.getStock());

        validarRecurso(recurso);

        return repository.save(recurso);
    }

    // 5. Desactivar recurso
    @Transactional
    public void desactivarRecurso(Long id) {
        CatalogResource recurso = buscarPorId(id);
        recurso.setActive(false);
        repository.save(recurso);
    }

    // 6. Validar datos del recurso
    private void validarRecurso(CatalogResource recurso) {

        if (recurso.getName() == null ||
                recurso.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio");
        }

        if (recurso.getType() == null ||
                recurso.getType().isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo es obligatorio");
        }

        String tipo = recurso.getType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!tipo.equals("LABORATORIO") &&
                !tipo.equals("EQUIPO") &&
                !tipo.equals("INSUMO")) {

            throw new IllegalArgumentException(
                    "El tipo debe ser LABORATORIO, EQUIPO o INSUMO");
        }

        recurso.setType(tipo);

        if (recurso.getStock() == null ||
                recurso.getStock() < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo");
        }
    }
}
