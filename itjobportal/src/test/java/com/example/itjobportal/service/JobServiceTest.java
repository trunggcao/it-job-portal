package com.example.itjobportal.service;

import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.JobRepository;
import com.example.itjobportal.repository.ResumeRepository;
import com.example.itjobportal.repository.SkilllRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private SkilllRepository skilllRepository;
    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private JobService jobService;

    @Test
    void calculateBillingMonths_shouldRoundUpCalendarMonths() {
        assertEquals(1, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)));
        assertEquals(2, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 2)));
        assertEquals(1, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)));
    }

    @Test
    void calculateBillingMonths_shouldThrowWhenEndDateBeforeStartDate() {
        assertThrows(ResponseStatusException.class, () -> jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9)));
    }

    @Test
    void searchJobs_shouldThrowBadRequestOnInvalidLevel() {
        assertThrows(ResponseStatusException.class, () ->
                jobService.searchJobs("java", null, "SENIOR_INVALID", null, 0, 10));
    }
}
