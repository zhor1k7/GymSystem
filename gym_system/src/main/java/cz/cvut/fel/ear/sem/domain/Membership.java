package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
@Entity
public class Membership extends AbstractEntity{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String type; // monthly/yearly
    private LocalDate startDate;
    private LocalDate endDate;

    @ManyToOne @JoinColumn(name="member_id")
    private Member member;

    @OneToOne(mappedBy = "membership", cascade = CascadeType.ALL)
    private Payment payment;
}
