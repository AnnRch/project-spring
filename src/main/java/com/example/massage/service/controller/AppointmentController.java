package com.example.massage.service.controller;

import com.example.massage.service.creationrequestDTO.CreationRequestAppointmentDTO;
import com.example.massage.service.responseDTO.ResponseAppointmentDTO;
import com.example.massage.service.responseDTO.ResponseCabinetDTO;
import com.example.massage.service.responseDTO.ResponseMasterDTO;
import com.example.massage.service.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@EnableMethodSecurity
@CrossOrigin(origins = "http://localhost:3000")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public ResponseEntity<List<ResponseAppointmentDTO>> getAll(){
        return appointmentService.getAll().isEmpty()
                ? ResponseEntity.status(HttpStatus.NO_CONTENT).body(null)
                : ResponseEntity.ok(appointmentService.getAll());
    }


    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/paginated")
    public Page<ResponseAppointmentDTO> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
            ){
        System.out.println("from controller " + direction);
         return appointmentService.getAll(page, size, sortBy, direction);
    }


    @GetMapping("/{id}")
    public ResponseAppointmentDTO getById(@PathVariable("id") Long id){
        return appointmentService.getAppointmentById(id);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/{date}/masters")
    public List<ResponseMasterDTO> getMastersByDate(@PathVariable("date") String date){
        return appointmentService.getAllMastersByAppointmentDate(date);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/create")
    public ResponseAppointmentDTO createAppointment(@RequestBody CreationRequestAppointmentDTO appointmentDTO){

        return appointmentService.createAppointment(appointmentDTO);
    }


    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/masters")
    public List<ResponseMasterDTO> getMastersByClientRequest(
            @RequestParam("salonID") Long salonId,
            @RequestParam("date") String date,
            @RequestParam("massageID") Long massageId,
            @RequestParam("time") String time
            ){

        return appointmentService
                .getAllMastersBySalonAndDateAndMassageAndTime(salonId, date, massageId, time);
    }


    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/times/{salonId}/{masterEmail}/{date}")
    public List<LocalTime> getAppointmentsTimes(
            @PathVariable("salonId") Long salonId,
            @PathVariable("masterEmail") String masterEmail,
            @PathVariable("date") String date
            ){

        return appointmentService.getFreeTimesForMasterAndDate(salonId,date,masterEmail);
    }


    @GetMapping("/salons/{id}")
    public List<ResponseAppointmentDTO> getAllBySalonId(@PathVariable("id") Long id){
        return appointmentService.getAllBySalonId(id);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/salons/{id}/masters/{email}")
    public List<ResponseAppointmentDTO> getAllBySalonAndMaster(
            @PathVariable("id") Long id,
            @PathVariable("email") String email
            ){
        return appointmentService.getAllBySalonAndMaster(id, email);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/salons/{id}/{date}")
    public List<ResponseAppointmentDTO> getAllBySalonAndDate(
            @PathVariable("id") Long id,
            @PathVariable("date") String date
    ){
        return appointmentService.getAllBySalonIdAndDate(id, date);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/salons/{id}/masters/{email}/{date}")
    public List<ResponseAppointmentDTO> getALLBySalonAndMasterAndDate(
            @PathVariable("id") Long id,
            @PathVariable("email") String email,
            @PathVariable("date") String date
            ){
        return appointmentService.getAllBySalonAndMasterAndDate(id, email, date);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_USER')")
    @GetMapping("/cabinets")
    public List<ResponseCabinetDTO> getAvailableCabinets(
            @RequestParam("salonID") Long salonId,
            @RequestParam("date") String date,
            @RequestParam("time") String time
    ){
        return appointmentService.getCabinetsBySalonAndDateAndTime(salonId, date, time);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/delete/{id}")
    public void deleteById(@PathVariable("id") Long id){

        appointmentService.deleteAppointmentById(id);

    }
}
