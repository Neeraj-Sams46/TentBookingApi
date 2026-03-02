package TentBooking.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import TentBooking.Entity.Booking;
import TentBooking.Repository.BookingRepository;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingrepo;


    public Booking createBooking(Booking newbooking) {
        if (newbooking.getDays() <= 0) {
            throw new RuntimeException("Days must be greater than 0");
        }

        newbooking.setStatus("BOOKED");
        newbooking.setPendingAmount(newbooking.getTotalPrice());

        return bookingrepo.save(newbooking);
    }

   
    public Booking getBookingByOrderNum(String orderNum) {
        Booking booking = bookingrepo.findByOrderNum(orderNum);
        if (booking == null) {
            throw new RuntimeException("Booking not found with Order Number: " + orderNum);
        }
        return booking;
    }


    public Booking cancelBooking(String orderNum) {
        Booking booking = bookingrepo.findByOrderNum(orderNum);
        if (booking == null) {
            throw new RuntimeException("Booking not found with Order Number: " + orderNum);
        }
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new RuntimeException("Booking is already cancelled");
        }

        booking.setStatus("CANCELLED");
        return bookingrepo.save(booking);
    }


    public List<Booking> getAllBookings() {
        return bookingrepo.findAll();
    }

  
    public List<Booking> getBookingsByCustomerId(Long customerId) {
        return bookingrepo.findBycustomerId(customerId);
    }

  
    public List<Booking> getBookingsByVendorId(Long vendorId) {
        return bookingrepo.findByVendorId(vendorId);
    }

  
    public String deleteBooking(Long id) {
        Optional<Booking> booking = bookingrepo.findById(id);

        if (booking.isPresent()) {
            bookingrepo.deleteById(id);
            return "Booking deleted successfully!";
        } else {
            return "Booking not found with ID: " + id;
        }
    }

    
    public Booking makePayment(Long bookingId, double amountPaid, String paymentMethod) {
        Booking booking = bookingrepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found!"));

        if(amountPaid <= 0) {
            throw new RuntimeException("Payment must be greater than 0");
        }

        double totalPaid = booking.getAdvanceAmount() + amountPaid;
        double pending = booking.getTotalPrice() - totalPaid;

        if(totalPaid > booking.getTotalPrice()) {
            throw new RuntimeException("Payment exceeds total booking amount");
        }

        booking.setAdvanceAmount(totalPaid);
        booking.setPendingAmount(pending);
        booking.setPaymentMethod(paymentMethod);
        booking.setTransactionId(UUID.randomUUID().toString());

        if(totalPaid >= booking.getTotalPrice()) {
            booking.setStatus("PAID");
            booking.setPaymentStatus("PAID");
            booking.setPaymentDate(LocalDateTime.now());
        } else if(totalPaid >= (booking.getTotalPrice() * 0.5)) {
            booking.setStatus("BOOKED");
            booking.setPaymentStatus("PARTIALLY_PAID");
        } else {
            booking.setStatus("PENDING");
            booking.setPaymentStatus("NOT_PAID");
        }

        return bookingrepo.save(booking);
    }


//    public List<Booking> findByCustomerEmail(String email) {
//        return bookingrepo.findBycustomerId(email);
//    }
}