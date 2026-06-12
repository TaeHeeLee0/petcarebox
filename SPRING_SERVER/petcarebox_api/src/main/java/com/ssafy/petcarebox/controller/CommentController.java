package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.service.CommentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // ✅ 리뷰 삭제 API
    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") long id) {
        commentService.deleteComment(id);
    }
}