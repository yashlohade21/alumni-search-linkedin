package com.alumni.searcher.service;

import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.dto.AlumniSearchRequest;

import java.util.List;

public interface AlumniService {

    List<AlumniDto> searchAlumni(AlumniSearchRequest request);

    List<AlumniDto> getAllAlumni();
}
