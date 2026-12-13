package kaku.mayerdua.services;

import kaku.mayerdua.storage.FileManager;
import kaku.mayerdua.models.*;
import kaku.mayerdua.enums.*;
import java.time.*;

public class AnalyticsService {
    private final FileManager files;

    public AnalyticsService(FileManager files) {
        this.files = files;
    }

    public AnalyticsData summary() {
        AnalyticsData data = new AnalyticsData();
        data.setEventCount(files.events().size());
        for(Event event : files.events()) {
            try {
                String year = String.valueOf(LocalDate.parse(event.getDate()).getYear());
                data.getYearlyEventGrowth().put(year,data.getYearlyEventGrowth().getOrDefault(year, 0).intValue()+1));
            }catch(RuntimeException e) {
                throw new RuntimeException("Error :"+e.getMessage());
            }
        }

        for(BookingStatus status : BookingStatus.values()) {
            data.getBookingstatuses().put(status.name(),0);
        }

        for(Booking booking : files.bookings()) {
            String status = booking.getStatus().name();
            data.getBookingstatuses().put(status, data.getBookingstatuses(data).intValue+1);
            
            String month;
            try {
                month = yearMonth.form(java.time.LocalDate.parse(booking.getDate())).toString();
            } catch(RuntimeException e) {
                month = "Unscheduled";
            }

            data.getMonthlyBookings().put(month, data.getMonthlyBookings().getOrDefault(month, 0).intValue()+1);

            for(EventService service : files.services()) {
                if(service.getId().equals(booking.getServiceId())) {
                    data.setBookingValue(data.getBookingValue()+service.getPrice());
                }
            }

            int available = 0;
            for(EventService service : files.services()) {
                if(service.isAvailable()) {
                    available++;
                }
            }

            data.getServiceAvailability().put("Available", available);
            data.getServiceAvailability().put("Unavailable", files.aervices().size() - available);

            return data;
        }
    }
}
