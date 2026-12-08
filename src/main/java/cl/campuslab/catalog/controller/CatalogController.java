
package cl.campuslab.catalog.controller;

import cl.campuslab.catalog.entity.CatalogResource;
import cl.campuslab.catalog.service.CatalogService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog/resources")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    // Listar recursos activos
    @GetMapping
    public List<CatalogResource> listar() {
        return service.listarRecursos();
    }

    // Buscar recurso por ID
    @GetMapping("/{id}")
    public CatalogResource buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // Crear recurso
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogResource crear(
            @Valid @RequestBody CatalogResource recurso) {
        return service.crearRecurso(recurso);
    }

    // Actualizar recurso
    @PutMapping("/{id}")
    public CatalogResource actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CatalogResource recurso) {
        return service.actualizarRecurso(id, recurso);
    }

    // Desactivar recurso sin borrarlo físicamente
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        service.desactivarRecurso(id);
    }
}
