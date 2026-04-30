package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.UpdateUserRequest;
import be.smc.education.mystage.api.dto.response.UserResponse;
import be.smc.education.mystage.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateFromRequest(UpdateUserRequest request, @MappingTarget User user);
}