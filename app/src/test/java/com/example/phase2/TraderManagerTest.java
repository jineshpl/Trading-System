package com.example.phase2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.phase2.users.Trader;
import com.example.phase2.users.TraderManager;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;

public class TraderManagerTest {
    private TraderManager traders;

    @Before
    public void setUp() {
        // weekly limit 2, at most 1 incomplete trade, must lend at least 1 more than borrowed
        traders = new TraderManager(new HashMap<String, Trader>(), 2, 1, 1);
        traders.newTrader("arjun", "pass1234");
        traders.newTrader("sam", "secret99");
    }

    @Test
    public void loginChecksUsernameAndPassword() {
        assertTrue(traders.login("arjun", "pass1234"));
        assertFalse(traders.login("arjun", "secret99"));
        assertFalse(traders.login("nobody", "pass1234"));
    }

    @Test
    public void changingPasswordReplacesTheOldOne() {
        traders.changePassword("arjun", "newpass1");
        assertTrue(traders.login("arjun", "newpass1"));
        assertFalse(traders.login("arjun", "pass1234"));
    }

    @Test
    public void freezeAndUnfreezeAreIdempotent() {
        traders.flagUser("sam");
        assertEquals(Collections.singletonList("sam"), traders.getListOfFlagged());
        assertTrue(traders.freezeAccount("sam"));
        assertFalse(traders.freezeAccount("sam"));
        assertTrue(traders.getIsFrozen("sam"));
        assertTrue(traders.getListOfFlagged().isEmpty());

        traders.setRequestToUnfreeze("sam", true);
        assertEquals(Collections.singletonList("sam"), traders.getAllRequestsToUnfreeze());
        assertTrue(traders.unfreezeAccount("sam"));
        assertFalse(traders.unfreezeAccount("sam"));
        assertTrue(traders.getAllRequestsToUnfreeze().isEmpty());
    }

    @Test
    public void weeklyTradeLimitCountsOnlyTheSameWeek() {
        LocalDate monday = LocalDate.of(2026, 3, 2);
        traders.addNewTrade("arjun", 1, monday);
        assertFalse(traders.exceedWeeklyLimit("arjun", monday.plusDays(1)));
        traders.addNewTrade("arjun", 2, monday.plusDays(2));
        assertTrue(traders.exceedWeeklyLimit("arjun", monday.plusDays(3)));
        assertFalse(traders.exceedWeeklyLimit("arjun", monday.plusWeeks(2)));
    }

    @Test
    public void incompleteTradeLimit() {
        traders.increaseNumbIncomplete("arjun");
        assertFalse(traders.exceedMaxIncomplete("arjun"));
        traders.increaseNumbIncomplete("arjun");
        assertTrue(traders.exceedMaxIncomplete("arjun"));
        traders.decreaseNumIncomplete("arjun");
        assertFalse(traders.exceedMaxIncomplete("arjun"));
    }

    @Test
    public void tradersMustLendBeforeBorrowingMore() {
        assertFalse("no trades yet, so no requirement", traders.needMoreLend("arjun"));
        traders.addNewTrade("arjun", 1, LocalDate.now());
        traders.increaseNumBorrowed("arjun");
        assertTrue(traders.needMoreLend("arjun"));
        traders.increaseNumLent("arjun");
        traders.increaseNumLent("arjun");
        assertFalse(traders.needMoreLend("arjun"));
    }

    @Test
    public void wishlist() {
        traders.addToWishlist("sam", 7);
        traders.addToWishlist("sam", 9);
        traders.removeFromWishlist("sam", 7);
        assertEquals(Collections.singletonList(9), traders.getWishlistIds("sam"));
    }
}
