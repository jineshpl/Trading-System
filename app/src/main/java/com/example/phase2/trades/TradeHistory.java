package com.example.phase2.trades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What a trader's completed trades add up to: who they trade with most and what they traded
 * last.
 */
public class TradeHistory {
    private final TradeManager tradeManager;
    private final List<Integer> completed;
    private final TreeMap<String, Integer> tradesWith = new TreeMap<>();

    /**
     * Constructor for TradeHistory
     * @param tradeManager the trades in the system
     * @param username the trader whose history it is
     * @param tradeIds the ids of all of the trader's trades, in any order
     */
    public TradeHistory(TradeManager tradeManager, String username, List<Integer> tradeIds) {
        this.tradeManager = tradeManager;
        completed = new ArrayList<>(tradeIds);
        completed.removeAll(tradeManager.getIncompleteTrades(tradeIds));
        // Newest first. Trades made on the same day go by id, which counts up.
        completed.sort(Comparator.comparing((Integer id) -> tradeManager.getDateCreated(id))
                .thenComparing(Comparator.naturalOrder()).reversed());
        for (Integer id : completed) {
            tradesWith.merge(tradeManager.getOtherTrader(id, username), 1, Integer::sum);
        }
    }

    /**
     * The traders this trader has completed the most trades with.
     * @param limit the most names to return
     * @return usernames, most trades first and ties in alphabetical order
     */
    public List<String> getTopPartners(int limit) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(tradesWith.entrySet());
        entries.sort(Map.Entry.comparingByValue(Collections.reverseOrder()));
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : entries.subList(0, Math.min(limit, entries.size()))) {
            names.add(entry.getKey());
        }
        return names;
    }

    /**
     * How many trades this trader has completed with someone.
     * @param partner the other trader's username
     * @return the number of completed trades
     */
    public int countTradesWith(String partner) {
        Integer count = tradesWith.get(partner);
        return count == null ? 0 : count;
    }

    /**
     * The items in this trader's completed trades.
     * @return item ids, from the newest trade to the oldest
     */
    public List<Integer> getTradedItems() {
        List<Integer> items = new ArrayList<>();
        for (Integer id : completed) {
            items.addAll(tradeManager.getItems(id));
        }
        return items;
    }
}
