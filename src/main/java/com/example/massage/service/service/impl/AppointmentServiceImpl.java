package com.example.massage.service.service.impl;

import com.example.massage.service.creationrequestDTO.CreationRequestAppointmentDTO;
import com.example.massage.service.mappers.AppointmentMapper;
import com.example.massage.service.mappers.CabinetMapper;
import com.example.massage.service.mappers.MasterMapper;
import com.example.massage.service.model.*;
import com.example.massage.service.repo.*;
import com.example.massage.service.responseDTO.ResponseAppointmentDTO;
import com.example.massage.service.responseDTO.ResponseCabinetDTO;
import com.example.massage.service.responseDTO.ResponseMasterDTO;
import com.example.massage.service.service.AppointmentService;
import com.example.massage.service.updaterequestDTO.RequestAppointmentDTO;
import com.example.massage.service.updaterequestDTO.RequestSalonDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final AdminRepository adminRepository;
    private final ClientRepository clientRepository;
    private final MasterRepository masterRepository;
    private final SalonRepository salonRepository;
    private final MassageRepository massageRepository;
    private final CabinetRepository cabinetRepository;
    private final MasterMapper masterMapper;
    private final CabinetMapper cabinetMapper;


    @Override
    public List<ResponseAppointmentDTO> getAll() {
        return appointmentRepository.findAll().stream()
                .map(appointmentMapper::appointmentToResponseAppointmentDTO)
                .toList();
    }

    private Comparator<ResponseAppointmentDTO> getResponseAppointmentDTOComparator(Sort sort){
        Comparator<ResponseAppointmentDTO> comparator = null;

        for(Sort.Order order : sort){
            Comparator<ResponseAppointmentDTO> fieldComparator = switch(order.getProperty()){
                case "id" -> Comparator.comparing(ResponseAppointmentDTO::getId);
                case "dateDTO" -> Comparator.comparing(ResponseAppointmentDTO::getDateDTO);
                case "masterEmail" -> Comparator.comparing(ResponseAppointmentDTO::getMasterEmail);
                case "clientEmail" -> Comparator.comparing(ResponseAppointmentDTO::getClientEmail);
                case "totalAmount" -> Comparator.comparing(ResponseAppointmentDTO::getTotalAmount);
                case "timeDTO" -> Comparator.comparing(ResponseAppointmentDTO::getTimeDTO);
                case "cabinetID" -> Comparator.comparing(ResponseAppointmentDTO::getCabinetID);
                default ->  null;
            };

            if(fieldComparator != null && order.getDirection() == Sort.Direction.DESC){
                fieldComparator = fieldComparator.reversed();
            }

            if(comparator == null){
                comparator = fieldComparator;
            }
            else if(fieldComparator != null){
                comparator = comparator.thenComparing(fieldComparator);
            }
        }
        return comparator;
    }

    private Page<ResponseAppointmentDTO> convertListToPage(List<ResponseAppointmentDTO> list, Pageable pageable){
        Comparator<ResponseAppointmentDTO> comparator = getResponseAppointmentDTOComparator(pageable.getSort());

        if(comparator != null){
            list = list.stream().sorted(comparator).toList();
        }

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());
        List<ResponseAppointmentDTO> subList = list.subList(start, end);

        return new PageImpl<>(subList, pageable, list.size());
    }

    @Override
    public Page<ResponseAppointmentDTO> getAll(int page, int size, String sortBy, String direction) {

        Sort sort = Sort.by(direction.equalsIgnoreCase("asc")
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC, sortBy
                );

        Pageable pageable = PageRequest.of(page, size, sort);
        return convertListToPage(getAll(), pageable);
    }

    @Override
    public ResponseAppointmentDTO getAppointmentById(Long id) {
        return appointmentMapper.appointmentToResponseAppointmentDTO(
                appointmentRepository.findById(id).orElse(null)
        );
    }

    @Override
    public List<ResponseAppointmentDTO> getAllBySalonId(Long id) {

        if(id == null)
            return null;

        Salon salon = salonRepository.findById(id).orElse(null);
        if(salon == null)
            return null;

        return appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getSalon().equals(salon))
                .map(appointmentMapper::appointmentToResponseAppointmentDTO)
                .toList();
    }

    @Override
    public List<ResponseAppointmentDTO> getAllBySalonAndMaster(Long id, String email) {
        if(id == null || email == null)
            return null;

        Salon salon = salonRepository.findById(id).orElse(null);
        Master master = masterRepository.findByEmail(email);

        if(salon == null || master == null)
            return null;

        return appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getSalon().equals(salon) &&
                            appointment.getMaster().equals(master)
                        )
                .map(appointmentMapper::appointmentToResponseAppointmentDTO)
                .toList();
    }

    @Override
    public List<ResponseAppointmentDTO> getAllBySalonIdAndDate(Long id, String date) {
       if(id == null || date == null)
           return null;

        Salon salon = salonRepository.findById(id).orElse(null);
        if(salon == null)
            return null;

        return appointmentRepository.findAll().stream()
                .filter(appointment ->
                                appointment.getDate().
                                equals(LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))) &&
                                appointment.getSalon().equals(salon)
                        )
                .map(appointmentMapper::appointmentToResponseAppointmentDTO)
                .toList();
    }

    @Override
    public List<ResponseAppointmentDTO> getAllBySalonAndMasterAndDate(Long id, String email, String date) {
        if(id == null || email == null || date == null)
            return null;

        Salon salon = salonRepository.findById(id).orElse(null);
        Master master = masterRepository.findByEmail(email);

        if(salon == null || master == null)
            return null;


        return appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getSalon().equals(salon) &&
                            appointment.getMaster().equals(master) &&
                            appointment.getDate().equals(LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        )
                .map(appointmentMapper::appointmentToResponseAppointmentDTO)
                .toList();
    }

    @Override
    public List<ResponseCabinetDTO> getCabinetsBySalonAndDateAndTime(Long salonId, String date, String time) {
        if(salonId == null || date == null || time == null)
            return null;
        Salon salon = salonRepository.findById(salonId).orElse(null);
        if(salon == null)
            return null;

        List<Cabinet> takenCabinets = appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getSalon().equals(salon) &&
                        appointment.getDate().equals(LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))) &&
                        appointment.getTime().equals(LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm")))
                        )
                .map(Appointment::getCabinet)
                .toList();


        return cabinetRepository.findAll().stream()
                .filter(cabinet -> !takenCabinets.contains(cabinet))
                .map(cabinetMapper::cabinetToResponseCabinetDTO)
                .toList();
    }

    @Override
    public List<ResponseMasterDTO> getAllMastersBySalonAndDateAndMassageAndTime(Long salonId, String dateDTO, Long massageId, String timeDTO) {

        LocalDate date;
        LocalTime time;

        if(dateDTO == null)
            return null;

        if(timeDTO == null)
            return null;


        if(salonId == null ||  massageId == null)
            return null;


        Salon salon = salonRepository.findById(salonId).orElse(null);
            if(salon == null)
                return null;

        Massage massage = massageRepository.findById(massageId).orElse(null);

        if(massage == null)
            return null;

        time = LocalTime.parse(timeDTO, DateTimeFormatter.ofPattern("HH:mm"));
        date = LocalDate.parse(dateDTO, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        if(time.isBefore(salon.getOpenTime()) || time.isAfter(salon.getClosedTime()))
            return null;

        List<Master> availableMasters = masterRepository.findAll().stream()
                .filter(master -> master.getMassages().contains(massage))
                .toList();

        List<Master> resMasters = new ArrayList<>();

        availableMasters.forEach(master ->{

            if(master.getAppointments().isEmpty()){
                resMasters.add(master);
            }

           else if (!hasAppointmentsForGivenDate(master.getAppointments(), date)){
                resMasters.add(master);
            }

          else  if(hasAppointmentsForGivenDate(master.getAppointments(), date) &&
                    isAvailableTime(
                                getAppointmentsByMasterAndDate(master, date),
                                time,
                                massage.getDuration(),
                                salon.getClosedTime(),
                                salon.getOpenTime()
                            )){
                resMasters.add(master);
            }
        });


        return resMasters.stream()
                .map(masterMapper::masterToResponseMasterDTO)
                .toList();
    }

    private List<Appointment> getAppointmentsByMasterAndDate(Master master, LocalDate date){
        return master.getAppointments().stream()
                .filter(appointment -> appointment.getDate().equals(date))
                .toList();
    }

    @Override
    public ResponseMasterDTO getSuitableMasterForClientRequest(Long salonId, LocalDate date, Long massageId, LocalTime time) {
        return null;
    }

    private boolean dateIsInAppointments(List<Appointment> appointments, String date){
        return appointments.stream()
                .anyMatch(appointment ->
                        appointment.getDate().equals(LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
    }

    @Override
    public List<ResponseMasterDTO> getAllMastersByAppointmentDate(String date) {
        if(date == null)
            return null;

        return masterRepository.findAll().stream()
                .filter(master -> dateIsInAppointments(master.getAppointments(), date))
                .map(masterMapper::masterToResponseMasterDTO)
                .toList();
    }


    @Override
    public List<LocalTime> getFreeTimesForMasterAndDate(Long salonId, String date, String masterEmail) {
        if(date == null || masterEmail==null || salonId == null)
            return null;

        Salon salon = salonRepository.findById(salonId).orElse(null);
        Master master = masterRepository.findByEmail(masterEmail);
        if(master == null || salon == null)
            return null;

        List<LocalTime> times = new ArrayList<>();
        LocalTime[] allTimes = new LocalTime[23];
        LocalTime timeValue = salon.getOpenTime();

       for(int i = 0; i < allTimes.length; i++){
           allTimes[i] = timeValue;
           timeValue = timeValue.plusMinutes(30);
       }


        List<Appointment> appointmentsByDateAndMaster =
                getAppointmentsByMasterAndDate(master, LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd")));


            for(LocalTime time : allTimes) {
                if(isAvailableTime(
                        appointmentsByDateAndMaster,
                        time,
                        60L,
                        salon.getClosedTime(),
                        salon.getOpenTime())
                ){
                    times.add(time);
                }
            }


        return times;
    }

    private boolean hasAppointmentsForGivenDate(List<Appointment> appointments, LocalDate date){

        return !appointments.stream()
                .filter(appointment -> appointment.getDate().equals(date))
                .toList()
                .isEmpty();
    }


    private boolean isAvailableTime(List<Appointment> appointments, LocalTime time, Long duration, LocalTime closedTime, LocalTime openTime){

            TreeMap<LocalTime, LocalTime> map = new TreeMap<>();
             LocalTime[][] array = new LocalTime[appointments.size()][2];

        for (Appointment appointment : appointments) {
            map.put(appointment.getTime(),
                    appointment.getTime().plusMinutes(appointment.getMassage().getDuration()));
        }


        int index = 0;
         for(Map.Entry<LocalTime, LocalTime> entry : map.entrySet()){
             array[index][0] = entry.getKey();
             array[index][1] = entry.getValue();
             index++;
         }


        LocalTime theEarliestStartTime = array[0][0];
        LocalTime theLastEndTime = array[array.length-1][1];


        for(int i = 0; i < array.length; i++) {

            if (array[i][0].equals(theEarliestStartTime)) {
                if (time.plusMinutes(duration).isBefore(array[i][0]) && (time.isAfter(openTime) || time.equals(openTime))) {
                    return true;
                }

            }
            if (array[i][1].equals(theLastEndTime)) {
                if (time.isAfter(array[i][1]) &&
                        time.plusMinutes(duration).isBefore(closedTime) ||
                        time.plusMinutes(duration).equals(closedTime)) {
                    return true;
                }

            }

            if (i > 0) {
                if (time.isAfter(array[i - 1][1]) && time.plusMinutes(duration).isBefore(array[i][0])) {
                    return true;
                }
            }

        }

        return false;
    }

    @Override
    public List<ResponseAppointmentDTO> getAppointmentsByDateAndSalon(LocalDate date, RequestSalonDTO salonDTO) {
        return List.of();
    }

    @Override
    public List<ResponseAppointmentDTO> getAppointmentsByDateAndMasterEmail(LocalDate date, String masterEmail) {
        return List.of();
    }

    @Override
    public List<ResponseAppointmentDTO> getAllFreeAppointmentsForDate(LocalDate date) {
        return List.of();
    }


    @Override
    public ResponseAppointmentDTO createAppointment(CreationRequestAppointmentDTO appointmentDTO) {
        if(appointmentDTO == null)
            return null;

        Appointment appointment = Appointment.builder()
                .admin(adminRepository.findByEmail(appointmentDTO.getAdminEmail()))
                .cabinet(cabinetRepository.findById(appointmentDTO.getCabinetID()).orElse(null))
                .client(clientRepository.findByEmail(appointmentDTO.getClientEmail()))
                .salon(salonRepository.findById(appointmentDTO.getSalonID()).orElse(null))
                .master(masterRepository.findByEmail(appointmentDTO.getMasterEmail()))
                .massage(massageRepository.findById(appointmentDTO.getMassageID()).orElse(null))
                .date(LocalDate.parse(appointmentDTO.getDateDTO(), DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .time(LocalTime.parse(appointmentDTO.getTimeDTO(), DateTimeFormatter.ofPattern("HH:mm")))
                .build();

        Master master = masterRepository.findByEmail(appointment.getMaster().getEmail());
        master.addAppointment(appointment);
//        masterRepository.save(master);

        return appointmentMapper.appointmentToResponseAppointmentDTO(
                appointmentRepository.save(appointment)
        );
    }

    @Override
    public ResponseAppointmentDTO updateAppointmentById(Long id, RequestAppointmentDTO appointmentDTO) {

        return null;
    }

    @Override
    public ResponseAppointmentDTO cancelAppointmentByDateTimeAndClient(LocalDateTime dateTime, String clientPhone) {
        return null;
    }

    @Override
    public void deleteAppointmentByDateTimeAndMaster(LocalDateTime dateTime, String masterPhone) {

    }

    @Override
    public void deleteAllAppointmentsByDateAndMaster(LocalDate date, String masterPhone) {

    }

    @Override
    public void deleteAppointmentById(Long id) {
        if(id == null)
            throw  new NoSuchElementException("appointment is not present");

        appointmentRepository.deleteById(id);
    }

    @Override
    public void deleteAppointmentsByMasterAndDateAndSalon(String masterEmail, String date, Long salonId) {
        if(masterEmail != null && date != null && salonId != null){
            List<Appointment> appointments = appointmentRepository.findAll().stream()
                    .filter(appointment -> appointment.getMaster().getEmail().equals(masterEmail) &&
                            appointment.getDate().equals(LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))) &&
                            appointment.getSalon().getId().equals(salonId)
                    )
                    .toList();

            if(appointments.isEmpty())
                throw  new NoSuchElementException("nothing to delete!");

            appointments.forEach(appointment -> {
                appointmentRepository.deleteById(appointment.getId());
            });
        }
    }

}
