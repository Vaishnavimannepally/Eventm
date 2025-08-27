package com.myproject.service;

import com.myproject.dto.DashboardStatsDTO;
import com.myproject.dto.EventStatsDTO;
import com.myproject.entity.Booking;
import com.myproject.entity.Event;
import com.myproject.entity.Payment;
import com.myproject.entity.User;
import com.myproject.repository.BookingRepository;
import com.myproject.repository.EventRepository;
import com.myproject.repository.PaymentRepository;
import com.myproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

        @Autowired
        private EventRepository eventRepository;

        @Autowired
        private BookingRepository bookingRepository;

        @Autowired
        private PaymentRepository paymentRepository;

        @Autowired
        private UserRepository userRepository;

        public DashboardStatsDTO getDashboardStats(Long organizerId) {
                DashboardStatsDTO stats = new DashboardStatsDTO();

                // Get basic counts
                Long totalEvents = eventRepository.countByOrganizerId(organizerId);
                Long totalBookings = bookingRepository.countByEventOrganizerId(organizerId);
                Long totalUsers = userRepository.count();

                // Get revenue data
                BigDecimal totalRevenue = paymentRepository.sumAmountByEventOrganizerIdAndStatus(organizerId,
                                Payment.PaymentStatus.SUCCESS);
                BigDecimal monthlyRevenue = getMonthlyRevenue(organizerId);
                BigDecimal weeklyRevenue = getWeeklyRevenue(organizerId);

                // Get booking status counts
                Long pendingBookings = bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                Booking.BookingStatus.PENDING);
                Long confirmedBookings = bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                Booking.BookingStatus.CONFIRMED);
                Long cancelledBookings = bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                Booking.BookingStatus.CANCELLED);

                // Get top events
                List<EventStatsDTO> topEvents = getTopEvents(organizerId);

                // Get bookings by status
                Map<String, Long> bookingsByStatus = getBookingsByStatus(organizerId);

                // Get revenue by month
                Map<String, BigDecimal> revenueByMonth = getRevenueByMonth(organizerId);

                // Set all values
                stats.setTotalEvents(totalEvents);
                stats.setTotalBookings(totalBookings);
                stats.setTotalUsers(totalUsers);
                stats.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
                stats.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
                stats.setWeeklyRevenue(weeklyRevenue != null ? weeklyRevenue : BigDecimal.ZERO);
                stats.setPendingBookings(pendingBookings);
                stats.setConfirmedBookings(confirmedBookings);
                stats.setCancelledBookings(cancelledBookings);
                stats.setTopEvents(topEvents);
                stats.setBookingsByStatus(bookingsByStatus);
                stats.setRevenueByMonth(revenueByMonth);

                return stats;
        }

        private BigDecimal getMonthlyRevenue(Long organizerId) {
                LocalDateTime startOfMonth = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).withHour(0)
                                .withMinute(0).withSecond(0);
                LocalDateTime endOfMonth = LocalDateTime.now().with(TemporalAdjusters.lastDayOfMonth()).withHour(23)
                                .withMinute(59).withSecond(59);

                return paymentRepository.sumAmountByEventOrganizerIdAndStatusAndDateBetween(
                                organizerId, Payment.PaymentStatus.SUCCESS, startOfMonth, endOfMonth);
        }

        private BigDecimal getWeeklyRevenue(Long organizerId) {
                LocalDateTime startOfWeek = LocalDateTime.now()
                                .with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).withHour(0)
                                .withMinute(0)
                                .withSecond(0);
                LocalDateTime endOfWeek = LocalDateTime.now()
                                .with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                                .withHour(23).withMinute(59).withSecond(59);

                return paymentRepository.sumAmountByEventOrganizerIdAndStatusAndDateBetween(
                                organizerId, Payment.PaymentStatus.SUCCESS, startOfWeek, endOfWeek);
        }

        private List<EventStatsDTO> getTopEvents(Long organizerId) {
                List<Object[]> topEventsData = eventRepository.findTopEventsByOrganizerId(organizerId);

                return topEventsData.stream()
                                .map(data -> new EventStatsDTO(
                                                (Long) data[0],
                                                (String) data[1],
                                                (Long) data[2],
                                                (BigDecimal) data[3]))
                                .collect(Collectors.toList());
        }

        private Map<String, Long> getBookingsByStatus(Long organizerId) {
                Map<String, Long> statusMap = new HashMap<>();
                statusMap.put("PENDING",
                                bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                                Booking.BookingStatus.PENDING));
                statusMap.put("CONFIRMED",
                                bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                                Booking.BookingStatus.CONFIRMED));
                statusMap.put("CANCELLED",
                                bookingRepository.countByEventOrganizerIdAndStatus(organizerId,
                                                Booking.BookingStatus.CANCELLED));
                return statusMap;
        }

        private Map<String, BigDecimal> getRevenueByMonth(Long organizerId) {
                List<Object[]> monthlyRevenueData = paymentRepository.findMonthlyRevenueByOrganizerId(organizerId);
                Map<String, BigDecimal> revenueMap = new HashMap<>();

                for (Object[] data : monthlyRevenueData) {
                        String month = (String) data[0];
                        BigDecimal revenue = (BigDecimal) data[1];
                        revenueMap.put(month, revenue);
                }

                return revenueMap;
        }
}
