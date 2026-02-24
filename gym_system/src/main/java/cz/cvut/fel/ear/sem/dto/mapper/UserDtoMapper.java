package cz.cvut.fel.ear.sem.dto.mapper;

import cz.cvut.fel.ear.sem.domain.User;
import cz.cvut.fel.ear.sem.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel= "spring")
public interface UserDtoMapper {
    @Mapping(target = "role", expression = "java(user.getRole().name())")
    UserDto toDto(User user);

    List<UserDto> toDtoList(List<User> users);
}
