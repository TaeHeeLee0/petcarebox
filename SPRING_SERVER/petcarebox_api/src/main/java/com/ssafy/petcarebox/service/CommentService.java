package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Comment;
import com.ssafy.petcarebox.dto.CommentCreateRequest;
import com.ssafy.petcarebox.mapper.CommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CommentService {

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    @Transactional
    public void addComment(long productId, CommentCreateRequest req) {
        // [수정] Comment 객체 생성 후 시간 설정
        Comment comment = new Comment();
        comment.setUserId(req.getUserId());
        comment.setProductId(productId);
        comment.setRating(req.getRating());
        comment.setComment(req.getComment());
        
        // ✅ [핵심] 현재 시간을 넣어줘야 DB 에러가 안 납니다!
        comment.setCreatedAt(String.valueOf(System.currentTimeMillis())); 
        
        commentMapper.insert(comment);
    }

    public List<Comment> getComments(long productId) {
        return commentMapper.findByProductId(productId);
    }

    @Transactional
    public void deleteComment(long id) {
        commentMapper.delete(id);
    }
}