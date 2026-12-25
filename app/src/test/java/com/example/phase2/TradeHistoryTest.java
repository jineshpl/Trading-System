package com.example.phase2;

import static org.junit.Assert.assertEquals;

import com.example.phase2.trades.TradeHistory;
import com.example.phase2.trades.TradeManager;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class TradeHistoryTest {
    private TradeManager trades;
    private List<Integer> mine;

    @Before
    public void setUp() {
        trades = new TradeManager(new HashMap<>());
        mine = new ArrayList<>();
    }

    /** A completed trade between "me" and the partner. Its item has the trade's own id. */
    private int completed(String partner, boolean iStarted) {
        int id = trades.createTrade(iStarted ? "me" : partner, iStarted ? partner : "me",
                "ONEWAY", true, Collections.singletonList(mine.size()));
        trades.setTradeCompleted(id);
        mine.add(id);
        return id;
    }

    private TradeHistory history() {
        return new TradeHistory(trades, "me", mine);
    }

    @Test
    public void topPartnersAreTheOnesTradedWithMost() {
        completed("zoe", true);
        completed("arjun", true);
        completed("arjun", false);
        completed("sam", true);
        completed("arjun", true);
        completed("sam", false);
        completed("bea", true);
        assertEquals(Arrays.asList("arjun", "sam", "bea"), history().getTopPartners(3));
        assertEquals(3, history().countTradesWith("arjun"));
        assertEquals(0, history().countTradesWith("nobody"));
        assertEquals(4, history().getTopPartners(10).size());
    }

    @Test
    public void unfinishedTradesDoNotCount() {
        mine.add(trades.createTrade("me", "arjun", "TWOWAY", true, Arrays.asList(7, 8)));
        assertEquals(Collections.emptyList(), history().getTopPartners(3));
        assertEquals(Collections.emptyList(), history().getTradedItems());
        completed("sam", true);
        assertEquals(Collections.singletonList("sam"), history().getTopPartners(3));
    }

    @Test
    public void tradedItemsAreNewestFirstWhateverOrderTheTradesComeIn() {
        for (int i = 0; i < 4; i++) completed("sam", true);
        List<Integer> before = Arrays.asList(mine.get(2), mine.get(0), mine.get(3), mine.get(1));
        mine = new ArrayList<>(before);
        assertEquals(Arrays.asList(3, 2, 1, 0), history().getTradedItems());
        assertEquals("the caller's list is left alone", before, mine);
    }

    @Test
    public void aNewTraderHasNoHistory() {
        assertEquals(Collections.emptyList(), history().getTopPartners(3));
        assertEquals(Collections.emptyList(), history().getTradedItems());
    }
}
