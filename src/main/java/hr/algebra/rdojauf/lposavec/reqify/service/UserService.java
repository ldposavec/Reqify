package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> getAll();
    UserDto getById(Integer id);
    UserDto save(UserDto dto);
    UserDto update(Integer id, UserDto dto);
    void deleteById(Integer id);
}
