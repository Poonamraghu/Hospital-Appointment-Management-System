import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Main {

    record Doctor(int id, String name, String specialization, int fee) {}
    record Patient(int id, String name) {}
    record Appointment(int id, Patient patient, Doctor doctor,
                       LocalDate date, LocalTime time,
                       int fee, String status) {}

    static Scanner sc = new Scanner(System.in);

    // Doctor details
    static List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // Patient details
    static Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Ananya"),
            203, new Patient(203, "Rohit"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Arjun")
    );

    static List<Appointment> appointments = new ArrayList<>();
    static int nextId = 5001;

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n===== HOSPITAL APPOINTMENT MANAGEMENT =====");
            System.out.println("1. Display All Doctors");
            System.out.println("2. Search Doctor By Specialization");
            System.out.println("3. Search Patient By ID");
            System.out.println("4. Book Appointment");
            System.out.println("5. Display All Appointments");
            System.out.println("6. Search Appointment By ID");
            System.out.println("7. Cancel Appointment");
            System.out.println("8. Today's Appointments");
            System.out.println("9. Hospital Report");
            System.out.println("10. Async Report");
            System.out.println("11. Exit");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> displayDoctors();
                case 2 -> searchDoctor();
                case 3 -> searchPatient();
                case 4 -> bookAppointment();
                case 5 -> displayAppointments();
                case 6 -> searchAppointment();
                case 7 -> cancelAppointment();
                case 8 -> todayAppointments();
                case 9 -> hospitalReport();
                case 10 -> asyncReport();
                case 11 -> {
                    System.out.println("Thank you!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // MODULE 1: DOCTOR AND PATIENT MANAGEMENT

    static void displayDoctors() {

        System.out.println("\n--- ALL DOCTORS ---");

        doctors.forEach(System.out::println);

        System.out.println("\nDoctors with fee above 600:");

        doctors.stream()
                .filter(d -> d.fee() > 600)
                .forEach(System.out::println);

        System.out.println("\nDoctors sorted by fee:");

        doctors.stream()
                .sorted(Comparator.comparingInt(Doctor::fee))
                .forEach(System.out::println);
    }

    static void searchDoctor() {

        System.out.print("Enter specialization: ");
        String specialization = sc.nextLine().strip();

        doctors.stream()
                .filter(d -> d.specialization()
                        .equalsIgnoreCase(specialization))
                .forEach(System.out::println);
    }

    static void searchPatient() {

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Optional<Patient> patient =
                Optional.ofNullable(patients.get(id));

        if (patient.isPresent()) {
            System.out.println(patient.get());
        } else {
            System.out.println("Patient not found.");
        }
    }

    // MODULE 2: APPOINTMENT MANAGEMENT

    static void bookAppointment() {

        System.out.print("Enter Patient ID: ");
        int patientId = sc.nextInt();

        System.out.print("Enter Doctor ID: ");
        int doctorId = sc.nextInt();
        sc.nextLine();

        Optional<Patient> patient =
                Optional.ofNullable(patients.get(patientId));

        Optional<Doctor> doctor = doctors.stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();

        if (patient.isEmpty()) {
            System.out.println("Invalid Patient ID.");
            return;
        }

        if (doctor.isEmpty()) {
            System.out.println("Invalid Doctor ID.");
            return;
        }

        try {

            System.out.print("Enter date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(sc.nextLine());

            System.out.print("Enter time (HH:mm): ");
            LocalTime time = LocalTime.parse(sc.nextLine());

            boolean found = appointments.stream().anyMatch(a ->
                    a.doctor().id() == doctorId
                            && a.date().equals(date)
                            && a.time().equals(time)
                            && a.status().equals("BOOKED"));

            if (found) {
                System.out.println("This time is already booked.");
                return;
            }

            Appointment a = new Appointment(
                    nextId++,
                    patient.get(),
                    doctor.get(),
                    date,
                    time,
                    doctor.get().fee(),
                    "BOOKED"
            );

            appointments.add(a);

            System.out.println("\nAppointment booked successfully!");

            showAppointment(a);

        } catch (Exception e) {
            System.out.println("Enter date and time correctly.");
        }
    }

    static void displayAppointments() {

        if (appointments.isEmpty()) {
            System.out.println("No appointments available.");
        } else {
            appointments.forEach(Main::showAppointment);
        }
    }

    static void searchAppointment() {

        System.out.print("Enter Appointment ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Optional<Appointment> result = appointments.stream()
                .filter(a -> a.id() == id)
                .findFirst();

        if (result.isPresent()) {
            showAppointment(result.get());
        } else {
            System.out.println("Appointment not found.");
        }
    }

    static void cancelAppointment() {

        System.out.print("Enter Appointment ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < appointments.size(); i++) {

            Appointment a = appointments.get(i);

            if (a.id() == id) {

                if (a.status().equals("CANCELLED")) {
                    System.out.println("Already cancelled.");
                } else {

                    Appointment updated = new Appointment(
                            a.id(),
                            a.patient(),
                            a.doctor(),
                            a.date(),
                            a.time(),
                            a.fee(),
                            "CANCELLED"
                    );

                    appointments.set(i, updated);

                    System.out.println("Appointment cancelled.");
                }

                return;
            }
        }

        System.out.println("Appointment not found.");
    }

    static void todayAppointments() {

        List<Appointment> today = appointments.stream()
                .filter(a -> a.date().equals(LocalDate.now()))
                .collect(Collectors.toList());

        if (today.isEmpty()) {
            System.out.println("No appointments for today.");
        } else {
            today.forEach(Main::showAppointment);
        }
    }

    static void hospitalReport() {

        long total = appointments.size();

        long booked = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .count();

        long cancelled = appointments.stream()
                .filter(a -> a.status().equals("CANCELLED"))
                .count();

        int revenue = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .mapToInt(Appointment::fee)
                .sum();

        System.out.println("\n===== HOSPITAL REPORT =====");

        System.out.println("Total Appointments: " + total);
        System.out.println("Booked Appointments: " + booked);
        System.out.println("Cancelled Appointments: " + cancelled);
        System.out.println("Total Revenue: Rs." + revenue);

        System.out.println("\nDoctor wise appointments:");

        Map<String, Long> doctorCount = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .collect(Collectors.groupingBy(
                        a -> a.doctor().name(),
                        Collectors.counting()
                ));

        doctorCount.forEach((name, count) ->
                System.out.println(name + " : " + count));
    }

    static void asyncReport() {

        ExecutorService service =
                Executors.newFixedThreadPool(2);

        Callable<Long> countTask = () ->
                appointments.stream()
                        .filter(a -> a.status().equals("BOOKED"))
                        .count();

        Callable<Integer> revenueTask = () ->
                appointments.stream()
                        .filter(a -> a.status().equals("BOOKED"))
                        .mapToInt(Appointment::fee)
                        .sum();

        Future<Long> countResult = service.submit(countTask);

        Future<Integer> revenueResult =
                service.submit(revenueTask);

        try {

            System.out.println("\n===== ASYNC REPORT =====");

            System.out.println(
                    "Booked Appointments: " + countResult.get());

            System.out.println(
                    "Total Revenue: Rs." + revenueResult.get());

        } catch (Exception e) {
            System.out.println("Report could not be generated.");
        }

        service.shutdown();
    }

    static void showAppointment(Appointment a) {

        System.out.println("\n----------------------------");

        System.out.println("Appointment ID: " + a.id());
        System.out.println("Patient Name: " + a.patient().name());
        System.out.println("Doctor Name: " + a.doctor().name());
        System.out.println("Date: " + a.date());
        System.out.println("Time: " + a.time());
        System.out.println("Fee: Rs." + a.fee());
        System.out.println("Status: " + a.status());

        System.out.println("----------------------------");
    }
}
