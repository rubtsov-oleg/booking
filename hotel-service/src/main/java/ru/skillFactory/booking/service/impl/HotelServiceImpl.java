package ru.skillFactory.booking.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import ru.skillFactory.booking.dto.HotelDto;
import ru.skillFactory.booking.mapper.HotelMapper;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.repository.HotelRepository;
import ru.skillFactory.booking.service.HotelService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository repo;
    private final HotelMapper hotelMapper;

    @Override
    public HotelDto create(HotelDto dto) {
        Hotel hotel = Hotel.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .build();
        Hotel saved = repo.save(hotel);
        return hotelMapper.toDto(saved);
    }

    @Override
    public HotelDto update(UUID id, HotelDto dto) {
        Hotel existing = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
        existing.setName(dto.getName());
        existing.setAddress(dto.getAddress());
        Hotel saved = repo.save(existing);
        return hotelMapper.toDto(saved);
    }

    @Override
    public void delete(UUID id) {
        repo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDto get(UUID id) {
        Hotel hotel = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
        return hotelMapper.toDto(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelDto> list() {
        List<Hotel> hotels = repo.findAll();
        return hotels.stream().map(hotelMapper::toDto).toList();
    }
}
