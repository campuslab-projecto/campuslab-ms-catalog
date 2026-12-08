
package cl.campuslab.catalog.controller;

import cl.campuslab.catalog.service.StockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<String> reservar(
            @RequestParam Long bookingId,
            @RequestParam Long resourceId,
            @RequestParam Integer quantity) {

        stockService.reservarStock(
                bookingId, resourceId, quantity);

        return ResponseEntity.ok("Stock reservado correctamente");
    }

    @PostMapping("/release")
    public ResponseEntity<String> liberar(
            @RequestParam Long bookingId,
            @RequestParam Long resourceId) {

        stockService.liberarStock(bookingId, resourceId);

        return ResponseEntity.ok("Stock liberado correctamente");
    }
}
