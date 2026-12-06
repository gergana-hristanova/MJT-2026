package bg.sofia.uni.fmi.mjt.laundry.basket;

import bg.sofia.uni.fmi.mjt.laundry.exception.BasketOverloadedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyBasketException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

public class LaundryBasket<G extends Garment> implements Iterable<G> {
    private final String owner;
    private final double capacityKg;
    private final Deque<G> items;
    private double weightKg;

    /**
     * @param owner      the owner of the basket
     * @param capacityKg the maximum total weight of the garments in the basket, in kilograms
     * @throws IllegalArgumentException if the owner is null or blank, or the capacity is not positive
     */
    public LaundryBasket(String owner, double capacityKg) {
        if (owner == null) {
            throw new IllegalArgumentException("owner must not be null");
        }

        if (owner.isBlank()) {
            throw new IllegalArgumentException("owner must not be blank");
        }

        if (capacityKg <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }

        this.owner = owner;
        this.capacityKg = capacityKg;
        weightKg = 0;
        this.items = new ArrayDeque<>();
    }

    /**
     * @return the owner of the basket
     */
    public String getOwner() {
        return owner;
    }

    /**
     * @return the capacity of the basket in kilograms
     */
    public double getCapacityKg() {
        return capacityKg;
    }

    /**
     * @return the total weight of the garments currently in the basket, in kilograms
     */
    public double getWeightKg() {
        return weightKg;
    }

    /**
     * @return the number of garments currently in the basket
     */
    public int size() {
        return items.size();
    }

    /**
     * Puts a garment on top of the basket.
     *
     * @param garment the garment to put in
     * @throws IllegalArgumentException  if the garment is null
     * @throws BasketOverloadedException if the total weight would exceed the capacity of the basket
     */
    public void add(G garment) throws BasketOverloadedException {
        if (garment == null) {
            throw new IllegalArgumentException("garment must not be null");
        }

        if (weightKg + garment.getWeightKg() > capacityKg) {
            throw new BasketOverloadedException();
        }

        items.push(garment);
        weightKg += garment.getWeightKg();
    }

    /**
     * Puts all given garments on top of the basket in the iteration order of the collection.
     * Either all garments are put in, or none of them.
     *
     * @param garments the garments to put in
     * @throws IllegalArgumentException  if the collection is null or contains null
     * @throws BasketOverloadedException if the total weight would exceed the capacity of the basket
     */
    public void addAll(Collection<? extends G> garments) throws BasketOverloadedException {
        if (garments == null) {
            throw new IllegalArgumentException("garments must not be null");
        }

        List<G> garmentsToAdd = new ArrayList<>(garments.size());
        double garmentsWeightKg = 0;
        for (G garment : garments) {
            if (garment == null) {
                throw new IllegalArgumentException("garments cannot contain null");
            }
            garmentsToAdd.add(garment);
            garmentsWeightKg += garment.getWeightKg();
        }

        if (weightKg + garmentsWeightKg > capacityKg) {
            throw new BasketOverloadedException();
        }

        for (G garment : garmentsToAdd) {
            items.push(garment);
        }
        weightKg += garmentsWeightKg;
    }

    /**
     * Moves all garments from this basket on top of the other one, preserving their stack order
     * (this basket's top becomes the other basket's top). After a move, this basket is empty.
     * Either all garments are moved, or none of them.
     *
     * @param other the basket to move the garments to
     * @return the number of moved garments
     * @throws IllegalArgumentException  if other is null or is the same object as this basket
     * @throws BasketOverloadedException if the total weight would exceed the capacity of the other basket
     */
    public int moveAllTo(LaundryBasket<? super G> other) throws BasketOverloadedException {
        if (other == null) {
            throw new IllegalArgumentException("other must not be null");
        }

        if (other == this) {
            throw new IllegalArgumentException("other and this must not be the same");
        }

        if (other.getWeightKg() + getWeightKg() > other.getCapacityKg()) {
            throw new BasketOverloadedException();
        }

        List<G> topToBottom = new ArrayList<>(items.size());
        while (!items.isEmpty()) {
            topToBottom.add(items.pop());
        }

        int movedGarments = topToBottom.size();
        for (int i = topToBottom.size() - 1; i >= 0; --i) {
            other.add(topToBottom.get(i));
        }
        weightKg = 0;

        return movedGarments;
    }

    /**
     * Takes out and returns the garment on top of the basket.
     *
     * @return the garment on top of the basket
     * @throws EmptyBasketException if the basket is empty
     */
    public G takeTop() throws EmptyBasketException {
        if (items.isEmpty()) {
            throw new EmptyBasketException();
        }

        G garment = items.pop();
        weightKg -= garment.getWeightKg();

        return garment;
    }

    /**
     * @return an iterator over the garments in the basket in LIFO order (from top to bottom)
     */
    @Override
    public Iterator<G> iterator() {
        return items.iterator();
    }
}