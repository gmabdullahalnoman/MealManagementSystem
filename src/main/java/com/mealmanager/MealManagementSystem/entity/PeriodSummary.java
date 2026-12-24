
package com.mealmanager.MealManagementSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "periodsummaries",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_period_summary_member",
                        columnNames = {"period_id", "member_id"}
                )
        }
        )
public class PeriodSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "period_id", nullable = false)
    private Period period;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "opening_balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(name = "total_meals", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalMeals = BigDecimal.ZERO;

    @Column(name = "meal_rate", nullable = false, precision = 12, scale = 4)
    private BigDecimal mealRate = BigDecimal.ZERO;

    @Column(name = "meal_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal mealCost = BigDecimal.ZERO;

    @Column(name = "total_deposits", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDeposits = BigDecimal.ZERO;

    @Column(name = "closing_balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal closingBalance = BigDecimal.ZERO;

    @Column(name = "settlement_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal settlementAmount = BigDecimal.ZERO;

    @Column(name = "settlement_recorded", nullable = false)
    private Boolean settlementRecorded = false;

    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    @Column(name = "settlement_remark", columnDefinition = "TEXT")
    private String settlementRemark;

    @Column(name = "carried_forward", nullable = false)
    private Boolean carriedForward = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public PeriodSummary() {
    }
}
