package klu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import klu.model.Booking;
import klu.repository.BookingRepository;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    public Booking saveBooking(Booking booking) {
        // 🧩 Log all incoming data to verify mapping
        System.out.println("📩 Received Booking Data:");
        System.out.println("   Email: " + booking.getEmail());
        System.out.println("   Train: " + booking.getTrainName());
        System.out.println("   Date:  " + booking.getTravelDate());
        System.out.println("   Class: " + booking.getTravelClass());
        System.out.println("   Source: " + booking.getSource());
        System.out.println("   Destination: " + booking.getDestination());

        // ✅ Validate required fields
        if (booking.getEmail() == null || booking.getEmail().isEmpty() ||
            booking.getTrainName() == null || booking.getTrainName().isEmpty() ||
            booking.getTravelDate() == null || booking.getTravelDate().isEmpty()) {

            System.err.println("❌ Missing required booking info → " +
                "Email: " + booking.getEmail() + ", Train: " + booking.getTrainName() +
                ", Date: " + booking.getTravelDate());
            // Instead of crashing, just skip insert
            throw new IllegalArgumentException("Missing required booking information!");
        }

        // ✅ Check duplicate booking
        Optional<Booking> existing = bookingRepository.findByEmailAndTrainNameAndTravelDate(
            booking.getEmail(), booking.getTrainName(), booking.getTravelDate()
        );

        if (existing.isPresent()) {
            System.out.println("⚠️ Duplicate booking detected for: " + booking.getEmail());
            return existing.get();
        }

        // ✅ Safe defaults
        if (booking.getPassengers() <= 0) booking.setPassengers(1);
        booking.setTicketCount(booking.getPassengers());

        // ✅ Fare calculation
        double farePerPassenger = booking.getAmount() > 0 ? booking.getAmount() : 0;
        booking.setTotalFare(farePerPassenger * booking.getPassengers());

        Booking saved = bookingRepository.save(booking);
        System.out.println("✅ Booking saved successfully for: " + booking.getEmail());
        return saved;
    }
}
