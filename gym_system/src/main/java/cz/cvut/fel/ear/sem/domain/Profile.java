package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;

@Getter @Setter
@Entity
public class Profile extends AbstractEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int xp;
    private int level = 1;
    private double coins;

    @OneToOne
    @JoinColumn(name="member_id", nullable = false, unique = true)
    private Member member;

    /**
     * Add Xp to profile
     */
    public void addXp(int amount) {
        this.xp += amount;
        checkLevelUp();
    }
    /**
     * Check if profile has level up
     */
    public void checkLevelUp() {
        int newLevel = LevelRule.calculateLevel(this.xp);


        if (newLevel > this.level) {
            for (int lvl = this.level + 1; lvl <= newLevel; lvl++) {
                this.coins += LevelRule.calculateCoinsReward(lvl);
            }
            this.level = newLevel;
        }
    }
}
