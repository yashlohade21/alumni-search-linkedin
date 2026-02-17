package com.alumni.searcher.service;

import com.alumni.searcher.client.PhantomBusterClient;
import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.dto.AlumniSearchRequest;
import com.alumni.searcher.entity.Alumni;
import com.alumni.searcher.exception.PhantomBusterException;
import com.alumni.searcher.repository.AlumniRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlumniServiceImplTest {

    @Mock
    private PhantomBusterClient phantomBusterClient;

    @Mock
    private AlumniRepository alumniRepository;

    @InjectMocks
    private AlumniServiceImpl alumniService;

    @Captor
    private ArgumentCaptor<List<Alumni>> alumniListCaptor;

    private AlumniSearchRequest searchRequest;
    private List<AlumniDto> mockAlumniDtos;

    @BeforeEach
    void setUp() {
        searchRequest = new AlumniSearchRequest("University of XYZ", "Software Engineer", "2020");

        mockAlumniDtos = Arrays.asList(
                AlumniDto.builder()
                        .name("John Doe")
                        .currentRole("Software Engineer")
                        .university("University of XYZ")
                        .location("New York, NY")
                        .linkedinHeadline("Passionate Software Engineer at XYZ Corp")
                        .passoutYear(2020)
                        .build(),
                AlumniDto.builder()
                        .name("Jane Smith")
                        .currentRole("Data Scientist")
                        .university("University of XYZ")
                        .location("San Francisco, CA")
                        .linkedinHeadline("Data Scientist | AI Enthusiast")
                        .passoutYear(2019)
                        .build()
        );
    }

    @Test
    void searchAlumni_callsPhantomBusterAndSavesToDb() {
        when(phantomBusterClient.searchAlumni("University of XYZ", "Software Engineer", "2020"))
                .thenReturn(mockAlumniDtos);
        when(alumniRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        List<AlumniDto> results = alumniService.searchAlumni(searchRequest);

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getName()).isEqualTo("John Doe");
        assertThat(results.get(1).getName()).isEqualTo("Jane Smith");

        verify(phantomBusterClient).searchAlumni("University of XYZ", "Software Engineer", "2020");
        verify(alumniRepository).saveAll(alumniListCaptor.capture());

        List<Alumni> savedAlumni = alumniListCaptor.getValue();
        assertThat(savedAlumni).hasSize(2);
        assertThat(savedAlumni.get(0).getName()).isEqualTo("John Doe");
        assertThat(savedAlumni.get(0).getUniversity()).isEqualTo("University of XYZ");
    }

    @Test
    void searchAlumni_whenPhantomBusterFails_throwsException() {
        when(phantomBusterClient.searchAlumni(anyString(), anyString(), anyString()))
                .thenThrow(new PhantomBusterException("API failure"));

        assertThatThrownBy(() -> alumniService.searchAlumni(searchRequest))
                .isInstanceOf(PhantomBusterException.class)
                .hasMessageContaining("API failure");

        verify(alumniRepository, never()).saveAll(anyList());
    }

    @Test
    void searchAlumni_withNullUniversityInResult_usesRequestUniversity() {
        List<AlumniDto> resultsWithNullUni = Collections.singletonList(
                AlumniDto.builder()
                        .name("Test User")
                        .currentRole("Engineer")
                        .university(null)
                        .build()
        );

        when(phantomBusterClient.searchAlumni(anyString(), anyString(), anyString()))
                .thenReturn(resultsWithNullUni);
        when(alumniRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        alumniService.searchAlumni(searchRequest);

        verify(alumniRepository).saveAll(alumniListCaptor.capture());
        assertThat(alumniListCaptor.getValue().get(0).getUniversity()).isEqualTo("University of XYZ");
    }

    @Test
    void getAllAlumni_returnsAllSavedAlumni() {
        List<Alumni> entities = Arrays.asList(
                Alumni.builder()
                        .id(1L).name("John Doe").currentRole("Software Engineer")
                        .university("University of XYZ").location("New York, NY")
                        .linkedinHeadline("Passionate Software Engineer").passoutYear(2020)
                        .build(),
                Alumni.builder()
                        .id(2L).name("Jane Smith").currentRole("Data Scientist")
                        .university("University of XYZ").location("San Francisco, CA")
                        .linkedinHeadline("Data Scientist | AI Enthusiast").passoutYear(2019)
                        .build()
        );

        when(alumniRepository.findAll()).thenReturn(entities);

        List<AlumniDto> results = alumniService.getAllAlumni();

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getName()).isEqualTo("John Doe");
        assertThat(results.get(1).getName()).isEqualTo("Jane Smith");
        verify(alumniRepository).findAll();
    }

    @Test
    void getAllAlumni_whenEmpty_returnsEmptyList() {
        when(alumniRepository.findAll()).thenReturn(Collections.emptyList());

        List<AlumniDto> results = alumniService.getAllAlumni();

        assertThat(results).isEmpty();
    }
}
