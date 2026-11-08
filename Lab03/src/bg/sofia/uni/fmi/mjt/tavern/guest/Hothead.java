package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Hothead extends Guest {
    private static final int HOTHEAD_THRESHOLD = 4;

    public Hothead(String name) {
        super(name);
        super.drunkennessThreshold = HOTHEAD_THRESHOLD;
    }

    @Override
    public boolean getInsulted() {
        return super.setMood(Mood.BRAWLING);
    }

    @Override
    public boolean getCheated() {
        boolean firstEscalation = super.escalateMood();
        boolean secondEscalation = super.escalateMood();
        return firstEscalation || secondEscalation;
    }

    @Override
    public void reactToCheatingOrInsult(Guest from, Guest to) {
        to.escalateMood();
    }
}