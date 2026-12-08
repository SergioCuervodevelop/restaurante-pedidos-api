package com.sergiocuervo.restaurant.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba de punta a punta: controladores, casos de uso, JPA y migraciones Flyway
 * sobre una base de datos H2 en memoria.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long openOrder(int tableNumber) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableNumber\": " + tableNumber + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(result.getResponse().getContentAsString());
        matcher.find();
        return Long.parseLong(matcher.group(1));
    }

    private void addItem(long orderId, long menuItemId, int quantity) throws Exception {
        mockMvc.perform(post("/api/orders/{id}/items", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"menuItemId\": " + menuItemId + ", \"quantity\": " + quantity + "}"))
                .andExpect(status().isOk());
    }

    @Test
    void completeOrderFromOpeningToPayment() throws Exception {
        long orderId = openOrder(2);

        // Productos del seed: 3 = Bandeja paisa (32000), 8 = Limonada de coco (9000)
        addItem(orderId, 3, 2);
        addItem(orderId, 8, 2);

        mockMvc.perform(get("/api/tables"))
                .andExpect(jsonPath("$[?(@.number == 2)].status", contains("OCCUPIED")));

        mockMvc.perform(patch("/api/orders/{id}/send-to-kitchen", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_KITCHEN"));

        mockMvc.perform(get("/api/orders").param("status", "IN_KITCHEN"))
                .andExpect(jsonPath("$[*].id", hasItem((int) orderId)));

        mockMvc.perform(patch("/api/orders/{id}/serve", orderId))
                .andExpect(jsonPath("$.status").value("SERVED"));

        mockMvc.perform(get("/api/orders/{id}/bill", orderId)
                        .param("tipPercentage", "10")
                        .param("splitBetween", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(90200.00))
                .andExpect(jsonPath("$.amountPerPerson", hasSize(3)));

        mockMvc.perform(post("/api/orders/{id}/pay", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipPercentage\": 10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(82000.00))
                .andExpect(jsonPath("$.tip").value(8200.00))
                .andExpect(jsonPath("$.total").value(90200.00));

        mockMvc.perform(get("/api/tables"))
                .andExpect(jsonPath("$[?(@.number == 2)].status", contains("FREE")));
    }

    @Test
    void openingAnOrderOnAnOccupiedTableReturnsConflict() throws Exception {
        openOrder(1);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableNumber\": 1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("ya está ocupada")));
    }

    @Test
    void payingBeforeServingReturnsConflict() throws Exception {
        long orderId = openOrder(3);
        addItem(orderId, 1, 1);

        mockMvc.perform(post("/api/orders/{id}/pay", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipPercentage\": 10}"))
                .andExpect(status().isConflict());
    }

    @Test
    void activeOrderOfATableIsFoundUntilItIsPaidOrCancelled() throws Exception {
        mockMvc.perform(get("/api/tables/{number}/active-order", 5))
                .andExpect(status().isNotFound());

        long orderId = openOrder(5);

        mockMvc.perform(get("/api/tables/{number}/active-order", 5))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId));

        mockMvc.perform(patch("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tables/{number}/active-order", 5))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownOrderReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }

    @Test
    void invalidRequestReturnsBadRequest() throws Exception {
        long orderId = openOrder(4);

        mockMvc.perform(post("/api/orders/{id}/items", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"menuItemId\": 1, \"quantity\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("quantity")));
    }

    @Test
    void menuCanBeCreatedAndHiddenFromAvailableList() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/menu-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Sancocho\", \"category\": \"MAIN_COURSE\", \"price\": 26000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available").value(true))
                .andReturn();
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(result.getResponse().getContentAsString());
        matcher.find();

        mockMvc.perform(patch("/api/menu-items/{id}/availability", matcher.group(1))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\": false}"))
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(get("/api/menu-items").param("onlyAvailable", "true"))
                .andExpect(jsonPath("$[*].name", not(hasItem("Sancocho"))));
    }

    @Test
    void duplicatedMenuItemNameReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/menu-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"bandeja paisa\", \"category\": \"MAIN_COURSE\", \"price\": 30000}"))
                .andExpect(status().isConflict());
    }
}
