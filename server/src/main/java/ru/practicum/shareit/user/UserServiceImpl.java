package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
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
        User user;
        try {
            user = repository.save(UserMapper.toUser(dto));
        } catch (DataIntegrityViolationException e) {
            if (isUniqueConstraintViolation(e)) {
                throw new ConflictException("Email already in use: " + dto.getEmail());
            }
            throw e;
        }
        return UserMapper.toUserDto(user);
    }

    private boolean isUniqueConstraintViolation(DataIntegrityViolationException e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof java.sql.SQLException sqlException) {
                return "23505".equals(sqlException.getSQLState());
            }
            cause = cause.getCause();
        }
        return false;
    }

    @Override
    public UserDto update(Long id, UserUpdateDto dto) {
        User user = getEntity(id);

        // 1) Сначала проверка на конфликт — до любых мутаций
        if (dto.getEmail() != null && !dto.getEmail().isBlank()
                && repository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new ConflictException("Email already in use: " + dto.getEmail());
        }

        // 2) Только после успешной проверки — мутации
        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName());
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            user.setEmail(dto.getEmail());
        }
        repository.save(user);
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
