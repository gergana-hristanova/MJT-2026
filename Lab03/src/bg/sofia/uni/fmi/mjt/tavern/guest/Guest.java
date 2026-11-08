package bg.sofia.uni.fmi.mjt.tavern.guest;

public abstract class Guest {
    private final String name;
    private Mood mood;
    private int rakiasDrank;
    private int tab;
    private boolean isDrunk;

    // to be set by descendants
    protected int drunkennessThreshold;

    public Guest(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Cannot create guest because name is null.");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException("Cannot create guest because name is blank.");
        }

        this.name = name;

        makeDefault();
    }

    // getters

    public String getName() {
        return name;
    }

    public Mood getMood() {
        return mood;
    }

    public int getRakiasDrank() {
        return rakiasDrank;
    }

    public int getTab() {
        return tab;
    }

    public boolean getIsDrunk() {
        return isDrunk;
    }

    // events that modify internal state

    public void drink(int rakias, int rakiaPrice) {
        rakiasDrank += rakias;
        tab += rakias * rakiaPrice;

        if (!isDrunk) {
            updateDrunkenness();
        }
    }

    public void pay(int amount) {
        tab -= amount;

        if (tab < 0) {
            tab = 0;
        }
    }

    public boolean getInsulted() {
        return false;
    }

    public boolean getCheated() {
        return false;
    }

    public void reactToCheatingOrInsult(Guest from, Guest to) {
    }

    // mood management

    public boolean setMood(Mood newMood) {
        if (mood == newMood) {
            return false;
        }

        mood = newMood;
        return true;
    }

    public boolean escalateMood() {
        boolean escalationIsEffective = true;

        mood = switch (mood) {
            case CALM -> Mood.TENSE;
            case TENSE -> Mood.ANGRY;
            case ANGRY -> Mood.BRAWLING;
            case BRAWLING -> {
                escalationIsEffective = false;
                yield Mood.BRAWLING;
            }
        };

        return escalationIsEffective;
    }

    public boolean calmDownMood() {
        boolean calmDownIsEffective = true;

        mood = switch (mood) {
            case CALM -> {
                calmDownIsEffective = false;
                yield Mood.CALM;
            }
            case TENSE -> Mood.CALM;
            case ANGRY -> Mood.TENSE;
            case BRAWLING -> Mood.ANGRY;
        };

        return calmDownIsEffective;
    }

    // extra functionalities

    public void makeDefault() {
        mood = Mood.CALM;
        rakiasDrank = 0;
        tab = 0;
        isDrunk = false;
    }

    private void updateDrunkenness() {
        isDrunk = getRakiasDrank() >= drunkennessThreshold;
    }
}
