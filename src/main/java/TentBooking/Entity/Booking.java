package TentBooking.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long tentId;
    private Long customerId;
    private Long vendorId;
    private String customerName;

    private LocalDateTime bookingDate;

    private int days;
    private double totalPrice;

    private String status;

    @Column(length = 12, unique = true)
    private String orderNum;

    private double advanceAmount;       
    private double pendingAmount;    
    private String paymentStatus;       
    private String paymentMethod;     
    private LocalDateTime paymentDate;  
    private String transactionId; 

    @PrePersist
    public void prePersist() {
        bookingDate = LocalDateTime.now();
        status = "BOOKED";

        if (orderNum == null || orderNum.isEmpty()) {
            orderNum = generateOrderNum();
        }

       
        advanceAmount = totalPrice * 0.50;
        pendingAmount = totalPrice - advanceAmount;
        paymentStatus = "NOT_PAID"; 
    }

    private String generateOrderNum() {
        long num = (long) (Math.random() * 900000000000L) + 100000000000L;
        return String.valueOf(num);
    }

  

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTentId() { return tentId; }
    public void setTentId(Long tentId) { this.tentId = tentId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getVendorId() { return vendorId; }
    public void setVendorId(Long vendorId) { this.vendorId = vendorId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderNum() { return orderNum; }
    public void setOrderNum(String orderNum) { this.orderNum = orderNum; }

    public double getAdvanceAmount() { return advanceAmount; }
    public void setAdvanceAmount(double advanceAmount) { this.advanceAmount = advanceAmount; }

    public double getPendingAmount() { return pendingAmount; }
    public void setPendingAmount(double pendingAmount) { this.pendingAmount = pendingAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}
    
    
    
}
