package kaku.mayerdua.services;

import kaku.mayerdua.enums.BookingStatus;
import kaku.mayerdua.models.Booking;
import kaku.mayerdua.models.Event;
import kaku.mayerdua.models.EventService;
import kaku.mayerdua.storage.FileManager;
import java.time.LocalDate;
import java.time.YearMonth;

/** Simple report calculations. Values are record counts; booking value is a displayed estimate, not sales. */
public class AnalyticsService {
    private final FileManager files;
    public AnalyticsService(FileManager files) { this.files = files; }

    public AnalyticsData summary() {
        AnalyticsData data = new AnalyticsData();
        data.setEventCount(files.events().size());
        for (Event event : files.events()) {
            try {
                String year = String.valueOf(LocalDate.parse(event.getDate()).getYear());
                data.getYearlyEventGrowth().put(year,
                        data.getYearlyEventGrowth().getOrDefault(year, 0).intValue() + 1);
            } catch (RuntimeException ex) {
                // Keep malformed dates out of the year chart.
            }
        }
        for (BookingStatus status : BookingStatus.values()) data.getBookingStatuses().put(status.name(), 0);
        for (Booking booking : files.bookings()) {
            String status = booking.getStatus().name();
            data.getBookingStatuses().put(status, data.getBookingStatuses().get(status).intValue() + 1);
            String month;
            try { month = YearMonth.from(java.time.LocalDate.parse(booking.getDate())).toString(); }
            catch (RuntimeException ex) { month = "Unscheduled"; }
            data.getMonthlyBookings().put(month, data.getMonthlyBookings().getOrDefault(month, 0).intValue() + 1);
            for (EventService service : files.services()) if (service.getId().equals(booking.getServiceId())) data.setBookingValue(data.getBookingValue() + service.getPrice());
        }
        int available = 0;
        for (EventService service : files.services()) if (service.isAvailable()) available++;
        data.getServiceAvailability().put("Available", available);
        data.getServiceAvailability().put("Unavailable", files.services().size() - available);
        return data;
    }
}
