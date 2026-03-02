package TentBooking.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import TentBooking.Entity.Booking;


@Repository
public interface BookingRepository extends JpaRepository <Booking, Long> {
	
List<Booking> findBycustomerId(Long customerId);
Booking findByOrderNum (String OrderNum);
List<Booking> findByVendorId(Long vendorId);

}
