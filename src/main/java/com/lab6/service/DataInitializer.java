package com.lab6.service;

import com.lab6.model.*;
import com.lab6.repository.*;
import org.springframework.boot.*;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SurgeryRepository surgeryRepository;
    private final AppointmentRepository appointmentRepository;
    private final DentistRepository dentistRepository;
    private final PatientRepository patientRepository;

    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, SurgeryRepository surgeryRepository, AppointmentRepository appointmentRepository, PatientRepository patientRepository, DentistRepository dentistRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.surgeryRepository = surgeryRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.dentistRepository = dentistRepository;
    }
    @Override
    public void run(String... args) throws Exception {
        Address address1 = new Address("10 Dental St", "Metro City", "MC", "10001", "USA");
        Surgery surgery1 = new Surgery("Surgery 1", address1);
        surgeryRepository.save(surgery1);

        Address address2 = new Address("200 Smile Ave", "Suburbia", "SB", "20002", "USA");
        Surgery surgery2 = new Surgery("Surgery 2", address2);
        surgeryRepository.save(surgery2);

        Dentist dentist1 = new Dentist("Alice", "Brown", surgery1);
        Dentist dentist2 = new Dentist("Bob", "White", surgery2);
        Dentist dentist3 = new Dentist("Charlie", "Black", surgery2);
        dentistRepository.saveAll(Arrays.asList(dentist1, dentist2, dentist3));

        Patient patient1 = new Patient("John", "Doe", LocalDate.of(1985,5,12), "555-0100", "john.doe@gmail.com");
        patient1.setAddress(new Address("1 Home St", "Metro City", "MC", "10001", "USA"));
        Patient patient2 = new Patient("Jane", "Roe", LocalDate.of(1990, 8, 20), "555-0200", "jane.roe@gmail.com");
        patient2.setAddress(new Address("45 Lake Rd", "Suburbia", "SB", "20002", "USA"));
        patientRepository.saveAll(Arrays.asList(patient1, patient2));

        Appointment a1 = new Appointment(LocalDateTime.of(2025,10,15,9,0), 30, "SCHEDULED", patient1, dentist1, surgery1);
        Appointment a2 = new Appointment(LocalDateTime.of(2025,10,15,9,0), 30, "SCHEDULED", patient1, dentist1, surgery1);

        Role adminRole = new Role("ROLE_ADMIN");
        Role userRole = new Role("ROLE_USER");
        roleRepository.saveAll(Arrays.asList(adminRole, userRole));

        User admin = new User("admin", "admin123");
        admin.addRole(adminRole);
        admin.addRole(userRole);

        User receptionList = new User("reception", "reception123");
        receptionList.addRole(userRole);

        userRepository.saveAll(Arrays.asList(admin, receptionList));

        System.out.println("--------LIST ALL SURGERIES--------");
        surgeryRepository.findAll().forEach(s -> {
            System.out.println(s.getId() + "-" + s.getSurgeryName());
        });

        System.out.println("--------LIST ALL DENTISTS AT SURGERY-1--------");
        dentistRepository.findAll().stream().filter(d->d.getId() != null && d.getSurgery().getId() == surgery1.getId())
                .forEach(d -> {
                    System.out.println(d.getFirstName() + " " + d.getLastName());
                });

        System.out.println("--------LIST ALL APPOINTMENTS FOR PATIENT John Doe--------");
        appointmentRepository.findAll().stream().filter(a->a.getPatient().getPatientId() == patient1.getPatientId())
                .forEach(a-> System.out.println("appointmentId: " + a.getId() + " at " + a.getAppointmentDateTime()));

        a1.setStatus("COMPLETED");
        appointmentRepository.save(a1);
        System.out.println("Updated appointment a1 status to: " + appointmentRepository.findById(a1.getId()).get().getStatus());

        dentistRepository.delete(dentist2);
        System.out.println("Deleted dentist2. Remaining dentist count: " + dentistRepository.count());
    }

}
