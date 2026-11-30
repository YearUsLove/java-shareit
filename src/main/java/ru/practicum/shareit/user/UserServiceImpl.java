package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    @Override
    public UserDto create(UserDto dto) {
        if (repository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already in use: " + dto.getEmail());
        }
        User user = repository.save(UserMapper.toUser(dto));
        return UserMapper.toUserDto(user);
    }

    @Override
    public UserDto update(Long id, UserDto dto) {
        User user = getEntity(id);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName());
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            if (repository.existsByEmailAndIdNot(dto.getEmail(), id)) {
                throw new ConflictException("Email already in use: " + dto.getEmail());
            }
            user.setEmail(dto.getEmail());
        }
        repository.update(user);
        return UserMapper.toUserDto(user);
    }

    @Override
    public UserDto getById(Long id) {
        return UserMapper.toUserDto(getEntity(id));
    }

    @Override
    public List<UserDto> getAll() {
        return repository.findAll().stream().map(UserMapper::toUserDto).toList();
    }

    @Override
    public void delete(Long id) {
        getEntity(id);
        repository.deleteById(id);
    }

    @Override
    public User getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }
}
