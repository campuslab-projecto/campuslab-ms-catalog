
package cl.campuslab.catalog.repository;

import cl.campuslab.catalog.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation>
    findByBookingIdAndResourceId(
            Long bookingId,
            Long resourceId
    );

}
