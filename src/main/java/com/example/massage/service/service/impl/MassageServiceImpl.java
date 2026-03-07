package com.example.massage.service.service.impl;

import com.example.massage.service.creationrequestDTO.CreationRequestMassageDTO;
import com.example.massage.service.mappers.MassageMapper;
import com.example.massage.service.mappers.MasterMapper;
import com.example.massage.service.mappers.SalonMapper;
import com.example.massage.service.model.Massage;
import com.example.massage.service.model.Salon;
import com.example.massage.service.model.enums.BodyPart;
import com.example.massage.service.repo.MassageRepository;
import com.example.massage.service.responseDTO.ResponseMassageDTO;
import com.example.massage.service.responseDTO.ResponseMasterDTO;
import com.example.massage.service.responseDTO.ResponseSalonDTO;
import com.example.massage.service.service.MassageService;
import com.example.massage.service.updaterequestDTO.RequestMassageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MassageServiceImpl implements MassageService {

    private final MassageRepository massageRepository;
    private final MassageMapper massageMapper;
    private final MasterMapper masterMapper;
    private final SalonMapper salonMapper;


    private boolean massageNameInMassagesList(String name, List<Massage> massages){
        AtomicBoolean inMassagesList = new AtomicBoolean(false);
        massages.forEach(massage -> {
            if(massage.getName().contains(name)){
                inMassagesList.set(true);
            }
        });
        return inMassagesList.get();
    }

    @Override
    public List<ResponseMassageDTO> getAll() {
        return massageRepository.findAll().stream()
                .map(massageMapper::massageToResponseMassageDTO)
                .toList();
    }

    @Override
    public ResponseMassageDTO getMassageById(Long id) {
        Massage massage = massageRepository.findById(id).orElse(null);
        return massage == null
                ? null
                : massageMapper.massageToResponseMassageDTO(massage);
    }

    @Override
    public Map<String,Set<ResponseSalonDTO>> getSalonsByMassageName(String name) {

        List<Massage> massages = massageRepository.findAll().stream()
                .filter(massage -> massage.getName().contains(name))
                .toList();

        Map<String, Set<ResponseSalonDTO>> map = new TreeMap<>();
        massages.forEach(massage ->  {

            List<Salon> salons = new ArrayList<>();
            massage.getMasters().forEach(master -> {
                salons.addAll(master.getSalons());
            });

            Set<Salon> salonsSet = new TreeSet<>((o1, o2) -> o1.getName().equals(o2.getName())
                    ? o1.getAddress().toString().compareTo(o2.getAddress().toString())
                    :o1.getName().compareTo(o2.getName()));
            salonsSet.addAll(salons);
            map.put(massage.getName(),
                    salonsSet.stream().map(salonMapper::salonToResponseSalonDTO)
                            .collect(Collectors.toSet()));
        });

        return map;
    }

    @Override
    public Map<String,List<ResponseMasterDTO>> getMastersByMassage(String name) {

        Map<String, List<ResponseMasterDTO>> massgeToMasterMap = new TreeMap<>();

        List<Massage> massagesByName = massageRepository.findAll().stream()
                .filter(massage -> massage.getName().contains(name))
                .toList();

        massagesByName.forEach(massage -> {
            massgeToMasterMap.put(massage.getName(),
                        massage.getMasters().stream()
                                .map(masterMapper::masterToResponseMasterDTO)
                                .toList()
                    );
        });

        return massgeToMasterMap;
    }

    @Override
    public List<ResponseMassageDTO> getAllMassagesByBodyPart(String bodyPart) {

        if(Arrays.stream(BodyPart.values())
                .filter(bodyPart1 -> bodyPart1.toString()
                                .contains(bodyPart.toUpperCase().trim()))
                .toList().isEmpty()
        )
            return null;

        return massageRepository.findAll().stream()
                .filter(massage -> massage.getName().contains(bodyPart))
                .map(massageMapper::massageToResponseMassageDTO)
                .toList();
    }

    @Override
    public List<ResponseMasterDTO> getMastersByMassageId(Long id) {
        if(id == null)
            return null;
        Massage massage = massageRepository.findById(id).orElse(null);
        if(massage != null){
            return massage.getMasters().stream()
                    .map(masterMapper::masterToResponseMasterDTO)
                    .toList();
        }

        return List.of();
    }

    @Override
    public ResponseMassageDTO createMassage(CreationRequestMassageDTO massageDTO) {
        if(massageDTO == null)
            return null;

        Massage massage = Massage.builder()
                .name(massageDTO.getName())
                .price(massageDTO.getPrice())
                .duration(massageDTO.getDuration())
                .build();

        return massageMapper.massageToResponseMassageDTO(massageRepository.save(massage));
    }


    @Override
    public ResponseMassageDTO updateMassageById(Long id, Map<String, String> updates) {
        if(id == null || updates == null)
            return null;

        Massage massage = massageRepository.findById(id).orElse(null);
        System.out.println("updates " + updates);
        if(massage != null){
            if(updates.get("name") != null)
                massage.setName((String) updates.get("name"));

            if(updates.get("duration") != null)
                massage.setDuration(Long.valueOf(updates.get("duration")));

            if(updates.get("price") != null)
                massage.setPrice(Integer.valueOf(updates.get("price")));

            return massageMapper.massageToResponseMassageDTO(massageRepository.save(massage));
        }

        return null;
    }

    @Override
    public ResponseMassageDTO updateMassageById(Long id, RequestMassageDTO massageDTO) {
        if(id == null || massageDTO == null)
            return null;

        Massage massage = massageRepository.findById(id).orElse(null);
        if(massage != null){
            massage.setPrice(massageDTO.getPrice());
            massage.setName(massageDTO.getName());
            massage.setDuration(massageDTO.getDuration());

            return massageMapper.massageToResponseMassageDTO(massageRepository.save(massage));
        }
        return null;
    }

    @Override
    public void deleteMassageById(Long id) {
        if(id == null)
            throw  new NullPointerException("nullable id");

        Massage massage = massageRepository.findById(id).orElse(null);

        if(massage == null)
            throw new NoSuchElementException("massage not found");

        massageRepository.deleteById(id);

        if(massageRepository.findById(id).isPresent())
            throw new RuntimeException("error has occurred while deleting");
    }
}
