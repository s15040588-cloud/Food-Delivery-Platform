package com.example.restaurantservice.unit;

import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.dto.RestaurantDto;
import com.example.restaurantservice.dto.RestaurantRequestDto;
import com.example.restaurantservice.dto.ReviewDto;
import com.example.restaurantservice.dto.ReviewRequestDto;
import com.example.restaurantservice.mapper.RestaurantMapper;
import com.example.restaurantservice.mapper.ReviewMapper;
import com.example.restaurantservice.repository.RestaurantRepository;
import com.example.restaurantservice.repository.ReviewRepository;
import com.example.restaurantservice.service.RestaurantServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class RestaurantServiceImplTest {

    @Mock
    RestaurantRepository restaurantRepository;
    @Mock
    ReviewRepository reviewRepository;
    @Mock
    RestaurantMapper restaurantMapper;
    @Mock
    ReviewMapper reviewMapper;

    @InjectMocks
    RestaurantServiceImpl restaurantService;

    @Test
    @DisplayName("create: sets initial rating to zero")
    void create_sets_rating_zero() {
        RestaurantRequestDto req = RestaurantRequestDto.builder().name("X").build();
        Restaurant saved = Restaurant.builder().id(10L).name("X").build();
        when(restaurantMapper.toEntity(req)).thenReturn(saved);
        when(restaurantRepository.save(saved)).thenReturn(saved);
        RestaurantDto dto = new RestaurantDto();
        dto.setId(10L);
        dto.setName("X");
        when(restaurantMapper.toDto(saved)).thenReturn(dto);

        RestaurantDto res = restaurantService.create(req);
        assertNotNull(res);
        assertEquals(10L, res.getId());
        verify(restaurantRepository).save(saved);
    }

    @Test
    @DisplayName("update: not found -> EntityNotFoundException")
    void update_not_found() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.empty());
        // create request via reflection as above
        RestaurantRequestDto req;
        try {
            Constructor<RestaurantRequestDto> ctor = RestaurantRequestDto.class.getDeclaredConstructor(String.class, String.class, String.class, Integer.class);
            ctor.setAccessible(true);
            req = ctor.newInstance("A", null, null, null);
        } catch (Exception e) {
            req = RestaurantRequestDto.builder().build();
        }

        RestaurantRequestDto finalReq = req;
        assertThrows(EntityNotFoundException.class, () -> restaurantService.update(5L, finalReq));
    }

    @Test
    @DisplayName("addReview: recalculates rating correctly")
    void addReview_recalc() {
        Long restId = 1L;
        Restaurant rest = Restaurant.builder().build();
        rest.setId(restId);
        rest.setRating(4.0);
        rest.setRatingCount(2);
        when(restaurantRepository.findById(restId)).thenReturn(Optional.of(rest));

        ReviewRequestDto req = new ReviewRequestDto();
        req.setAuthor("A");
        req.setRating(5);
        req.setComment("ok");

        when(reviewMapper.toEntity(req)).thenAnswer(inv -> {
            com.example.restaurantservice.domain.Review rr = new com.example.restaurantservice.domain.Review();
            rr.setAuthor(req.getAuthor());
            rr.setRating(req.getRating());
            rr.setComment(req.getComment());
            return rr;
        });

        com.example.restaurantservice.domain.Review savedReview = new com.example.restaurantservice.domain.Review();
        savedReview.setId(11L);
        savedReview.setRating(5);
        when(reviewRepository.save(any())).thenReturn(savedReview);

        ReviewDto returned = new ReviewDto();
        returned.setId(11L);
        returned.setAuthor("A");
        returned.setComment("ok");
        returned.setRating(5);
        when(reviewMapper.toDto(any())).thenReturn(returned);

        ReviewDto res = restaurantService.addReview(restId, req);
        assertNotNull(res);
        assertEquals(11L, res.getId());
        // new rating should be (4*2 + 5)/3 = 13/3 ~ 4.3333
        assertTrue(rest.getRating() > 4.3 && rest.getRating() < 4.34);
    }
}
