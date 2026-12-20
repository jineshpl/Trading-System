package com.example.phase2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.phase2.trades.Trade;
import com.example.phase2.trades.TradeManager;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class TradeManagerTest {

    @Test
    public void createsTradesWithIncrementingIdsAndTracksCompletion() {
        TradeManager trades = new TradeManager(new HashMap<Integer, Trade>());
        int first = trades.createTrade("arjun", "sam", "ONEWAY", true, Collections.singletonList(4));
        int second = trades.createTrade("sam", "arjun", "TWOWAY", false, Arrays.asList(5, 6));
        assertEquals(first + 1, second);
        assertEquals("TWOWAY", trades.getTradeType(second));
        assertEquals(Arrays.asList(5, 6), trades.getItems(second));
        assertTrue(trades.isTradePermanent(first));
        assertEquals("arjun", trades.getOtherTrader(second, "sam"));

        assertEquals(Arrays.asList(first, second), trades.getIncompleteTrades(Arrays.asList(first, second)));
        assertEquals("One-way trade with sam · permanent · 1 item", trades.describeTrade(first, "arjun"));
        assertEquals("Two-way trade with sam · temporary · 2 items", trades.describeTrade(second, "arjun"));
        trades.setTradeCompleted(first);
        assertEquals(Collections.singletonList(second), trades.getIncompleteTrades(Arrays.asList(first, second)));
    }
}
