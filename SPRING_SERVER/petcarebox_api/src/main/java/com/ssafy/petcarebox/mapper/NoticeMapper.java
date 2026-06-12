package com.ssafy.petcarebox.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoticeMapper {

    int insertNotice(@Param("userId") String userId,
                     @Param("title") String title,
                     @Param("body") String body,
                     @Param("type") String type,
                     @Param("createdAt") long createdAt);

    List<Map<String, Object>> selectNotices(@Param("userId") String userId,
                                           @Param("limit") int limit,
                                           @Param("offset") int offset);

    int markRead(@Param("id") Long id, @Param("userId") String userId);

    int softDelete(@Param("id") Long id, @Param("userId") String userId);
}
