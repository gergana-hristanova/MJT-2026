package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;

import java.util.function.Consumer;

public interface TavernContext {
    Guest findGuest(String guestName) throws NoSuchGuestException;

    void removeGuest(String guestName);

    void ban(Guest guest);
    int rakiaPrice();
    public void forEachGuest(Consumer<Guest> action);
}