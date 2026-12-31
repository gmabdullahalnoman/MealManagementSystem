
package com.mealmanager.MealManagementSystem.service;

import com.mealmanager.MealManagementSystem.dto.MemberBalanceResponse;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryRequest;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.entity.PeriodSummary;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PeriodSummaryServiceTest {

    @Mock
    private PeriodRepository periodRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MealLogRepository mealLogRepository;

    @Mock
    private DepositRepository depositRepository;

    @Mock
    private BazarExpenseRepository bazarExpenseRepository;

    @Mock
    private PeriodSummaryRepository periodSummaryRepository;

    @InjectMocks
    private PeriodSummaryService periodSummaryService;

    @Test
    void getMemberBalance_shouldIncludeOpeningBalance() {

        // Arrange
        MealGroup mealGroup = new MealGroup();
        mealGroup.setId(1L);

        Period period = new Period();
        period.setId(1L);
        period.setMealGroup(mealGroup);

        Member member = new Member();
        member.setId(1L);
        member.setName("Noman");
        member.setMealGroup(mealGroup);

        PeriodSummary summary = new PeriodSummary();
        summary.setOpeningBalance(new BigDecimal("50.00"));

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(mealLogRepository.getTotalMealByPeriod(1L))
                .thenReturn(new BigDecimal("10.00"));

        when(bazarExpenseRepository.getTotalExpenseByPeriod(1L))
                .thenReturn(new BigDecimal("150.00"));

        when(depositRepository.getTotalDepositByPeriod(1L))
                .thenReturn(new BigDecimal("200.00"));

        when(mealLogRepository.getTotalMealByMemberAndPeriod(1L, 1L))
                .thenReturn(new BigDecimal("10.00"));

        when(depositRepository.getTotalDepositByMemberAndPeriod(1L, 1L))
                .thenReturn(new BigDecimal("200.00"));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        // Act
        MemberBalanceResponse response =
                periodSummaryService.getMemberBalance(1L, 1L);

        // Assert
        assertEquals(
                0,
                new BigDecimal("50.00").compareTo(response.getOpeningBalance())
        );

        assertEquals(
                0,
                new BigDecimal("150.00").compareTo(response.getMealCost())
        );

        assertEquals(
                0,
                new BigDecimal("100.00").compareTo(response.getClosingBalance())
        );

        assertEquals(
                0,
                new BigDecimal("100.00").compareTo(response.getBalance())
        );
    }
    @Test
    void settleMemberBalance_shouldRejectAmountExceedingOutstandingBalance() {
        // Arrange
        Period period = new Period();
        period.setId(1L);
        period.setStatus("completed");

        Member member = new Member();
        member.setId(1L);

        PeriodSummary summary = new PeriodSummary();
        summary.setPeriod(period);
        summary.setMember(member);
        summary.setClosingBalance(new BigDecimal("100.00"));
        summary.setSettlementAmount(BigDecimal.ZERO);
        summary.setSettlementRecorded(false);
        summary.setCarriedForward(false);

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(new BigDecimal("150.00"));
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        // Act & Assert
        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );
    }
    @Test
    void settleMemberBalance_shouldRejectDuplicateSettlement() {
        // Arrange
        Period period = new Period();
        period.setId(1L);
        period.setStatus("completed");

        Member member = new Member();
        member.setId(1L);

        PeriodSummary summary = new PeriodSummary();
        summary.setPeriod(period);
        summary.setMember(member);
        summary.setClosingBalance(new BigDecimal("100.00"));
        summary.setSettlementAmount(new BigDecimal("50.00"));
        summary.setSettlementRecorded(true);
        summary.setCarriedForward(false);

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(new BigDecimal("50.00"));
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        // Act & Assert
        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );
    }
    @Test
    void settleMemberBalance_shouldRejectSettlementForActivePeriod() {
        // Arrange
        Period period = new Period();
        period.setId(1L);
        period.setStatus("active");

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(new BigDecimal("50.00"));
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        // Act & Assert
        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );

        verify(periodSummaryRepository, never())
                .findByPeriodIdAndMemberId(1L, 1L);
    }
    @Test
    void settleMemberBalance_shouldRejectZeroAmount() {
        Period period = new Period();
        period.setId(1L);
        period.setStatus("completed");

        Member member = new Member();
        member.setId(1L);

        PeriodSummary summary = new PeriodSummary();
        summary.setPeriod(period);
        summary.setMember(member);
        summary.setClosingBalance(new BigDecimal("100.00"));
        summary.setSettlementAmount(BigDecimal.ZERO);
        summary.setSettlementRecorded(false);
        summary.setCarriedForward(false);

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(BigDecimal.ZERO);
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );
    }
    @Test
    void settleMemberBalance_shouldRejectWrongSign() {
        Period period = new Period();
        period.setId(1L);
        period.setStatus("completed");

        Member member = new Member();
        member.setId(1L);

        PeriodSummary summary = new PeriodSummary();
        summary.setPeriod(period);
        summary.setMember(member);
        summary.setClosingBalance(new BigDecimal("100.00"));
        summary.setSettlementAmount(BigDecimal.ZERO);
        summary.setSettlementRecorded(false);
        summary.setCarriedForward(false);

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(new BigDecimal("-50.00"));
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );
    }
    @Test
    void settleMemberBalance_shouldRejectSettlementWhenBalanceIsZero() {
        Period period = new Period();
        period.setId(1L);
        period.setStatus("completed");

        Member member = new Member();
        member.setId(1L);

        PeriodSummary summary = new PeriodSummary();
        summary.setPeriod(period);
        summary.setMember(member);
        summary.setClosingBalance(BigDecimal.ZERO);
        summary.setSettlementAmount(BigDecimal.ZERO);
        summary.setSettlementRecorded(false);
        summary.setCarriedForward(false);

        PeriodSummaryRequest request = new PeriodSummaryRequest();
        request.setMemberId(1L);
        request.setSettlementAmount(new BigDecimal("10.00"));
        request.setSettlementDate(LocalDate.now());

        when(periodRepository.findById(1L))
                .thenReturn(Optional.of(period));

        when(periodSummaryRepository.findByPeriodIdAndMemberId(1L, 1L))
                .thenReturn(Optional.of(summary));

        assertThrows(
                BadRequestException.class,
                () -> periodSummaryService.settleMemberBalance(1L, request)
        );
    }
}
