package org.example.graybox;

import org.example.shop.ShopController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ShopController.class)
public class ShopApiGrayBoxTest {

    @Autowired
    MockMvc mvc;

    @Test
    void addToCart_thenCheckout_and_checkStock() throws Exception {
        // SKU-BOOK possui estoque 5 por construção do controller (conhecimento parcial do contrato)
        mvc.perform(get("/api/shop/stock/SKU-BOOK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(5));

        mvc.perform(post("/api/shop/cart/add").param("sku", "SKU-BOOK").param("qty", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qty").value(2));

        // estoque deve diminuir
        mvc.perform(get("/api/shop/stock/SKU-BOOK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(3));

        // checkout cria pedido e zera carrinho
        mvc.perform(post("/api/shop/checkout").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("order created"))
                .andExpect(jsonPath("$.items").value(2));
    }

    @Test
    void cannotAddBeyondStock() throws Exception {
        mvc.perform(post("/api/shop/cart/add").param("sku", "SKU-MOUSE").param("qty", "3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("insufficient stock"));
    }
}
