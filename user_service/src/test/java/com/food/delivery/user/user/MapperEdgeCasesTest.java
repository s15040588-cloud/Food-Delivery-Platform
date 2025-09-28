package com.food.delivery.user.user;

import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.dto.UserDto;
import com.food.delivery.user.dto.AuthResponseDto;
import com.food.delivery.user.model.Address;
import com.food.delivery.user.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapperEdgeCasesTest {

    @Test
    void addressMapperToDto_null_returnsNull() {
        AddressDto dto = AddressMapper.toDto((Address) null);
        assertNull(dto, "AddressMapper.toDto(null) должен вернуть null");
    }

    @Test
    void userMapperToDto_null_returnsNull() {
        UserDto dto = UserMapper.toDto((User) null);
        assertNull(dto, "UserMapper.toDto(null) должен вернуть null");
    }

    @Test
    void userMapper_toAuthResponse_nullToken_andZeroExpiry() {
        AuthResponseDto res = UserMapper.toAuthResponse(null, 0L);
        assertNotNull(res, "Response не должен быть null");
        assertNull(res.getToken(), "token должен быть null если передали null");
        assertEquals("Bearer", res.getTokenType(), "tokenType должен быть 'Bearer' по контракту маппера");
        assertEquals(0L, res.getExpiresIn());
    }
}
