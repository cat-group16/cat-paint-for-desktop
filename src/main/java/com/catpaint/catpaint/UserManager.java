package com.catpaint.catpaint;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class UserManager {

    private static final String KEY_USERS = "app_users_list";
    private static final String KEY_ACTIVE_USER = "app_active_user";
    private static final String KEY_PASS_PREFIX = "user_pass_";
    private static final String KEY_DISABLED_PREFIX = "user_disabled_";

    private static final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);

    public static boolean hasAnyUser() {
        return !getUsers().isEmpty();
    }

    public static List<String> getUsers() {
        String raw = prefs.get(KEY_USERS, "");
        List<String> users = new ArrayList<>();
        if (raw != null && !raw.trim().isEmpty()) {
            for (String u : raw.split(",")) {
                String clean = u.trim();
                if (!clean.isEmpty() && !users.contains(clean)) {
                    users.add(clean);
                }
            }
        }
        return users;
    }

    private static void saveUsers(List<String> users) {
        prefs.put(KEY_USERS, String.join(",", users));
    }

    public static boolean isUserEnabled(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        return !prefs.getBoolean(KEY_DISABLED_PREFIX + username.trim().toLowerCase(), false);
    }

    public static void setUserEnabled(String username, boolean enabled) {
        if (username == null || username.trim().isEmpty()) return;
        String clean = username.trim();
        String key = KEY_DISABLED_PREFIX + clean.toLowerCase();
        prefs.putBoolean(key, !enabled);

        if (!enabled && clean.equals(prefs.get(KEY_ACTIVE_USER, ""))) {
            prefs.remove(KEY_ACTIVE_USER);
            getActiveUser();
        } else if (enabled && prefs.get(KEY_ACTIVE_USER, "").isEmpty()) {
            prefs.put(KEY_ACTIVE_USER, clean);
        }
    }

    public static boolean hasAnyEnabledUser() {
        for (String u : getUsers()) {
            if (isUserEnabled(u)) return true;
        }
        return false;
    }

    public static String getActiveUser() {
        List<String> users = getUsers();
        if (users.isEmpty()) return "";
        String active = prefs.get(KEY_ACTIVE_USER, "");
        if (!users.contains(active) || !isUserEnabled(active)) {
            for (String u : users) {
                if (isUserEnabled(u)) {
                    prefs.put(KEY_ACTIVE_USER, u);
                    return u;
                }
            }
            return "";
        }
        return active;
    }

    public static boolean setActiveUser(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        String clean = username.trim();
        if (getUsers().contains(clean) && isUserEnabled(clean)) {
            prefs.put(KEY_ACTIVE_USER, clean);
            return true;
        }
        return false;
    }

    public static boolean addUser(String username, String password) {
        return addUser(username, password, true);
    }

    public static boolean addUser(String username, String password, boolean enabledByDefault) {
        if (username == null) return false;
        String clean = username.trim().replace(",", "");
        if (clean.isEmpty() || clean.length() > 20) return false;

        List<String> users = getUsers();
        for (String existing : users) {
            if (existing.equalsIgnoreCase(clean)) {
                return false;
            }
        }
        users.add(clean);
        saveUsers(users);
        setPassword(clean, password);
        setUserEnabled(clean, enabledByDefault);
        if (enabledByDefault) {
            prefs.put(KEY_ACTIVE_USER, clean);
        }
        return true;
    }

    public static void setPassword(String username, String password) {
        if (username == null || username.trim().isEmpty()) return;
        String key = KEY_PASS_PREFIX + username.trim().toLowerCase();
        if (password == null || password.isEmpty()) {
            prefs.remove(key);
        } else {
            prefs.put(key, hashPassword(password));
        }
    }

    public static boolean hasPassword(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        String stored = prefs.get(KEY_PASS_PREFIX + username.trim().toLowerCase(), "");
        return !stored.isEmpty();
    }

    public static boolean checkPassword(String username, String inputPassword) {
        if (!isUserEnabled(username)) return false;
        if (!hasPassword(username)) return true;
        if (inputPassword == null) return false;
        String stored = prefs.get(KEY_PASS_PREFIX + username.trim().toLowerCase(), "");
        return stored.equals(hashPassword(inputPassword));
    }

    public static boolean removeUser(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        String clean = username.trim();
        List<String> users = getUsers();

        if (users.size() <= 1 || !users.contains(clean)) {
            return false;
        }

        users.remove(clean);
        saveUsers(users);
        String lower = clean.toLowerCase();
        prefs.remove(KEY_PASS_PREFIX + lower);
        prefs.remove(KEY_DISABLED_PREFIX + lower);

        if (getActiveUser().equals(clean)) {
            getActiveUser();
        }
        return true;
    }

    private static String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(raw.hashCode());
        }
    }
}
