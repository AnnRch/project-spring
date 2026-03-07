package com.example.massage.service.service.impl;

import com.example.massage.service.creationrequestDTO.CreationMasterDTO;
import com.example.massage.service.creationrequestDTO.CreationRequestMassageDTO;
import com.example.massage.service.mappers.MassageMapper;
import com.example.massage.service.mappers.MasterMapper;
import com.example.massage.service.model.Massage;
import com.example.massage.service.model.Master;
import com.example.massage.service.model.enums.Role;
import com.example.massage.service.repo.MassageRepository;
import com.example.massage.service.repo.MasterRepository;
import com.example.massage.service.responseDTO.ResponseMassageDTO;
import com.example.massage.service.responseDTO.ResponseMasterDTO;
import com.example.massage.service.service.MasterService;
import com.example.massage.service.updaterequestDTO.RequestMasterDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@Transactional
@RequiredArgsConstructor
public class MasterServiceImpl implements MasterService {

    private final MasterRepository masterRepository;
    private final MassageRepository massageRepository;
    private final MasterMapper masterMapper;
    private final MassageMapper massageMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<ResponseMasterDTO> getAllMasters() {
        return masterRepository.findAll().stream()
                .map(masterMapper::masterToResponseMasterDTO)
                .toList();
    }

    @Override
    public ResponseMasterDTO addMassageToMaster(String email, Long id) {
        Master master = masterRepository.findByEmail(email);
        Massage massage = massageRepository.findById(id).orElseThrow(() ->
                    new NoSuchElementException("Massage not found"));
        if(master != null){
            master.addMassage(massage);
            return masterMapper.masterToResponseMasterDTO(masterRepository.save(master));
        }

        return null;
    }

    @Override
    public ResponseMasterDTO deleteMassageFromMaster(String email, Long id) {
        Master master = masterRepository.findByEmail(email);
        Massage massage = massageRepository.findById(id).orElseThrow(() ->
                new NoSuchElementException("Massage not found"));

        if(master != null){
            master.deleteMassage(massage);
            return masterMapper.masterToResponseMasterDTO(masterRepository.save(master));
        }

        return null;
    }


    @Override
    public List<ResponseMassageDTO> getMassagesByMasterEmail(String email) {
        return masterRepository.findByEmail(email).getMassages()
                .stream()
                .map(massageMapper::massageToResponseMassageDTO)
                .toList();
    }

    @Override
    public ResponseMasterDTO getMasterByEmail(String email) {
        return masterMapper.masterToResponseMasterDTO(masterRepository.findByEmail(email));
    }

    @Override
    public List<ResponseMasterDTO> getMastersByMassage(String massageName) {
        return masterRepository.findAll().stream()
                .filter(master -> master.getMassages().stream()
                        .anyMatch(massage -> massage.getName().equals(massageName)))
                .map(masterMapper::masterToResponseMasterDTO)
                .toList();
    }

    private boolean checkMassageNameInListOfMassagesNames(List<Massage> massages, List<String> names){
       AtomicBoolean response = new AtomicBoolean(false);
        massages.forEach(massage -> {
            names.forEach(name -> {
                if(massage.getName().contains(name)){
                    response.set(true);
                }
            });
        });
        return response.get();
    }

    @Override
    public List<ResponseMasterDTO> getMastersByMassagesNames(List<String> names) {
        return masterRepository.findAll().stream()
                .filter(master -> checkMassageNameInListOfMassagesNames(master.getMassages(), names))
                .map(masterMapper::masterToResponseMasterDTO)
                .toList();
    }

    @Override
    public ResponseMasterDTO createMaster(CreationMasterDTO masterDTO) {
        Master existingMaster = masterRepository.findByPhone(masterDTO.getPhone());
        if(existingMaster == null){
            existingMaster = Master.builder()
                    .name(masterDTO.getName())
                    .email(masterDTO.getEmail())
                    .password(passwordEncoder.encode(masterDTO.getPassword()))
                    .phone(masterDTO.getPhone())
                    .gender(masterDTO.getGender())
                    .role(Role.USER)
                    .build();

            return masterMapper.masterToResponseMasterDTO(masterRepository.save(existingMaster));
        }
        return null;
    }


    @Override
    public ResponseMasterDTO updateMasterByEmail(String email, RequestMasterDTO masterDTO) {
        if(email != null && masterDTO != null){
            Master existingMaster = masterRepository.findByEmail(email);
            if(existingMaster != null){
                existingMaster.setEmail(masterDTO.getEmail());
                existingMaster.setName(masterDTO.getName());
                existingMaster.setPassword(masterDTO.getPassword());
                existingMaster.setPhone(masterDTO.getPhone());
                existingMaster.setMassages(masterDTO.getMassagesIDs().stream()
                        .map(massageID -> massageRepository.findById(massageID).orElse(null))
                        .toList()
                );

                return masterMapper.masterToResponseMasterDTO(masterRepository.save(existingMaster));
            }
        }
        return null;
    }

    @Override
    public ResponseMasterDTO updateMasterByPhone(String phone, RequestMasterDTO masterDTO) {
        if(phone != null && masterDTO != null){
            Master existingMaster = masterRepository.findByPhone(phone);
            if(existingMaster != null){
                existingMaster.setEmail(masterDTO.getEmail());
                existingMaster.setName(masterDTO.getName());
                existingMaster.setPassword(masterDTO.getPassword());
                existingMaster.setPhone(masterDTO.getPhone());
                existingMaster.setMassages(masterDTO.getMastersIDs().stream()
                        .map(massageID -> massageRepository.findById(massageID).orElse(null))
                        .toList());

                return masterMapper.masterToResponseMasterDTO(masterRepository.save(existingMaster));
            }
        }
        return null;
    }

    @Override
    public ResponseMasterDTO partialUpdateByEmail(String email, Map<String, Object> updates) {
        if(email == null || updates == null)
            return null;

        Master master = masterRepository.findByEmail(email);
        updates.forEach((key, value) -> {
            switch(key){
                case "name": master.setName((String) value);
                case "email": master.setEmail((String) value);
                case "password": master.setPassword((String) value);
                case "phone": master.setPhone((String) value);
            }
        });
        return masterMapper.masterToResponseMasterDTO(masterRepository.save(master));
    }


    @Override
    public boolean deleteMasterByEmail(String email) {
        if(email != null){
            Master existingMaster = masterRepository.findByEmail(email);
            if(existingMaster != null){
                masterRepository.deleteById(existingMaster.getId());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteMasterByPhone(String phone) {
        if(phone != null){
            Master existingMaster = masterRepository.findByPhone(phone);
            if(existingMaster != null){
                masterRepository.deleteById(existingMaster.getId());
                return  true;
            }
        }
        return false;
    }
}
