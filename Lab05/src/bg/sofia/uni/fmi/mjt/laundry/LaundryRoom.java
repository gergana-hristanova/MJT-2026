package bg.sofia.uni.fmi.mjt.laundry;

import bg.sofia.uni.fmi.mjt.laundry.basket.LaundryBasket;
import bg.sofia.uni.fmi.mjt.laundry.exception.AlreadyQueuedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyQueueException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;
import bg.sofia.uni.fmi.mjt.laundry.program.WashProgram;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class LaundryRoom implements LaundryRoomAPI {
    private final Deque<WashJob<? extends Garment>> scheduledWashes;
    private final HashMap<String, Integer> ownersAndTokens;

    public LaundryRoom() {
        scheduledWashes = new ArrayDeque<>();
        ownersAndTokens = new HashMap<>();
    }

    @Override
    public <G extends Garment> WashJob<G> scheduleWash(LaundryBasket<G> basket, WashProgram<? super G> program)
            throws AlreadyQueuedException {
        if (basket == null) {
            throw new IllegalArgumentException("basket cannot be null");
        }

        if (program == null) {
            throw new IllegalArgumentException("program cannot be null");
        }

        if (basket.size() == 0) {
            throw new IllegalArgumentException("basket cannot be empty");
        }

        for (WashJob<? extends Garment> queuedJob : scheduledWashes) {
            if (queuedJob.basket() == basket) {
                throw new AlreadyQueuedException("wash job already queued");
            }
        }

        WashJob<G> washJob = new WashJob<>(basket, program);
        scheduledWashes.add(washJob);

        return washJob;
    }

    @Override
    public boolean cancelWash(LaundryBasket<?> basket) {
        if (basket == null) {
            throw new IllegalArgumentException("basket cannot be null");
        }

        Iterator<WashJob<? extends Garment>> iterator = scheduledWashes.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().basket() == basket) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    @Override
    public WashJob<?> runNext() throws EmptyQueueException {
        if (scheduledWashes.isEmpty()) {
            throw new EmptyQueueException("wash job queue is empty");
        }

        WashJob<?> nextJob = scheduledWashes.poll();
        nextJob.wash();

        String nextJobBasketOwner = nextJob.basket().getOwner();

        ownersAndTokens.putIfAbsent(nextJobBasketOwner, 0);
        int ownerNewTokens = ownersAndTokens.get(nextJob.basket().getOwner());

        ++ownerNewTokens;
        ownersAndTokens.put(nextJob.basket().getOwner(), ownerNewTokens);

        return nextJob;
    }

    @Override
    public List<WashJob<?>> getScheduledWashes() {
        return List.copyOf(scheduledWashes);
    }

    @Override
    public int getTokensSpent(String owner) {
        if (owner == null) {
            throw new IllegalArgumentException("owner cannot be null");
        }

        if (owner.isBlank()) {
            throw new IllegalArgumentException("owner cannot be blank");
        }

        return ownersAndTokens.getOrDefault(owner, 0);
    }
}
