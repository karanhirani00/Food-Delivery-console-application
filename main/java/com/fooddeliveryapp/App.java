package com.fooddeliveryapp;

import com.fooddeliveryapp.service.OrderQueueManager;
import com.fooddeliveryapp.ui.ConsoleUI;

public class App {

    public static void main(String[] args) {

        OrderQueueManager.getInstance().requeuePendingOrders();
        OrderQueueManager.getInstance().startProcessing();

        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.start();

    }
}
