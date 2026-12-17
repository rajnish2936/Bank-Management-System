package com.vbank;

import com.vbank.Models.Account;
import com.vbank.Models.Client;
import com.vbank.Models.Transaction;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** All SQL used by VBank. */
public final class BankDao {

    private static final String CLIENT_QUERY = """
            SELECT c.id, c.first_name, c.last_name, c.payee_address, c.created_on,
                   ch.account_number, ch.balance, ch.limit_value, ch.created_on,
                   sv.account_number, sv.balance, sv.limit_value, sv.created_on
            FROM clients c
            LEFT JOIN accounts ch ON ch.client_id = c.id AND ch.type = 'CURRENT'
            LEFT JOIN accounts sv ON sv.client_id = c.id AND sv.type = 'SAVINGS'
            """;

    private BankDao() {
    }

    private interface Work<T> {

        T run(Connection con) throws SQLException;
    }

    /** Runs the work as one database transaction: everything is saved, or nothing is. */
    private static <T> T inTransaction(Work<T> work) {
        try (Connection con = Database.connect()) {
            con.setAutoCommit(false);
            try {
                T result = work.run(con);
                con.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new BankException("Database error. Is MySQL running in XAMPP?\n" + e.getMessage(), e);
        }
    }

    private static PreparedStatement prepare(Connection con, String sql, Object... values) throws SQLException {
        PreparedStatement statement = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }

    private static int update(Connection con, String sql, Object... values) throws SQLException {
        try (PreparedStatement st = prepare(con, sql, values)) {
            return st.executeUpdate();
        }
    }

    private static boolean exists(Connection con, String sql, Object... values) throws SQLException {
        try (PreparedStatement st = prepare(con, sql, values); ResultSet rs = st.executeQuery()) {
            return rs.next();
        }
    }

    // ---------- login ----------

    public static boolean adminLogin(String username, String password) {
        return inTransaction(con -> {
            try (PreparedStatement st = prepare(con, "SELECT password_hash FROM admins WHERE username = ?", username);
                    ResultSet rs = st.executeQuery()) {
                boolean ok = rs.next() && Passwords.matches(password, rs.getString(1));
                if (ok) {
                    update(con, "UPDATE admins SET password = ? WHERE username = ?", password, username);
                }
                return ok;
            }
        });
    }

    public static boolean adminExists() {
        return inTransaction(con -> exists(con, "SELECT 1 FROM admins LIMIT 1"));
    }

    /** Works only once: nothing is added if an admin is already registered. */
    public static void registerAdmin(String username, String password) {
        inTransaction(con -> {
            int rows = update(con, "INSERT INTO admins (username, password, password_hash) "
                    + "SELECT ?, ?, ? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM admins)",
                    username, password, Passwords.hash(password));
            if (rows == 0) {
                throw new BankException("An admin is already registered.");
            }
            return null;
        });
    }

    /** Changes the admin's username and password after checking the current password. */
    public static void updateAdmin(String username, String currentPassword,
            String newUsername, String newPassword) {
        inTransaction(con -> {
            try (PreparedStatement st = prepare(con, "SELECT password_hash FROM admins WHERE username = ?", username);
                    ResultSet rs = st.executeQuery()) {
                if (!rs.next() || !Passwords.matches(currentPassword, rs.getString(1))) {
                    throw new BankException("Current password is wrong.");
                }
            }
            return update(con, "UPDATE admins SET username = ?, password = ?, password_hash = ? WHERE username = ?",
                    newUsername, newPassword, Passwords.hash(newPassword), username);
        });
    }

    /** Returns the client id, or 0 when the address or password is wrong. */
    public static int clientLogin(String payeeAddress, String password) {
        return inTransaction(con -> {
            try (PreparedStatement st = prepare(con,
                    "SELECT id, password_hash FROM clients WHERE payee_address = ?", payeeAddress);
                    ResultSet rs = st.executeQuery()) {
                if (!rs.next() || !Passwords.matches(password, rs.getString(2))) {
                    return 0;
                }
                update(con, "UPDATE clients SET password = ? WHERE id = ?", password, rs.getInt(1));
                return rs.getInt(1);
            }
        });
    }

    public static void changePassword(int clientId, String oldPassword, String newPassword) {
        inTransaction(con -> {
            try (PreparedStatement st = prepare(con, "SELECT password_hash FROM clients WHERE id = ?", clientId);
                    ResultSet rs = st.executeQuery()) {
                if (!rs.next() || !Passwords.matches(oldPassword, rs.getString(1))) {
                    throw new BankException("Current password is wrong.");
                }
            }
            return update(con, "UPDATE clients SET password = ?, password_hash = ? WHERE id = ?",
                    newPassword, Passwords.hash(newPassword), clientId);
        });
    }

    // ---------- clients ----------

    public static List<Client> clients() {
        return queryClients(CLIENT_QUERY + " ORDER BY c.id");
    }

    public static Client client(int id) {
        List<Client> found = queryClients(CLIENT_QUERY + " WHERE c.id = ?", id);
        if (found.isEmpty()) {
            throw new BankException("Client not found.");
        }
        return found.get(0);
    }

    /** Returns null when no client has this payee address. */
    public static Client findClient(String payeeAddress) {
        List<Client> found = queryClients(CLIENT_QUERY + " WHERE c.payee_address = ?", payeeAddress);
        return found.isEmpty() ? null : found.get(0);
    }

    private static List<Client> queryClients(String sql, Object... values) {
        return inTransaction(con -> {
            List<Client> list = new ArrayList<>();
            try (PreparedStatement st = prepare(con, sql, values); ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new Client(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getDate(5).toLocalDate(), account(rs, 6), account(rs, 10)));
                }
            }
            return list;
        });
    }

    private static Account account(ResultSet rs, int column) throws SQLException {
        String number = rs.getString(column);
        return number == null ? null : new Account(number, rs.getBigDecimal(column + 1),
                rs.getBigDecimal(column + 2), rs.getDate(column + 3).toLocalDate());
    }

    /** Builds an address like @jPeters8 that has never been used before. */
    public static String newPayeeAddress(String firstName, String lastName) {
        return inTransaction(con -> {
            String base = "@" + Character.toLowerCase(firstName.charAt(0)) + lastName.replaceAll("\\s", "");
            int number;
            try (PreparedStatement st = prepare(con, "SELECT COALESCE(MAX(id), 0) + 1 FROM clients");
                    ResultSet rs = st.executeQuery()) {
                rs.next();
                number = rs.getInt(1);
            }
            while (exists(con, "SELECT 1 FROM clients WHERE payee_address = ?", base + number)
                    || exists(con, "SELECT 1 FROM transactions WHERE sender = ? OR receiver = ?",
                            base + number, base + number)) {
                number++;
            }
            return base + number;
        });
    }

    /** A null balance means that account is not created. */
    public static void createClient(String firstName, String lastName, String password,
            String payeeAddress, BigDecimal checking, BigDecimal savings, Photos.Photo photo) {
        inTransaction(con -> {
            if (exists(con, "SELECT 1 FROM clients WHERE payee_address = ?", payeeAddress)) {
                throw new BankException("That payee address is taken. Tick the box again.");
            }
            int clientId;
            try (PreparedStatement st = prepare(con,
                    "INSERT INTO clients (first_name, last_name, payee_address, password, password_hash, created_on, photo, photo_original, photo_type) VALUES (?,?,?,?,?,?,?,?,?)",
                    firstName, lastName, payeeAddress, password, Passwords.hash(password), LocalDate.now(),
                    photo == null ? null : photo.small(), photo == null ? null : photo.original(),
                    photo == null ? null : photo.type())) {
                st.executeUpdate();
                try (ResultSet keys = st.getGeneratedKeys()) {
                    keys.next();
                    clientId = keys.getInt(1);
                }
            }
            if (checking != null) {
                createAccount(con, clientId, "CURRENT", checking, 10);
            }
            if (savings != null) {
                createAccount(con, clientId, "SAVINGS", savings, 2000);
            }
            return null;
        });
    }

    private static void createAccount(Connection con, int clientId, String type, BigDecimal balance, int limit)
            throws SQLException {
        SecureRandom random = new SecureRandom();
        String number;
        do {
            number = "3201 " + (1000 + random.nextInt(9000));
        } while (exists(con, "SELECT 1 FROM accounts WHERE account_number = ?", number));
        update(con, "INSERT INTO accounts (client_id, type, account_number, balance, limit_value, created_on) VALUES (?,?,?,?,?,?)",
                clientId, type, number, balance, limit, LocalDate.now());
    }

    /** Returns null when the client has no photo. */
    public static byte[] photo(int clientId) {
        return inTransaction(con -> {
            try (PreparedStatement st = prepare(con, "SELECT photo FROM clients WHERE id = ?", clientId);
                    ResultSet rs = st.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        });
    }

    public static void savePhoto(int clientId, Photos.Photo photo) {
        inTransaction(con -> update(con,
                "UPDATE clients SET photo = ?, photo_original = ?, photo_type = ? WHERE id = ?",
                photo.small(), photo.original(), photo.type(), clientId));
    }

    /** The file to download, or null when the client has no photo. */
    public static Photos.Photo originalPhoto(int clientId) {
        return inTransaction(con -> {
            try (PreparedStatement st = prepare(con,
                    "SELECT photo, photo_original, photo_type FROM clients WHERE id = ?", clientId);
                    ResultSet rs = st.executeQuery()) {
                if (!rs.next() || rs.getBytes(1) == null) {
                    return null;
                }
                byte[] small = rs.getBytes(1);
                byte[] original = rs.getBytes(2);
                // Photos added before this change only have the small JPG copy.
                return original == null ? new Photos.Photo(small, small, "jpg")
                        : new Photos.Photo(small, original, rs.getString(3));
            }
        });
    }

    public static void deleteClient(int id) {
        inTransaction(con -> update(con, "DELETE FROM clients WHERE id = ?", id));
    }

    // ---------- money ----------

    /** Takes money from an account only if the balance is large enough. */
    private static void withdraw(Connection con, int clientId, String type, BigDecimal amount) throws SQLException {
        int rows = update(con, "UPDATE accounts SET balance = balance - ? WHERE client_id = ? AND type = ? AND balance >= ?",
                amount, clientId, type, amount);
        if (rows == 0) {
            throw new BankException("Not enough balance in your " + type.toLowerCase() + " account.");
        }
    }

    private static void add(Connection con, int clientId, String type, BigDecimal amount) throws SQLException {
        int rows = update(con, "UPDATE accounts SET balance = balance + ? WHERE client_id = ? AND type = ?",
                amount, clientId, type);
        if (rows == 0) {
            throw new BankException("There is no " + type.toLowerCase() + " account.");
        }
    }

    private static void record(Connection con, String sender, String receiver, BigDecimal amount, String message)
            throws SQLException {
        update(con, "INSERT INTO transactions (sender, receiver, amount, sent_on, message) VALUES (?,?,?,?,?)",
                sender, receiver, amount, LocalDate.now(), message);
    }

    /** Sends money from the sender's current account to the receiver's current (or savings) account. */
    public static void sendMoney(int senderId, String receiverAddress, BigDecimal amount, String message) {
        inTransaction(con -> {
            Client sender = client(senderId);
            Client receiver = findClient(receiverAddress);
            if (receiver == null) {
                throw new BankException("No client has that payee address.");
            }
            if (receiver.id() == sender.id()) {
                throw new BankException("You cannot send money to yourself.");
            }
            if (sender.checking() == null) {
                throw new BankException("You need a current account to send money.");
            }
            // Lock the sender's account so two sends cannot both pass the daily limit.
            exists(con, "SELECT 1 FROM accounts WHERE client_id = ? AND type = 'CURRENT' FOR UPDATE", senderId);
            try (PreparedStatement st = prepare(con,
                    "SELECT COUNT(*) FROM transactions WHERE sender = ? AND sent_on = ?",
                    sender.payeeAddress(), LocalDate.now()); ResultSet rs = st.executeQuery()) {
                rs.next();
                if (rs.getInt(1) >= sender.checking().limit().intValue()) {
                    throw new BankException("Daily transaction limit reached.");
                }
            }
            withdraw(con, sender.id(), "CURRENT", amount);
            add(con, receiver.id(), receiver.checking() != null ? "CURRENT" : "SAVINGS", amount);
            record(con, sender.payeeAddress(), receiver.payeeAddress(), amount, message);
            return null;
        });
    }

    /** Moves money between the client's own two accounts. */
    public static void moveFunds(int clientId, boolean toSavings, BigDecimal amount) {
        inTransaction(con -> {
            Client client = client(clientId);
            if (client.checking() == null || client.savings() == null) {
                throw new BankException("You need both accounts to move funds.");
            }
            if (!toSavings && amount.compareTo(client.savings().limit()) > 0) {
                throw new BankException("Withdrawal limit is ₹" + Money.format(client.savings().limit()));
            }
            withdraw(con, clientId, toSavings ? "CURRENT" : "SAVINGS", amount);
            add(con, clientId, toSavings ? "SAVINGS" : "CURRENT", amount);
            return null;
        });
    }

    /** Admin deposit: goes to savings, or to current if there is no savings account. */
    public static void deposit(int clientId, BigDecimal amount) {
        inTransaction(con -> {
            Client client = client(clientId);
            add(con, clientId, client.savings() != null ? "SAVINGS" : "CURRENT", amount);
            record(con, "VBank", client.payeeAddress(), amount, "Cash deposit at VBank");
            return null;
        });
    }

    /** Newest first. */
    public static List<Transaction> transactions(String payeeAddress, int maximum) {
        return inTransaction(con -> {
            List<Transaction> list = new ArrayList<>();
            try (PreparedStatement st = prepare(con,
                    "SELECT sender, receiver, amount, sent_on, message FROM transactions "
                    + "WHERE sender = ? OR receiver = ? ORDER BY sent_on DESC, id DESC LIMIT ?",
                    payeeAddress, payeeAddress, maximum); ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getString(1), rs.getString(2), rs.getBigDecimal(3),
                            rs.getDate(4).toLocalDate(), rs.getString(5)));
                }
            }
            return list;
        });
    }

    /** Returns {income, expenses}. */
    public static BigDecimal[] summary(String payeeAddress) {
        return inTransaction(con -> {
            try (PreparedStatement st = prepare(con,
                    "SELECT COALESCE(SUM(CASE WHEN receiver = ? THEN amount END), 0), "
                    + "COALESCE(SUM(CASE WHEN sender = ? THEN amount END), 0) FROM transactions",
                    payeeAddress, payeeAddress); ResultSet rs = st.executeQuery()) {
                rs.next();
                return new BigDecimal[]{rs.getBigDecimal(1), rs.getBigDecimal(2)};
            }
        });
    }

    public static void saveReport(int clientId, String message) {
        inTransaction(con -> update(con, "INSERT INTO reports (client_id, message, created_on) VALUES (?,?,?)",
                clientId, message, LocalDate.now()));
    }
}