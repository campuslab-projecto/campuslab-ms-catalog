package cl.campuslab.catalog.service;

import cl.campuslab.catalog.entity.CatalogResource;
import cl.campuslab.catalog.entity.StockReservation;
import cl.campuslab.catalog.repository.CatalogRepository;
import cl.campuslab.catalog.repository.StockReservationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StockServiceTest {

    private CatalogRepository catalogRepository;
    private StockReservationRepository stockRepository;
    private StockService stockService;
    private CatalogResource recurso;

    @BeforeEach
    void preparar() {
        catalogRepository = mock(CatalogRepository.class);
        stockRepository = mock(StockReservationRepository.class);
        stockService = new StockService(
                catalogRepository, stockRepository);

        recurso = new CatalogResource();
        recurso.setStock(10);
        recurso.setActive(true);

        when(catalogRepository.buscarParaActualizar(1L))
                .thenReturn(Optional.of(recurso));
    }

    @Test
    void reservaCorrectaDescuentaStock() {
        when(stockRepository.findByBookingIdAndResourceId(100L, 1L))
                .thenReturn(Optional.empty());

        stockService.reservarStock(100L, 1L, 3);

        assertEquals(7, recurso.getStock());
        verify(stockRepository).save(any(StockReservation.class));
        verify(catalogRepository).save(recurso);
    }

    @Test
    void reservaDuplicadaNoDescuentaDosVeces() {
        StockReservation existente = new StockReservation();
        existente.setQuantity(3);
        existente.setReleased(false);

        when(stockRepository.findByBookingIdAndResourceId(100L, 1L))
                .thenReturn(Optional.of(existente));

        stockService.reservarStock(100L, 1L, 3);

        assertEquals(10, recurso.getStock());
        verify(stockRepository, never())
                .save(any(StockReservation.class));
        verify(catalogRepository, never())
                .save(any(CatalogResource.class));
    }

    @Test
    void stockInsuficienteRechazaReserva() {
        when(stockRepository.findByBookingIdAndResourceId(100L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> stockService.reservarStock(100L, 1L, 11));

        assertEquals(10, recurso.getStock());
        verify(stockRepository, never())
                .save(any(StockReservation.class));
    }

    @Test
    void liberarDosVecesNoDuplicaStock() {
        StockReservation reserva = new StockReservation();
        reserva.setQuantity(3);
        reserva.setReleased(false);

        when(stockRepository.findByBookingIdAndResourceId(100L, 1L))
                .thenReturn(Optional.of(reserva));

        recurso.setStock(7);

        stockService.liberarStock(100L, 1L);
        assertEquals(10, recurso.getStock());
        assertTrue(reserva.getReleased());

        stockService.liberarStock(100L, 1L);
        assertEquals(10, recurso.getStock());

        verify(stockRepository, times(1)).save(reserva);
        verify(catalogRepository, times(1)).save(recurso);
    }
}