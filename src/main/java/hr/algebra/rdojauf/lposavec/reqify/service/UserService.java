package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.UserCreateRequestDto;

import java.util.List;

public interface UserService {
    List<UserDto> getAll();
    UserDto getById(Integer id);
    UserDto save(UserCreateRequestDto dto);
    UserDto update(Integer id, UserDto dto);
    void deleteById(Integer id);
}
