package com.alumni.searcher.service;

import com.alumni.searcher.client.PhantomBusterClient;
import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.dto.AlumniSearchRequest;
import com.alumni.searcher.entity.Alumni;
import com.alumni.searcher.repository.AlumniRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlumniServiceImpl implements AlumniService {

    private static final Logger log = LoggerFactory.getLogger(AlumniServiceImpl.class);

    private final PhantomBusterClient phantomBusterClient;
    private final AlumniRepository alumniRepository;

    public AlumniServiceImpl(PhantomBusterClient phantomBusterClient, AlumniRepository alumniRepository) {
        this.phantomBusterClient = phantomBusterClient;
        this.alumniRepository = alumniRepository;
    }

    @Override
    @Transactional
    public List<AlumniDto> searchAlumni(AlumniSearchRequest request) {
        log.info("Searching alumni for university: {}, designation: {}, passoutYear: {}",
                request.getUniversity(), request.getDesignation(), request.getPassoutYear());

        List<AlumniDto> results = phantomBusterClient.searchAlumni(
                request.getUniversity(),
                request.getDesignation(),
                request.getPassoutYear()
        );

        List<Alumni> entities = results.stream()
                .map(dto -> Alumni.builder()
                        .name(dto.getName())
                        .currentRole(dto.getCurrentRole())
                        .university(dto.getUniversity() != null ? dto.getUniversity() : request.getUniversity())
                        .location(dto.getLocation())
                        .linkedinHeadline(dto.getLinkedinHeadline())
                        .passoutYear(dto.getPassoutYear())
                        .build())
                .collect(Collectors.toList());

        alumniRepository.saveAll(entities);
        log.info("Saved {} alumni profiles to database", entities.size());

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlumniDto> getAllAlumni() {
        return alumniRepository.findAll().stream()
                .map(entity -> AlumniDto.builder()
                        .name(entity.getName())
                        .currentRole(entity.getCurrentRole())
                        .university(entity.getUniversity())
                        .location(entity.getLocation())
                        .linkedinHeadline(entity.getLinkedinHeadline())
                        .passoutYear(entity.getPassoutYear())
                        .build())
                .collect(Collectors.toList());
    }
}
