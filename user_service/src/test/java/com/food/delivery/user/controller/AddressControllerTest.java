package com.food.delivery.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.service.AddressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AddressController.class)
@AutoConfigureMockMvc(addFilters = false)
class AddressControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    AddressService addressService;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void create_returnsCreated() throws Exception {
        AddressDto dto = new AddressDto(null, "City", "S", "1", "000");
        AddressDto saved = new AddressDto(10L, "City", "S", "1", "000");
        when(addressService.createAddress(eq(1L), any(AddressDto.class))).thenReturn(saved);

        mvc.perform(post("/api/auth/users/1/addresses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void listAll_returnsOk() throws Exception {
        when(addressService.getAddresses(1L)).thenReturn(List.of(new AddressDto(1L,"c","","","")));
        mvc.perform(get("/api/auth/users/1/addresses"))
                .andExpect(status().isOk());
    }
}
