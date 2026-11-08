package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.TavernContext;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;

public final class Leave implements Event {
    private final String guestName;

    public Leave(String guest) {
        if (guest == null) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guest because guest name is null."
            );
        }

        if (guest.isBlank()) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guest because guest name is blank."
            );
        }

        guestName = guest;
    }

    public String guest() {
        return guestName;
    }

    @Override
    public void happen(TavernContext tavern)
            throws UnpaidTabException, NoSuchGuestException {
        Guest guest = tavern.findGuest(guestName);

        if (guest.getTab() > 0) {
            tavern.ban(guest);
            tavern.removeGuest(guestName);
            throw new UnpaidTabException(
                    "Guest with name " + guestName + " has not paid their tab upon leaving."
            );
        }

        tavern.removeGuest(guestName);
    }
}
