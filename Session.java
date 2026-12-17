package com.vbank;

/** Remembers which client is logged in. */
public final class Session {

    private static int clientId;

    private static String adminName;

    private Session() {
    }

    public static void login(int id) {
        clientId = id;
    }

    public static void loginAdmin(String username) {
        adminName = username;
    }

    public static String adminName() {
        return adminName;
    }

    public static Models.Client client() {
        return BankDao.client(clientId);
    }

    public static void logout() {
        clientId = 0;
        adminName = null;
        Views.show("Login");
    }
}
