package TentBooking.Controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import TentBooking.Entity.Booking;
import TentBooking.Service.BookingService;
import jakarta.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/main-path")
public class BookingController {

    @Autowired
    private BookingService bookingservice;

    
    @PostMapping("/tent-booking-api")
    public ResponseEntity<?> createBooking(@RequestBody Booking newbooking){
        Booking saveBooking = bookingservice.createBooking(newbooking);
        return ResponseEntity.ok(saveBooking);
    }

    
    @GetMapping("/all-booking-api")
    public ResponseEntity<List<Booking>> getAllBookings() {
        List<Booking> bookings = bookingservice.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

   
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<Booking>> getBookingsByVendor(@PathVariable Long vendorId) {
        List<Booking> bookings = bookingservice.getBookingsByVendorId(vendorId);
        return ResponseEntity.ok(bookings);
    }

    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Booking>> getBookingsByCustomer(@PathVariable Long customerId) {
        List<Booking> bookings = bookingservice.getBookingsByCustomerId(customerId);
        return ResponseEntity.ok(bookings);
    }


    @GetMapping("/order/{orderNum}")
    public ResponseEntity<Booking> getBookingByOrderNum(@PathVariable String orderNum) {
        Booking booking = bookingservice.getBookingByOrderNum(orderNum);
        if (booking == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(booking);
    }

   
    @PostMapping("/cancel/{orderNum}")
    public ResponseEntity<?> cancelBooking(@PathVariable String orderNum) {
        Booking cancelled = bookingservice.cancelBooking(orderNum);
        return ResponseEntity.ok(cancelled);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBooking(@PathVariable Long id) {
        String result = bookingservice.deleteBooking(id);
        if (result.contains("not found")) {
            return ResponseEntity.status(404).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/payment")
    public ResponseEntity<?> makePayment(
            @RequestParam Long bookingId,
            @RequestParam double amountPaid,
            @RequestParam String paymentMethod 
    ) {
        try {
            Booking updatedBooking = bookingservice.makePayment(bookingId, amountPaid, paymentMethod);
            Map<String, Object> response = new HashMap<>();
            response.put("bookingId", updatedBooking.getId());
            response.put("totalPrice", updatedBooking.getTotalPrice());
            response.put("amountPaid", updatedBooking.getAdvanceAmount());
            response.put("pendingAmount", updatedBooking.getPendingAmount());
            response.put("status", updatedBooking.getStatus());
            response.put("paymentStatus", updatedBooking.getPaymentStatus());
            response.put("paymentDate", updatedBooking.getPaymentDate());
            response.put("transactionId", updatedBooking.getTransactionId());
            response.put("paymentMethod", updatedBooking.getPaymentMethod());

      
            double percentPaid = (updatedBooking.getAdvanceAmount() / updatedBooking.getTotalPrice()) * 100;
            double percentPending = 100 - percentPaid;
            response.put("percentPaid", percentPaid);
            response.put("percentPending", percentPending);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    
    
    
    
//    @GetMapping("/my-payments")
//    public ResponseEntity<?> getMyPayments(HttpServletRequest request) {
//
//        // 1. Token extract
//        String authHeader = request.getHeader("Authorization");
//        
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            return ResponseEntity.status(401).body("Missing or invalid token");
//        }
//
//        String token = authHeader.substring(7);
//
//    
//        String email = jwtService.extractUsername(token);
//        List<Booking> myPayments = bookingservice.findByCustomerEmail(email);
//
//        return ResponseEntity.ok(myPayments);
//    }

    
    
    @GetMapping("/admin/payments")
    public ResponseEntity<List<Map<String, Object>>> getAllPayments() {
        List<Booking> bookings = bookingservice.getAllBookings(); 
        List<Map<String, Object>> response = new ArrayList<>();

        for (Booking booking : bookings) {
            Map<String, Object> paymentInfo = new HashMap<>();
            paymentInfo.put("bookingId", booking.getId());
            paymentInfo.put("customerName", booking.getCustomerName());
            paymentInfo.put("totalPrice", booking.getTotalPrice());
            paymentInfo.put("advanceAmount", booking.getAdvanceAmount());
            paymentInfo.put("pendingAmount", booking.getPendingAmount());
            paymentInfo.put("status", booking.getStatus());
            paymentInfo.put("transactionId", booking.getTransactionId());
            paymentInfo.put("paymentMethod", booking.getPaymentMethod());

            
            double percentPaid = (booking.getAdvanceAmount() / booking.getTotalPrice()) * 100.0;
            double percentPending = (booking.getPendingAmount() / booking.getTotalPrice()) * 100.0;

            paymentInfo.put("percentPaid", Math.round(percentPaid * 100.0) / 100.0);
            paymentInfo.put("percentPending", Math.round(percentPending * 100.0) / 100.0);

            response.add(paymentInfo);
        }

        return ResponseEntity.ok(response);
    }

}