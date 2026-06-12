package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.service.ProductService;
import com.ssafy.petcarebox.dto.CommentCreateRequest;
import com.ssafy.petcarebox.service.CommentService; // import 확인
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;
    // ✅ [수정 1] CommentService 변수 선언 (이게 없어서 에러가 났던 것)
    private final CommentService commentService;

    // ✅ [수정 2] 생성자 주입 (Spring이 자동으로 연결해줌)
    public ProductController(ProductService productService, CommentService commentService) {
        this.productService = productService;
        this.commentService = commentService;
    }

    @GetMapping
    public Object list() {
        return productService.list();
    }

    @GetMapping("/{id}")
    public Object detail(@PathVariable("id") long id) {
        return productService.detail(id);
    }
    
    // 리뷰 등록 API
    @PostMapping("/{id}/comments")
    public void addComment(@PathVariable("id") long productId, @RequestBody CommentCreateRequest req) {
        commentService.addComment(productId, req); 
    }

    // 리뷰 목록 조회 API
    @GetMapping("/{id}/comments")
    public Object getComments(@PathVariable("id") long productId) {
        return commentService.getComments(productId);
    }
}