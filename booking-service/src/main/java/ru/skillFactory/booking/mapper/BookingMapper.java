package ru.skillFactory.booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skillFactory.booking.dto.booking.BookingResponseDto;
import ru.skillFactory.booking.model.Booking;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "createdAt", expression = "java(booking.getCreatedAt() != null ? booking.getCreatedAt().toString() : null)")
    BookingResponseDto toResponseDto(Booking booking);
}
