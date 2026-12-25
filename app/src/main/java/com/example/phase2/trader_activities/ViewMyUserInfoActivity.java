package com.example.phase2.trader_activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.phase2.R;
import com.example.phase2.items.ItemManager;
import com.example.phase2.trades.TradeHistory;
import com.example.phase2.trades.TradeManager;
import com.example.phase2.highabstract.BundleActivity;
import com.example.phase2.highabstract.ClickableList;
import com.example.phase2.users.TraderManager;

import java.util.ArrayList;
import java.util.List;

public class ViewMyUserInfoActivity extends BundleActivity implements ClickableList {

    private TradeManager tradeManager;
    private TradeHistory history;
    private TraderManager traderManager;
    private String currentTrader;
    private ItemManager itemManager;


    /**
     * the start up method for the ViewMyUserInfo activity to run
     * gets all the needed variable from the bundle a =nd update the display
     * @param savedInstance the bundle inputted to initialize the activity
     */
    @Override
    protected void onCreate(Bundle savedInstance){
        super.onCreate(savedInstance);
        itemManager = (ItemManager) getUseCase(ITEMKEY);
        traderManager = (TraderManager) getUseCase(TRADERKEY);
        tradeManager = (TradeManager) getUseCase(TRADEKEY);
        currentTrader = getUsername();
        setContentView(R.layout.activity_view_my_user_info);

        changeText((TextView) findViewById(R.id.textView7), "Username: "+currentTrader);
        String temp = traderManager.getHomeCity(currentTrader);
        if(!(temp == null)){
        changeText((TextView) findViewById(R.id.textView8), "Homecity: "+traderManager.getHomeCity(currentTrader));}
        else {
            changeText((TextView) findViewById(R.id.textView8), "Homecity: None");
        }

        if(traderManager.getIsFrozen(currentTrader)){
        changeText((TextView) findViewById(R.id.textView6), "Status: Frozen");
        }else if(traderManager.isInactive(currentTrader)){
            changeText((TextView) findViewById(R.id.textView6), "Status: Inactive");
        }
        else{
            changeText((TextView) findViewById(R.id.textView6), "Status: Trading Available");
        }
        history = new TradeHistory(tradeManager, currentTrader, traderManager.getTrades(currentTrader));
        showTopPartners();
        viewList();
    }

    private void showTopPartners(){
        int[] rows = {R.id.textView13, R.id.textView11, R.id.textView12}; // top to bottom
        List<String> partners = history.getTopPartners(rows.length);
        if (partners.isEmpty()) {
            changeText((TextView) findViewById(rows[0]), getString(R.string.noTradingPartners));
        }
        for (int i = 0; i < partners.size(); i++) {
            int count = history.countTradesWith(partners.get(i));
            changeText((TextView) findViewById(rows[i]), getResources().getQuantityString(
                    R.plurals.tradingPartner, count, partners.get(i), count));
        }
    }

    /**
     * the method needed to run the ListView in ViewMyUserInfo activity
     */
    public void viewList(){
        final List<String> recentItems = new ArrayList<>();
        for (Integer id : history.getTradedItems()) {
            recentItems.add(itemManager.getItemName(id));
        }
        ListView listView = findViewById(R.id.recent_trades);
        ArrayAdapter<String> allTradesAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, recentItems);
        listView.setAdapter(allTradesAdapter);
    }

    private void changeText(TextView textView, String message){
            textView.setText(message);
    }
}
