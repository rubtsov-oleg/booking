package ru.skillFactory.booking.mapper;

import org.mapstruct.Mapper;
import ru.skillFactory.booking.dto.HotelDto;
import ru.skillFactory.booking.model.Hotel;

@Mapper(componentModel = "spring")
public interface HotelMapper {
    HotelDto toDto(Hotel hotel);
}
