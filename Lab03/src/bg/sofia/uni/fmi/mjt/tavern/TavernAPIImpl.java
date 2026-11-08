package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.*;
import bg.sofia.uni.fmi.mjt.tavern.exception.*;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;
import bg.sofia.uni.fmi.mjt.tavern.impl.GuestArray;

import java.util.function.Consumer;

public class TavernAPIImpl implements TavernAPI, TavernContext {
    private final GuestArray bookOfBanned;
    private final GuestArray inside;
    private final int rakiaPrice;

    public TavernAPIImpl(int rakiaPrice) {
        if (rakiaPrice <= 0) {
            throw new IllegalArgumentException(
                    "Cannot set rakia price because it is not positive."
            );
        }

        this.rakiaPrice = rakiaPrice;
        bookOfBanned = new GuestArray();
        inside = new GuestArray();
    }

    @Override
    public void admit(Guest guest) throws BannedGuestException, GuestAlreadyInsideException {
        if (guest == null) {
            throw new IllegalArgumentException("Cannot admit guest because guest is null.");
        }

        if (isBanned(guest)) {
            throw new BannedGuestException();
        }

        if (isAlreadyInside(guest)) {
            throw new GuestAlreadyInsideException();
        }

        guest.makeDefault();
        inside.add(guest);
    }

    @Override
    public void handle(Event event)
            throws UnpaidTabException, BrawlException, NoSuchGuestException {
        switch (event) {
            case null -> throw new IllegalArgumentException("Cannot handle event because event is null.");
            case Drink d -> d.happen(this);
            case Cheat c -> c.happen(this);
            case Insult i -> i.happen(this);
            case Leave l -> l.happen(this);
            case Pay p -> p.happen(this);
        }
    }

    @Override
    public Mood moodOf(String name) throws NoSuchGuestException {
        return findGuest(name).getMood();
    }

    @Override
    public int tabOf(String name) throws NoSuchGuestException {
        return findGuest(name).getTab();
    }

    @Override
    public String[] guestsInside() {
        return inside.getNames();
    }

    @Override
    public String[] bannedGuests() {
        return bookOfBanned.getNames();
    }

    @Override
    public Guest findGuest(String guestName) throws NoSuchGuestException {
        Guest guest = inside.find(guestName);
        if (guest == null) {
            throw new NoSuchGuestException("No guest named " + guestName + " is inside the tavern.");
        }
        return guest;
    }

    @Override
    public void removeGuest(String guestName) {
        inside.remove(guestName);
    }

    @Override
    public void ban(Guest guest) {
        bookOfBanned.add(guest);
        inside.remove(guest.getName());
    }

    @Override
    public int rakiaPrice() {
        return rakiaPrice;
    }

    @Override
    public void forEachGuest(Consumer<Guest> action) {
        inside.forEach(guest -> {
            if (!bookOfBanned.contains(guest)) {
                action.accept(guest);
            }
        });
    }

    private boolean isBanned(Guest guest) {
        return bookOfBanned.contains(guest);
    }

    private boolean isAlreadyInside(Guest guest) {
        return inside.contains(guest);
    }
}