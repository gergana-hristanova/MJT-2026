package bg.sofia.uni.fmi.mjt.tavern.guest;

public enum Mood {
    CALM,
    TENSE,
    ANGRY,
    BRAWLING;

    public Mood escalate() {
        return switch (this) {
            case CALM -> Mood.TENSE;
            case TENSE -> Mood.ANGRY;
            case ANGRY, BRAWLING -> Mood.BRAWLING;
        };
    }

    public Mood calmDown() {
        boolean calmDownIsEffective = true;

        return switch (this) {
            case CALM, TENSE -> Mood.CALM;
            case ANGRY -> Mood.TENSE;
            case BRAWLING -> Mood.ANGRY;
        };
    }
}
