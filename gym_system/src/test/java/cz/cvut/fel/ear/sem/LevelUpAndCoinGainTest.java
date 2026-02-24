package cz.cvut.fel.ear.sem;

import cz.cvut.fel.ear.sem.domain.Profile;
import cz.cvut.fel.ear.sem.domain.LevelRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelUpAndCoinGainTest {

    private Profile profile;

    @BeforeEach
    void setUp() {
        profile = new Profile();
        profile.setXp(0);
        profile.setLevel(1);
        profile.setCoins(0);
    }

    @Test
    void xpIncreaseShouldAffectLevelAndCoinsCorrectly() {

        // --- add XP but not enough to level up ---
        profile.addXp(50);

        assertEquals(50, profile.getXp(), "XP should be increased");
        assertEquals(1, profile.getLevel(), "Level should remain 1");
        assertEquals(0, profile.getCoins(), "Coins should remain unchanged");

        // --- reach level 2 exactly ---
        int xpToNextLevel = 100 - profile.getXp();
        profile.addXp(xpToNextLevel);

        assertEquals(100, profile.getXp(), "XP should be exactly 100");
        assertEquals(2, profile.getLevel(), "Level should increase to 2");
        assertEquals(
                LevelRule.calculateCoinsReward(2),
                profile.getCoins(),
                "Coins should be rewarded for reaching level 2"
        );

        // --- add large amount of XP ---
        profile.addXp(1000);

        int expectedLevel = LevelRule.calculateLevel(profile.getXp());
        assertEquals(expectedLevel, profile.getLevel(), "Level should follow LevelRule formula");

        // --- verify total coins ---
        double expectedCoins = 0;
        for (int lvl = 2; lvl <= expectedLevel; lvl++) {
            expectedCoins += LevelRule.calculateCoinsReward(lvl);
        }

        assertEquals(
                expectedCoins,
                profile.getCoins(),
                "Coins should equal sum of rewards for all reached levels"
        );
    }
}
