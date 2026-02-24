package cz.cvut.fel.ear.sem.domain;


public class LevelRule{

    private LevelRule() {}

    public static int calculateLevel(int experience) {
        return (int) Math.sqrt(experience / 100.0) + 1;
    }


    public static double calculateCoinsReward(int level) {
        return level * 10;
    }
}