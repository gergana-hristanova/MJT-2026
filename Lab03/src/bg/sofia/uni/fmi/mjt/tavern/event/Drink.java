package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.TavernContext;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;

public final class Drink implements Event {
    private final String guestName;
    private final int rakias;

    public Drink(String guest, int rakias) {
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

        if (rakias <= 0) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guest because rakias amount is not positive."
            );
        }

        guestName = guest;
        this.rakias = rakias;
    }

    public String guest() {
        return guestName;
    }

    public int rakias() {
        return rakias;
    }

    @Override
    public void happen(TavernContext tavern) throws NoSuchGuestException {
        Guest guest = tavern.findGuest(guestName);
        guest.drink(rakias, tavern.rakiaPrice());
    }
}
