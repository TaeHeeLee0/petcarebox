package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {
    // 리뷰 등록
    int insert(Comment comment);

    // 특정 상품의 리뷰 목록 조회
    List<Comment> findByProductId(@Param("productId") long productId);

    // 리뷰 삭제
    int delete(@Param("id") long id);
}