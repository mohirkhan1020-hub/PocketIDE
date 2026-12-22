package com.pocketide.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.util.HashSet;
import java.util.Set;

public class TokenStore {
    private static final String PREF_NAME = "pocketide_secure_tokens";
    private static final String KEY_TOKEN = "active_github_token";
    private static final String KEY_USER = "active_username";
    private static final String KEY_ACCOUNTS = "saved_accounts";
    private static final String KEY_ONBOARDED = "onboarded";

    private final SharedPreferences prefs;

    public TokenStore(Context ctx) {
        SharedPreferences p;
        try {
            MasterKey mk = new MasterKey.Builder(ctx)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            p = EncryptedSharedPreferences.create(
                    ctx, PREF_NAME, mk,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Exception e) {
            p = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        this.prefs = p;
    }

    public void saveToken(String username, String token) {
        Set<String> accounts = new HashSet<>(prefs.getStringSet(KEY_ACCOUNTS, new HashSet<>()));
        accounts.add(username);
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USER, username)
                .putString("tok_" + username, token)
                .putStringSet(KEY_ACCOUNTS, accounts)
                .apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, ""); }
    public String getUsername() { return prefs.getString(KEY_USER, "Developer"); }
    public boolean isLoggedIn() { return !getToken().isEmpty(); }
    public Set<String> getAccounts() { return prefs.getStringSet(KEY_ACCOUNTS, new HashSet<>()); }

    public void switchAccount(String username) {
        String tok = prefs.getString("tok_" + username, "");
        if (!tok.isEmpty()) {
            prefs.edit().putString(KEY_USER, username).putString(KEY_TOKEN, tok).apply();
        }
    }

    public void logout() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_USER).apply();
    }

    public boolean isOnboarded() { return prefs.getBoolean(KEY_ONBOARDED, false); }
    public void setOnboarded(boolean done) { prefs.edit().putBoolean(KEY_ONBOARDED, done).apply(); }
}
