package com.example.phase2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.phase2.items.ItemManager;
import com.example.phase2.items.ItemStatus;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class ItemManagerTest {
    private ItemManager items;
    private int bike, guitar, textbook, pending;

    @Before
    public void setUp() {
        items = new ItemManager(new HashMap<>());
        bike = add("Mountain bike", "arjun", "Sports", "21-speed hardtail for trails", 8);
        guitar = add("Acoustic guitar", "sam", "Music", "Full-size, soft case included", 7);
        textbook = add("Calculus textbook", "sam", "Books", "Stewart 8th edition", 6);
        pending = items.addItem("Skateboard", "arjun");
        items.changeStatusToRequested(pending);
    }

    private int add(String name, String owner, String category, String description, int quality) {
        int id = items.addItem(name, owner);
        items.addItemDetails(id, category, description, quality);
        items.changeStatusToAvailable(id);
        return id;
    }

    @Test
    public void browsingShowsOtherTradersApprovedItemsOnly() {
        List<Integer> forArjun = items.getAllApprovedItemsIDs("arjun");
        assertEquals(Arrays.asList(guitar, textbook), forArjun);
        assertEquals(Collections.singletonList(bike), items.getApprovedItemsIDs("arjun"));
    }

    @Test
    public void searchMatchesNameCategoryAndDescriptionIgnoringCase() {
        List<Integer> all = Arrays.asList(bike, guitar, textbook);
        assertEquals(Collections.singletonList(guitar), items.searchItems(all, "GUITAR"));
        assertEquals(Collections.singletonList(textbook), items.searchItems(all, "books"));
        assertEquals(Collections.singletonList(bike), items.searchItems(all, "trails"));
        assertEquals(Collections.singletonList(guitar), items.searchItems(all, "  soft   case "));
    }

    @Test
    public void searchNeedsEveryWordAndKeepsOrder() {
        List<Integer> all = Arrays.asList(textbook, bike, guitar);
        assertEquals(all, items.searchItems(all, ""));
        assertEquals(all, items.searchItems(all, null));
        assertEquals(Collections.emptyList(), items.searchItems(all, "guitar trails"));
        assertEquals(Collections.singletonList(bike), items.searchItems(all, "hardtail 21-speed"));
    }

    @Test
    public void summaryShowsNameCategoryAndQuality() {
        assertEquals("Mountain bike · Sports · quality 8/10", items.getItemSummary(bike));
        assertEquals("Skateboard", items.getItemSummary(pending));
    }

    @Test
    public void approvalQueueAndApproving() {
        assertEquals(Collections.singletonList(pending), items.getItemsNeedingApproval());
        items.approveItem(pending, true);
        assertEquals(ItemStatus.AVAILABLE, items.getItemStatus(pending));
        assertTrue(items.getItemsNeedingApproval().isEmpty());
    }

    @Test
    public void freezingAnOwnerHidesTheirItemsUntilUnfrozen() {
        items.setStatusForFrozenUser("sam");
        assertEquals(ItemStatus.FROZEN, items.getItemStatus(guitar));
        assertEquals(Collections.singletonList(bike), items.getAllApprovedItemsIDs("someone"));
        items.setStatusForRegularUser("sam");
        assertEquals(ItemStatus.AVAILABLE, items.getItemStatus(guitar));
    }
}
