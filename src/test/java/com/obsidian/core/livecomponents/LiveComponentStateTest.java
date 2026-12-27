package com.obsidian.core.livecomponents;

import com.obsidian.core.livecomponents.annotations.ServerOnly;
import com.obsidian.core.livecomponents.annotations.State;
import com.obsidian.core.livecomponents.core.LiveComponent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LiveComponentStateTest
{
    static class Account
    {
        public String getPassword() { return "hash"; }
    }

    static class Cart extends LiveComponent
    {
        @State
        int count = 1;

        @State
        @ServerOnly
        int price = 5;

        @State
        Account account = new Account();

        @State
        List<Account> accounts = List.of(new Account());

        @State
        Map<String, String> errors = Map.of("email", "required");

        @Override
        public String template() { return "cart.html"; }
    }

    @Test
    void clientStateOnlyHoldsPlainClientFields()
    {
        Cart cart = new Cart();
        cart.captureState();

        assertEquals(Map.of("count", 1, "errors", Map.of("email", "required")), cart.getClientState());
    }

    @Test
    void serverOnlyFieldsCannotBeUpdated()
    {
        Cart cart = new Cart();

        assertThrows(ComponentException.class, () -> cart.updateField("price", 0));
        assertThrows(ComponentException.class, () -> cart.updateField("_id", "other"));
        assertEquals(5, cart.price);
    }

    @Test
    void serverOnlyFieldsAreNotHydrated()
    {
        Cart cart = new Cart();
        cart.hydrate(Map.of("price", 0, "count", 3));

        assertEquals(5, cart.price);
        assertEquals(3, cart.count);
    }

    @Test
    void stateFieldsCanStillBeUpdated()
    {
        Cart cart = new Cart();
        cart.updateField("count", "7");

        assertEquals(7, cart.count);
    }
}
