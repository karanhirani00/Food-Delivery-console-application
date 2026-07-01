package com.fooddeliveryapp;

import com.fooddeliveryapp.service.OrderQueueManager;
import com.fooddeliveryapp.storage.FileStorage;
import com.fooddeliveryapp.ui.ConsoleUI;

public class App {

    public static void main(String[] args) {

        FileStorage.loadData();
        OrderQueueManager.getInstance().startProcessing();

        Thread autoSaveThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(3000);
                    FileStorage.saveData();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        autoSaveThread.setDaemon(true);
        autoSaveThread.start();
        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.start();



    }
}