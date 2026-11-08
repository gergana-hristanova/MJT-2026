import bg.sofia.uni.fmi.mjt.tavern.TavernAPI;
import bg.sofia.uni.fmi.mjt.tavern.TavernAPIImpl;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Drunkard;

void main() {
    TavernAPI tavern = new TavernAPIImpl(3);
    final int guestCount = 100;

    System.out.println("=== Admitting 100 guests ===");
    try {
        for (int i = 0; i < guestCount; i++) {
            tavern.admit(new Drunkard(guestName(i)));
        }

        String[] inside = tavern.guestsInside();
        check(inside.length == guestCount, "Expected 100 guests inside");
        for (int i = 0; i < guestCount; i++) {
            check(inside[i].equals(guestName(i)), "Admission order is incorrect");
        }
        System.out.println("Admission count and order: passed");
    } catch (BannedGuestException | GuestAlreadyInsideException e) {
        System.out.println("Unexpected admission exception: " + e.getMessage());
        return;
    }

    System.out.println("=== Testing events for all guests ===");
    try {
        for (int i = 0; i < guestCount; i++) {
            String name = guestName(i);
            tavern.handle(new Drink(name, i + 1));
            check(tavern.tabOf(name) == (i + 1) * 3, "Incorrect tab for " + name);
            check(tavern.moodOf(name).name().equals("CALM"), "Drink changed mood for " + name);
        }

        for (int i = 0; i < guestCount; i++) {
            tavern.handle(new Pay(guestName(i), (i + 1) * 3));
            check(tavern.tabOf(guestName(i)) == 0, "Payment failed for " + guestName(i));
        }
        System.out.println("Drink, lookup, mood, tab, and payment checks: passed");
    } catch (BrawlException | UnpaidTabException | NoSuchGuestException e) {
        System.out.println("Unexpected event exception: " + e.getMessage());
        return;
    }

    System.out.println("=== Testing removal and compaction ===");
    try {
        tavern.handle(new Leave(guestName(0)));
        tavern.handle(new Leave(guestName(49)));
        tavern.handle(new Leave(guestName(99)));

        String[] remaining = tavern.guestsInside();
        check(remaining.length == 97, "Expected 97 guests after removals");
        check(remaining[0].equals(guestName(1)), "First guest was not removed");
        check(remaining[48].equals(guestName(50)), "Middle guest was not removed");
        check(remaining[96].equals(guestName(98)), "Last guest was not removed");
        System.out.println("Removal, ordering, and array compaction: passed");
    } catch (BrawlException | UnpaidTabException | NoSuchGuestException e) {
        System.out.println("Unexpected removal exception: " + e.getMessage());
        return;
    }

    System.out.println("=== Testing expected exceptions ===");
    try {
        tavern.admit(new Drunkard(guestName(1)));
        System.out.println("ERROR: duplicate guest was admitted");
    } catch (GuestAlreadyInsideException e) {
        System.out.println("Duplicate admission: passed");
    } catch (BannedGuestException e) {
        System.out.println("ERROR: duplicate guest was treated as banned");
    }

    try {
        tavern.handle(new Drink("missing", 1));
        System.out.println("ERROR: missing guest was used in an event");
    } catch (NoSuchGuestException e) {
        System.out.println("Missing guest event: passed");
    } catch (BrawlException | UnpaidTabException e) {
        System.out.println("ERROR: wrong exception for missing guest event");
    }

    try {
        tavern.moodOf("missing");
        System.out.println("ERROR: missing guest mood was returned");
    } catch (NoSuchGuestException e) {
        System.out.println("Missing guest lookup: passed");
    }

    System.out.println("All 100-guest checks completed.");
}

String guestName(int index) {
    return String.format("Guest-%03d", index);
}

void check(boolean condition, String message) {
    if (!condition) {
        throw new AssertionError(message);
    }
}
