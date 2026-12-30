package com.project.eventmanagement.config;

import com.project.eventmanagement.model.*;
import com.project.eventmanagement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final CateringPackageRepository packageRepository;
    private final EventRepository eventRepository;
    private final EventCateringRepository eventCateringRepository;
    private final GuestRepository guestRepository;
    private final ScheduleItemRepository scheduleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, VenueRepository venueRepository,
                      CateringPackageRepository packageRepository, EventRepository eventRepository,
                      EventCateringRepository eventCateringRepository, GuestRepository guestRepository,
                      ScheduleItemRepository scheduleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
        this.packageRepository = packageRepository;
        this.eventRepository = eventRepository;
        this.eventCateringRepository = eventCateringRepository;
        this.guestRepository = guestRepository;
        this.scheduleRepository = scheduleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        ensureUser("admin", "admin123", "Administrator", "admin@events.com", "ADMIN");
        User organizer = ensureUser("organizer1", "org123", "Olivia Organizer", "organizer1@events.com", "ORGANIZER");
        User client = ensureUser("client1", "client123", "Charlie Client", "client1@events.com", "CLIENT");

        Venue hall = null;
        if (venueRepository.count() == 0) {
            hall = venue("Grand Palace Hall", "Chennai", "12 Anna Salai", 500, "150000", "Ballroom with stage, AC and parking for 150 cars");
            venue("Lakeside Garden", "Chennai", "East Coast Road", 250, "90000", "Open-air garden beside the lake, ideal for weddings");
            venue("Skyline Conference Centre", "Bengaluru", "MG Road", 120, "60000", "Modern conference rooms with projectors and Wi-Fi");
        } else {
            hall = venueRepository.findAll().get(0);
        }

        CateringPackage veg = null;
        if (packageRepository.count() == 0) {
            veg = pack("Classic Veg Buffet", "South Indian", "Starters, 2 curries, biryani, dessert", "450");
            pack("Deluxe Non-Veg Feast", "Multi-cuisine", "Live counters, grills, biryani, desserts", "850");
            pack("Snacks & Beverages", "Light bites", "Tea, coffee, snacks and juices", "180");
        } else {
            veg = packageRepository.findAll().get(0);
        }

        if (eventRepository.count() == 0) {
            LocalDateTime start = LocalDateTime.now().plusDays(30).withHour(18).withMinute(0).withSecond(0).withNano(0);
            Event e = new Event();
            e.setTitle("Annual Corporate Gala");
            e.setEventType("Corporate");
            e.setDescription("Yearly celebration dinner with awards and entertainment.");
            e.setClient(client);
            e.setOrganizer(organizer);
            e.setVenue(hall);
            e.setStartTime(start);
            e.setEndTime(start.plusHours(5));
            e.setExpectedGuests(80);
            e.setStatus("CONFIRMED");
            e.setVenueCost(hall.getPricePerDay());
            BigDecimal catering = veg.getPricePerPerson().multiply(BigDecimal.valueOf(80));
            e.setCateringCost(catering);
            e.setTotalCost(e.getVenueCost().add(catering));
            e = eventRepository.save(e);

            EventCatering ec = new EventCatering();
            ec.setEvent(e);
            ec.setCateringPackage(veg);
            ec.setServings(80);
            ec.setUnitPrice(veg.getPricePerPerson());
            eventCateringRepository.save(ec);

            guest(e, "Priya Raman", "priya@example.com", "ACCEPTED", 1, "Vegetarian");
            guest(e, "Arjun Mehta", "arjun@example.com", "INVITED", 0, "Non-vegetarian");
            guest(e, "Sana Khan", "sana@example.com", "DECLINED", 0, null);

            item(e, "Welcome drinks", start, start.plusMinutes(45), "Foyer");
            item(e, "Awards ceremony", start.plusMinutes(45), start.plusHours(2), "Main stage");
            item(e, "Dinner and music", start.plusHours(2), start.plusHours(5), "Banquet area");
        }
    }

    private User ensureUser(String username, String password, String fullName, String email, String role) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(password));
            u.setFullName(fullName);
            u.setEmail(email);
            u.setRole(role);
            return userRepository.save(u);
        });
    }

    private Venue venue(String name, String city, String address, int capacity, String price, String description) {
        Venue v = new Venue();
        v.setName(name);
        v.setCity(city);
        v.setAddress(address);
        v.setCapacity(capacity);
        v.setPricePerDay(new BigDecimal(price));
        v.setDescription(description);
        return venueRepository.save(v);
    }

    private CateringPackage pack(String name, String cuisine, String description, String price) {
        CateringPackage p = new CateringPackage();
        p.setName(name);
        p.setCuisine(cuisine);
        p.setDescription(description);
        p.setPricePerPerson(new BigDecimal(price));
        return packageRepository.save(p);
    }

    private void guest(Event e, String name, String email, String rsvp, int plus, String meal) {
        Guest g = new Guest();
        g.setEvent(e);
        g.setName(name);
        g.setEmail(email);
        g.setRsvpStatus(rsvp);
        g.setPlusOnes(plus);
        g.setMealPreference(meal);
        guestRepository.save(g);
    }

    private void item(Event e, String title, LocalDateTime start, LocalDateTime end, String location) {
        ScheduleItem s = new ScheduleItem();
        s.setEvent(e);
        s.setTitle(title);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setLocation(location);
        scheduleRepository.save(s);
    }
}
