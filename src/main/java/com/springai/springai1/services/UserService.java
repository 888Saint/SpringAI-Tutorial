package com.springai.springai1.services;

import com.springai.springai1.dtos.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserService {

    private final List<User> users = List.of(
            new User(1, "Alice", 25),
            new User(2, "Bob", 30),
            new User(3, "Charlie", 25),
            new User(4, "Diana", 41),
            new User(5, "Ethan", 34)
    );

    @Tool(description = "Get all users")
    public List<User> getUsers() {
        log.info("Tool called for get all users...");
        log.info("Fetching all users..., count={}", users.size());
        return users;
    }

    @Tool(description = "Get all users by given age")
    public List<User> getUsersByAge(int age)
    {
        log.info("Tool called for get all users by given age...");
        log.info("Fetching all users by given age..., age={}", age);
        return users.stream()
                .filter(user -> user.age() == age)
                .toList();
    }

    @Tool(description = "Get an user by id")
    public User getUserById(int userId)
    {
        log.info("Tool called for get an user by id...");
        log.info("Fetching an user by given id..., userId={}", userId);
        return users.stream()
                .filter(user -> user.userId() == userId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
    }


}
