package service;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static Map<String, User> userDatabase = new HashMap<>();
    private static String currentUser = null;

    static {
        userDatabase.put("ivan@gmail.com", new User("ivan@gmail.com", "pass1234", "Иван"));
        userDatabase.put("kirill@gmail.com", new User("kirill@gmail.com", "pass4567", "Кирилл"));
    }

    public static boolean register(String email, String password, String name) {
        if (userDatabase.containsKey(email)) {
            return false;
        }
        userDatabase.put(email, new User(email, password, name));
        return true;
    }

    public static boolean login(String email, String password) {
        User user = userDatabase.get(email);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = email;
            return true;
        }
        return false;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isUserLoggedIn() {
        return currentUser != null;
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static boolean userExists(String email) {
        return userDatabase.containsKey(email);
    }

    static class User {
        private String email;
        private String password;
        private String name;

        public User(String email, String password, String name) {
            this.email = email;
            this.password = password;
            this.name = name;
        }

        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getName() { return name; }
    }
}