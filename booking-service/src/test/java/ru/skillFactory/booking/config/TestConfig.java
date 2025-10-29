package ru.skillFactory.booking.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.skillFactory.booking.client.HotelServiceClient;

@TestConfiguration
public class TestConfig {
    @MockBean
    private HotelServiceClient hotelServiceClient;
}
