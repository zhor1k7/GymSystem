package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.UserDao;
import cz.cvut.fel.ear.sem.domain.*;
import cz.cvut.fel.ear.sem.dto.UserUpdateDto;
import cz.cvut.fel.ear.sem.exception.PersistenceException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    //read

    @Transactional(readOnly = true)
    public User find(Long id) {
        Objects.requireNonNull(id);
        return userDao.find(id);
    }

    @Transactional(readOnly = true)
    public User findByLogin(String login) {
        Objects.requireNonNull(login);
        return userDao.findByUsername(login);
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        Objects.requireNonNull(email);
        return userDao.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userDao.findAllUsers();
    }

    //create

    @Transactional
    public Member registerMember(Member member) {
        Objects.requireNonNull(member);
        validateUniqueCredentials(member.getLogin(), member.getEmail(), null);

        if (member.getPassword() == null || member.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setRole(Role.MEMBER);

        Profile profile = member.getProfile();
        if (profile == null) {
            profile = new Profile();
            profile.setXp(0);
            profile.setLevel(0);
            profile.setCoins(0);
            member.setProfile(profile);
        }
        profile.setMember(member);

        userDao.persist(member);
        return member;
    }

    @Transactional
    public Admin createAdmin(Admin admin) {
        Objects.requireNonNull(admin);
        validateUniqueCredentials(admin.getLogin(), admin.getEmail(), null);

        if (admin.getPassword() == null || admin.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setRole(Role.ADMIN);
        userDao.persist(admin);
        return admin;
    }

    //updt

    @Transactional
    public User update(Long id, UserUpdateDto dto) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(dto);

        validateUniqueCredentials(dto.login(), dto.email(), id);

        User managed = userDao.find(id);
        if (managed == null) {
            throw new PersistenceException("User not found: " + id, null);
        }

        managed.setLogin(dto.login());
        managed.setName(dto.name());
        managed.setSurname(dto.surname());
        managed.setEmail(dto.email());
        managed.setPhoneNumber(dto.phoneNumber());

        return managed;
    }

    //pssword

    @Transactional
    public void changePassword(Long userId, String newRawPassword) {
        Objects.requireNonNull(userId);

        if (newRawPassword == null || newRawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        User user = userDao.find(userId);
        if (user == null) {
            throw new PersistenceException("User not found: " + userId, null);
        }

        user.setPassword(passwordEncoder.encode(newRawPassword));
    }

    //delete

    @Transactional
    public void remove(Long userId) {
        Objects.requireNonNull(userId);
        User user = userDao.find(userId);
        if (user != null) {
            userDao.remove(user);
        }
    }

    //help

    private void validateUniqueCredentials(String login, String email, Long ignoreUserId) {
        User byLogin = userDao.findByUsername(login);
        if (byLogin != null && !byLogin.getId().equals(ignoreUserId)) {
            throw new IllegalArgumentException("Login already in use");
        }

        User byEmail = userDao.findByEmail(email);
        if (byEmail != null && !byEmail.getId().equals(ignoreUserId)) {
            throw new IllegalArgumentException("Email already in use");
        }
    }

}
