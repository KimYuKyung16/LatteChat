package com.shinhan.latte.domain.workExperience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shinhan.latte.domain.senior.entity.Senior;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "experience_id", updatable = false)
    private Long experience_id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "senior_id")
    @NotNull
    private Senior senior;

    @Column(name = "name")
    @NotNull
    private String name;

    @Column(name = "work_period")
    @NotNull
    private int workPeriod;

    @Column(name = "company")
    @NotNull
    private String company;

    @Column(name = "job")
    @NotNull
    private String job;
    
}
