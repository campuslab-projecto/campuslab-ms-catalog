
package cl.campuslab.catalog.service;

import cl.campuslab.catalog.entity.CatalogResource;
import cl.campuslab.catalog.entity.StockReservation;
import cl.campuslab.catalog.repository.CatalogRepository;
import cl.campuslab.catalog.repository.StockReservationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final CatalogRepository catalogRepository;
    private final StockReservationRepository stockRepository;

    public StockService(
            CatalogRepository catalogRepository,
            StockReservationRepository stockRepository) {

        this.catalogRepository = catalogRepository;
        this.stockRepository = stockRepository;
    }

    @Transactional
    public void reservarStock(
            Long bookingId,
            Long resourceId,
            Integer quantity) {

        if (bookingId == null || resourceId == null) {
            throw new IllegalArgumentException(
                    "La reserva y el recurso son obligatorios");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero");
        }

        CatalogResource recurso = catalogRepository
                .buscarParaActualizar(resourceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recurso no encontrado"));

        StockReservation existente = stockRepository
                .findByBookingIdAndResourceId(
                        bookingId, resourceId)
                .orElse(null);

        if (existente != null) {
            if (!Boolean.TRUE.equals(existente.getReleased())) {
                if (!quantity.equals(existente.getQuantity())) {
                    throw new IllegalStateException(
                            "La reserva ya tiene otra cantidad asignada");
                }
                return;
            }

            throw new IllegalStateException(
                    "La reserva ya fue liberada");
        }

        if (!Boolean.TRUE.equals(recurso.getActive())) {
            throw new IllegalStateException(
                    "El recurso no esta disponible");
        }

        if (recurso.getStock() < quantity) {
            throw new IllegalStateException(
                    "Stock insuficiente");
        }

        recurso.setStock(recurso.getStock() - quantity);

        StockReservation reserva = new StockReservation();
        reserva.setBookingId(bookingId);
        reserva.setResource(recurso);
        reserva.setQuantity(quantity);
        reserva.setReleased(false);

        stockRepository.save(reserva);
        catalogRepository.save(recurso);
    }

    @Transactional
    public void liberarStock(
            Long bookingId,
            Long resourceId) {

        CatalogResource recurso = catalogRepository
                .buscarParaActualizar(resourceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recurso no encontrado"));

        StockReservation reserva = stockRepository
                .findByBookingIdAndResourceId(
                        bookingId, resourceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una reserva de stock asociada"));

        if (Boolean.TRUE.equals(reserva.getReleased())) {
            return;
        }

        recurso.setStock(
                recurso.getStock() + reserva.getQuantity());

        reserva.setReleased(true);

        stockRepository.save(reserva);
        catalogRepository.save(recurso);
    }
}
