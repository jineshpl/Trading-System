package com.example.phase2.trades;

import com.example.phase2.items.ItemManager;
import com.example.phase2.users.TraderManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds items whose owner wants something the current trader has, using the wishlists.
 * Those are the two-way trades most likely to be agreed to.
 */
public class SwapMatcher {
    private final ItemManager itemManager;
    private final TraderManager traderManager;
    private final String username;
    private final List<Integer> myItems;

    /**
     * Constructor for SwapMatcher. It reads the trader's available items once, so make a new
     * one after items or wishlists change.
     * @param itemManager the items in the system
     * @param traderManager the traders and their wishlists
     * @param username the trader who is browsing
     */
    public SwapMatcher(ItemManager itemManager, TraderManager traderManager, String username) {
        this.itemManager = itemManager;
        this.traderManager = traderManager;
        this.username = username;
        this.myItems = itemManager.getApprovedItemsIDs(username);
    }

    /**
     * The current trader's available items that the owner of the given item has wishlisted.
     * @param itemId the id of someone else's item
     * @return the ids of the wanted items, empty if there are none
     */
    public List<Integer> getItemsOwnerWants(Integer itemId) {
        List<Integer> wanted = new ArrayList<>();
        String owner = itemManager.getOwner(itemId);
        if (owner.equals(username) || !traderManager.containTrader(owner)) return wanted;
        List<Integer> wishlist = traderManager.getWishlistIds(owner);
        for (Integer mine : myItems) {
            if (wishlist.contains(mine)) wanted.add(mine);
        }
        return wanted;
    }

    /**
     * Whether both sides want something from the other: the item is on the current trader's
     * wishlist and its owner has wishlisted one of theirs.
     * @param itemId the id of someone else's item
     * @return true iff it's a mutual match
     */
    public boolean isMutual(Integer itemId) {
        return traderManager.getWishlistIds(username).contains(itemId)
                && !getItemsOwnerWants(itemId).isEmpty();
    }

    /**
     * Sorts items so mutual matches come first, then items whose owner wants something from
     * the current trader, then everything else. Items keep their order within each group.
     * @param itemIds the items to sort
     * @return a new sorted list
     */
    public List<Integer> bestMatchesFirst(List<Integer> itemIds) {
        List<Integer> sorted = new ArrayList<>();
        List<Integer> ownerWants = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (Integer id : itemIds) {
            if (isMutual(id)) sorted.add(id);
            else if (!getItemsOwnerWants(id).isEmpty()) ownerWants.add(id);
            else others.add(id);
        }
        sorted.addAll(ownerWants);
        sorted.addAll(others);
        return sorted;
    }
}
