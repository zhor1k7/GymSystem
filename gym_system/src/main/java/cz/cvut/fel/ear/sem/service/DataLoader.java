package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.UserDao;
import cz.cvut.fel.ear.sem.domain.Admin;
import cz.cvut.fel.ear.sem.domain.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataLoader(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        if (userDao.findByUsername("admin") == null) {

            Admin admin = new Admin();


            admin.setLogin("admin");

            admin.setPassword(passwordEncoder.encode("admin"));

            admin.setName("Super");
            admin.setSurname("Admin");
            admin.setEmail("admin@gym.cz");
            admin.setRole(Role.ADMIN);




            userDao.update(admin);

            System.out.println("✅ Test admin created. Login: admin / Password: admin");
        } else {
            System.out.println("ℹ️ Admin already exists in DB");
        }
    }
}