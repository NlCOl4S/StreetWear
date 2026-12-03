package com.streetwear.backend.service;

import com.streetwear.backend.entity.User;
import com.streetwear.backend.exception.Auth0AccountAlreadyLinkedException;
import com.streetwear.backend.exception.UserAlreadyExistsException;
import com.streetwear.backend.exception.UserNotFoundException;
import com.streetwear.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service

public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User addUser(User user, String auth0Sub) {


        if (userRepository.existsByCedula(user.getCedula())) {
            throw new UserAlreadyExistsException(user.getCedula());

        }

        if (userRepository.existsByAuth0Sub(auth0Sub)) {
            throw new Auth0AccountAlreadyLinkedException(auth0Sub);

        }
        user.setAuth0Sub(auth0Sub);

        return userRepository.save(user);

    }

    public User getUserByCedula(String cedula) {
        return userRepository.findByCedula(cedula)
                .orElseThrow(() -> new UserNotFoundException(cedula));

    }

    public User getUserByAuth0Sub(String auth0Sub) {
        return userRepository.findByAuth0Sub(auth0Sub)
                .orElseThrow(() -> new UserNotFoundException(auth0Sub));

    }

}
