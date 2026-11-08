package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.TavernContext;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

public final class Cheat implements Event {
    private final String from;
    private final String to;

    public Cheat(String from, String to) {
        if (from == null) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guests because from guest name is null."
            );
        }

        if (from.isBlank()) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guests because from guest name is blank."
            );
        }

        if (to == null) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guests because to guest name is null."
            );
        }

        if (to.isBlank()) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guests because to guest name is blank."
            );
        }

        if (to.equals(from)) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guests because from and to guest names are the same."
            );
        }

        this.from = from;
        this.to = to;
    }

    public String from() {
        return from;
    }

    public String to() {
        return to;
    }

    public String cheater() {
        return from;
    }

    public String victim() {
        return to;
    }

    @Override
    public void happen(TavernContext tavern)
            throws BrawlException, NoSuchGuestException {
        Guest guestFrom = tavern.findGuest(from);
        Guest guestTo = tavern.findGuest(to);

        Mood moodBeforeReaction = guestTo.getMood();
        guestTo.getCheated();
        if (guestTo.getIsDrunk()
                && guestTo.getMood().ordinal() > moodBeforeReaction.ordinal()) {
            guestTo.escalateMood();
        }

        tavern.forEachGuest(guest -> {
            if (guest != guestFrom && guest != guestTo) {
                guest.reactToCheatingOrInsult(guestFrom, guestTo);
            }
        });

        if (guestTo.getMood() == Mood.BRAWLING) {
            tavern.ban(guestFrom);
            tavern.ban(guestTo);
            tavern.removeGuest(from);
            tavern.removeGuest(to);

            throw new BrawlException(
                    "Guest " + to +
                            " started a brawl after getting cheated by " +
                            from + ".", new CheatingException());
        }
    }
}
