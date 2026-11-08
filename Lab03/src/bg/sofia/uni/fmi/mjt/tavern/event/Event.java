package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.TavernContext;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;

public sealed interface Event permits Drink, Cheat, Insult, Pay, Leave {
    void happen(TavernContext tavern)
            throws UnpaidTabException, BrawlException, NoSuchGuestException;
}