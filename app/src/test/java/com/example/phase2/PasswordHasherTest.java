package com.example.phase2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.phase2.users.PasswordHasher;
import com.example.phase2.users.Trader;

import org.junit.Test;

import java.lang.reflect.Field;

public class PasswordHasherTest {

    @Test
    public void hashVerifiesOnlyTheRightPassword() {
        String hash = PasswordHasher.hash("correct horse");
        assertTrue(PasswordHasher.isHash(hash));
        assertTrue(PasswordHasher.verify("correct horse", hash));
        assertFalse(PasswordHasher.verify("Correct horse", hash));
        assertFalse(PasswordHasher.verify(null, hash));
    }

    @Test
    public void samePasswordGetsADifferentSaltEachTime() {
        assertNotEquals(PasswordHasher.hash("pw"), PasswordHasher.hash("pw"));
    }

    @Test
    public void malformedHashesNeverVerify() {
        assertFalse(PasswordHasher.verify("pw", "pw"));
        assertFalse(PasswordHasher.verify("pw", "pbkdf2$abc$def$ghi"));
        assertFalse(PasswordHasher.verify("pw", null));
    }

    @Test
    public void usersNeverStorePlainTextPasswords() throws Exception {
        Trader trader = new Trader("alex", "hunter22");
        String stored = storedPassword(trader);
        assertNotEquals("hunter22", stored);
        assertTrue(PasswordHasher.isHash(stored));
        assertTrue(trader.checkPassword("hunter22"));
        assertFalse(trader.checkPassword("hunter23"));
        assertFalse(trader.toString().contains("hunter22"));
    }

    @Test
    public void legacyPlainTextPasswordsStillWorkAndAreUpgraded() throws Exception {
        Trader trader = new Trader("old", "x");
        Field f = passwordField();
        f.set(trader, "legacy-pass"); // what older app versions saved to disk
        assertFalse(trader.checkPassword("wrong"));
        assertEquals("legacy-pass", storedPassword(trader));
        assertTrue(trader.checkPassword("legacy-pass"));
        assertTrue(PasswordHasher.isHash(storedPassword(trader)));
        assertTrue(trader.checkPassword("legacy-pass"));
    }

    private static Field passwordField() throws NoSuchFieldException {
        Field f = com.example.phase2.users.User.class.getDeclaredField("password");
        f.setAccessible(true);
        return f;
    }

    private static String storedPassword(Trader t) throws Exception {
        return (String) passwordField().get(t);
    }
}
