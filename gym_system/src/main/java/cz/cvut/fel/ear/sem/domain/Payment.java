package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
@Entity
public class Payment extends AbstractEntity{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PaymentStatus status;

    private LocalDate date;
    private double amount;

    @OneToOne @JoinColumn(name="membership_id")
    private Membership membership;
}
