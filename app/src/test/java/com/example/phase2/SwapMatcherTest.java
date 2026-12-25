package com.example.phase2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.phase2.items.ItemManager;
import com.example.phase2.trades.SwapMatcher;
import com.example.phase2.users.TraderManager;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class SwapMatcherTest {
    private ItemManager items;
    private TraderManager traders;
    private int lamp, textbook, bike, guitar, speaker;

    @Before
    public void setUp() {
        items = new ItemManager(new HashMap<>());
        traders = new TraderManager(new HashMap<>(), 100, 1, 0);
        for (String name : new String[]{"me", "arjun", "sam"}) traders.newTrader(name, "secret");
        lamp = add("Desk lamp", "me");
        textbook = add("Calculus textbook", "me");
        speaker = add("Speaker", "sam");
        guitar = add("Guitar", "arjun");
        bike = add("Bike", "arjun");
    }

    private int add(String name, String owner) {
        int id = items.addItem(name, owner);
        items.changeStatusToAvailable(id);
        return id;
    }

    private SwapMatcher matcher() {
        return new SwapMatcher(items, traders, "me");
    }

    @Test
    public void findsWhatTheOwnerWantsFromMe() {
        assertTrue(matcher().getItemsOwnerWants(bike).isEmpty());
        traders.addToWishlist("arjun", textbook);
        traders.addToWishlist("arjun", lamp);
        traders.addToWishlist("arjun", speaker); // sam's, so it doesn't count
        assertEquals(Arrays.asList(lamp, textbook), matcher().getItemsOwnerWants(bike));
        assertTrue(matcher().getItemsOwnerWants(speaker).isEmpty());
    }

    @Test
    public void mutualNeedsBothWishlists() {
        traders.addToWishlist("me", bike);
        assertFalse(matcher().isMutual(bike));
        traders.addToWishlist("arjun", lamp);
        assertTrue(matcher().isMutual(bike));
        assertFalse("not on my wishlist", matcher().isMutual(guitar));
    }

    @Test
    public void bestMatchesComeFirstAndOtherwiseKeepTheirOrder() {
        assertEquals(Arrays.asList(speaker, guitar, bike),
                matcher().bestMatchesFirst(Arrays.asList(speaker, guitar, bike)));
        traders.addToWishlist("arjun", lamp);
        assertEquals(Arrays.asList(guitar, bike, speaker),
                matcher().bestMatchesFirst(Arrays.asList(speaker, guitar, bike)));
        traders.addToWishlist("me", bike);
        assertEquals(Arrays.asList(bike, guitar, speaker),
                matcher().bestMatchesFirst(Arrays.asList(speaker, guitar, bike)));
    }

    @Test
    public void itemsICannotOfferDoNotCount() {
        traders.addToWishlist("arjun", lamp);
        items.changeStatusToUnavailable(lamp);
        assertTrue(matcher().getItemsOwnerWants(bike).isEmpty());
        items.changeStatusToRequested(lamp);
        assertTrue(matcher().getItemsOwnerWants(bike).isEmpty());
    }

    @Test
    public void myOwnItemsAndUnknownOwnersNeverMatch() {
        traders.addToWishlist("me", lamp);
        assertEquals(Collections.emptyList(), matcher().getItemsOwnerWants(textbook));
        int orphan = add("Kite", "deleted-user");
        assertEquals(Collections.emptyList(), matcher().getItemsOwnerWants(orphan));
        assertEquals(Collections.singletonList(orphan),
                matcher().bestMatchesFirst(Collections.singletonList(orphan)));
    }
}
