package ua.edu.catalog.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.core.service.UserService;

/** Лаба 8: сторінки користувачів (Thymeleaf) - список і коментарі конкретного користувача. */
@Controller
@RequestMapping("/users")
public class UsersController {

    private final UserService users;
    private final CommentService comments;

    public UsersController(UserService users, CommentService comments) {
        this.users = users;
        this.comments = comments;
    }

    /** GET /users -> templates/users.html */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", users.findAll());
        return "users";
    }

    /** GET /users/{id}/comments -> templates/user-comments.html: усі відгуки користувача, найновіші першими. */
    @GetMapping("/{id}/comments")
    public String userComments(@PathVariable("id") long id, Model model) {
        User user = users.findById(id);
        model.addAttribute("user", user);
        model.addAttribute("username", user.username());
        model.addAttribute("comments", comments.getCommentsByUser(id));
        return "user-comments";
    }
}
