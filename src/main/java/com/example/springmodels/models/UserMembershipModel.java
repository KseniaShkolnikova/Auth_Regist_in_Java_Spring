package com.example.springmodels.models;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_membership")
public class UserMembershipModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private ModelUser user;

    @ManyToOne
    @JoinColumn(name = "membership_id")
    private Membership membership;

    private LocalDate startDate;
    private LocalDate endDate;
    @Column(nullable = false)
    private Boolean active = true;
    private Double paidPrice;

    public UserMembershipModel() {}

    public UserMembershipModel(ModelUser user, Membership membership, LocalDate startDate, LocalDate endDate, Double paidPrice) {
        this.user = user;
        this.membership = membership;
        this.startDate = startDate;
        this.endDate = endDate;
        this.paidPrice = paidPrice;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ModelUser getUser() { return user; }
    public void setUser(ModelUser user) { this.user = user; }

    public Membership getMembership() { return membership; }
    public void setMembership(Membership membership) { this.membership = membership; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Double getPaidPrice() { return paidPrice; }
    public void setPaidPrice(Double paidPrice) { this.paidPrice = paidPrice; }
}