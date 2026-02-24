package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
public class Visit extends AbstractEntity{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime visitDate = LocalDateTime.now();

    @Column(nullable = false)
    private int xpEarned;

    @ManyToOne @JoinColumn(name="member_id")
    private Member member;
}
