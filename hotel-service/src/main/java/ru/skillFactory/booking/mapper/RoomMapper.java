package ru.skillFactory.booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skillFactory.booking.dto.RoomDto;
import ru.skillFactory.booking.model.Room;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "hotelId", source = "hotel.id")
    RoomDto toDto(Room room);
}
