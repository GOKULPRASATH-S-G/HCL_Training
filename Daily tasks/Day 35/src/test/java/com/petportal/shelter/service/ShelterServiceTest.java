package com.petportal.shelter.service;

import com.petportal.shelter.dto.ShelterRequest;
import com.petportal.shelter.entity.Shelter;
import com.petportal.shelter.exception.DuplicateResourceException;
import com.petportal.shelter.repository.ShelterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShelterServiceTest {

    @Mock
    private ShelterRepository repository;

    @InjectMocks
    private ShelterService service;

    @Test
    void createShouldSaveShelter() {
        ShelterRequest request = new ShelterRequest(
                "Happy Paws", "12 Main Road", "Erode",
                "contact@happypaws.com", "9876543210");

        when(repository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(repository.save(any(Shelter.class))).thenAnswer(invocation -> {
            Shelter shelter = invocation.getArgument(0);
            return shelter;
        });

        assertDoesNotThrow(() -> service.create(request));
        verify(repository).save(any(Shelter.class));
    }

    @Test
    void createShouldRejectDuplicateEmail() {
        ShelterRequest request = new ShelterRequest(
                "Happy Paws", "12 Main Road", "Erode",
                "contact@happypaws.com", "9876543210");

        when(repository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.create(request));
        verify(repository, never()).save(any(Shelter.class));
    }
}
