package com.fooddeliveryapp.ui;

import com.fooddeliveryapp.controller.AdminController;
import com.fooddeliveryapp.controller.AuthController;
import com.fooddeliveryapp.controller.CustomerController;
import com.fooddeliveryapp.controller.DeliveryAgentController;
import com.fooddeliveryapp.service.AuthService;
import com.fooddeliveryapp.service.IDeliveryAgentService;
import com.fooddeliveryapp.service.impl.AdminServiceImpl;
import com.fooddeliveryapp.service.impl.CustomerServiceImpl;
import com.fooddeliveryapp.service.impl.DeliveryAgentServiceImpl;
import com.fooddeliveryapp.storage.FileStorage;
import com.fooddeliveryapp.utility.InputUtil;

import java.util.Scanner;

public class ConsoleUI {

    private final Scanner sc = new Scanner(System.in);



    private final AuthService authService = new AuthService();
    private final AdminServiceImpl adminService = new AdminServiceImpl();
    private final CustomerServiceImpl customerService = new CustomerServiceImpl();
    private final AuthController authController = new AuthController(authService);
    private final AdminController adminController = new AdminController(authService, adminService);
    private final CustomerController customerController = new CustomerController(customerService);
    private final IDeliveryAgentService deliveryAgentService = new DeliveryAgentServiceImpl();
    private final DeliveryAgentController deliveryAgentController = new DeliveryAgentController(authService, deliveryAgentService);


    private final AdminUI adminUI;
    private final CustomerUI customerUI;
    private final  DeliveryAgentUI deliveryAgentUI;



    public ConsoleUI() {

        adminUI = new AdminUI(adminController);

        customerUI = new CustomerUI(authController, customerController);

        deliveryAgentUI = new DeliveryAgentUI(deliveryAgentController);


    }

    public void start() {

        while (true) {

            System.out.println();

            System.out.println("=================================");
            System.out.println("      FOOD DELIVERY SYSTEM");
            System.out.println("=================================");
            System.out.println("1. Admin");
            System.out.println("2. Customer");
            System.out.println("3. Delivery Agent");
            System.out.println("0. Exit");
            System.out.print("Select : ");


            int choice = InputUtil.getIntInput(sc);

            switch (choice) {

                case 1:

                    adminUI.menu();

                    break;

                case 2:

                    customerUI.menu();

                    break;

                case 3:

                   deliveryAgentUI.menu();

                    break;

                case 0:

                    System.out.println("Thank You...");

                    System.exit(0);
                    return;

                default:

                    System.exit(0);

                    System.out.println("Invalid Choice");

            }

        }

    }

}