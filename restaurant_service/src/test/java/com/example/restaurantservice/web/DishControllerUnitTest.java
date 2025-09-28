package com.example.restaurantservice.web;

import com.example.restaurantservice.controller.DishController;
import com.example.restaurantservice.dto.DishDto;
import com.example.restaurantservice.dto.DishRequestDto;
import com.example.restaurantservice.service.DishService;
import com.example.restaurantservice.adapter.filestorage.FileStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DishControllerUnitTest {

    @Mock
    DishService dishService;
    @Mock
    FileStorageService fileStorageService;

    @InjectMocks
    DishController controller;

    DishControllerUnitTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("create: with image - fileStorage called and service invoked")
    void create_with_image() throws Exception {
        Long restId = 1L;
        DishRequestDto req = DishRequestDto.builder().name("X").price(new BigDecimal("1.0")).build();
        MockMultipartFile img = new MockMultipartFile("image", "img.png", "image/png", "bytes".getBytes());
        when(fileStorageService.store(img, "dishes")).thenReturn("/files/dishes/img.png");
        DishDto returned = DishDto.builder().id(10L).name("X").build();
        when(dishService.create(eq(restId), eq(req), anyString())).thenReturn(returned);

        DishDto res = controller.create(restId, req, img);
        assertNotNull(res);
        assertEquals(10L, res.getId());
        verify(fileStorageService).store(img, "dishes");
        verify(dishService).create(restId, req, "/files/dishes/img.png");
    }

    @Test
    @DisplayName("uploadImage calls fileStorage and then update")
    void upload_image() throws Exception {
        Long rid=1L, dishId=2L;
        MockMultipartFile f = new MockMultipartFile("file", "a.png", "image/png", "x".getBytes());
        when(fileStorageService.store(f,"dishes")).thenReturn("/files/dishes/a.png");
        DishDto dto = DishDto.builder().id(dishId).name("n").build();
        when(dishService.update(rid, dishId, null, "/files/dishes/a.png")).thenReturn(dto);

        DishDto res = controller.uploadImage(rid, dishId, f);
        assertNotNull(res);
        verify(fileStorageService).store(f,"dishes");
        verify(dishService).update(rid, dishId, null, "/files/dishes/a.png");
    }
}
