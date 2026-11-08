package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.TavernContext;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;

public final class Pay implements Event {
    private final String guestName;
    private final int amount;

    public Pay(String guest, int amount) {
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

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Cannot apply event to guest because pay amount is not positive."
            );
        }

        guestName = guest;
        this.amount = amount;
    }

    public String guest() {
        return guestName;
    }

    public int amount() {
        return amount;
    }

    @Override
    public void happen(TavernContext tavern) throws NoSuchGuestException {
        Guest guest = tavern.findGuest(guestName);
        guest.pay(amount);
    }
}
