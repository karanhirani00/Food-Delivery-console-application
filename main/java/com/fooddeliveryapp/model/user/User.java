package com.fooddeliveryapp.model.user;
import com.fooddeliveryapp.enums.Role;

import java.io.Serializable;

abstract  public  class User implements Serializable {
    private static final long serialVersionUID = 1L;

        private int id;
        private String name;
        private String email;
        private String phone;
        private String password;
        public   static int counter = 0;
        private Role role;

        public User()
        {

        }
        public User(String name, String email, String phone, String password,Role role) {
            this.id = ++counter;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.password = password;
            this.role = role;
        }

        public int getId() {
            return id;
        }


        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getCounter() {
            return counter;
        }


        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }


    }
