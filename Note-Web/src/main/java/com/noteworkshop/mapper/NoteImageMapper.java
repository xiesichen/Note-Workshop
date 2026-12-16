package com.noteworkshop.mapper;

import com.noteworkshop.pojo.NoteImage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NoteImageMapper {
    @Insert("insert into note_image(note_id,url,sort)values(#{noteId},#{url},#{sort})")
    int insert(
            @Param("noteId") Integer noteId,
            @Param("url") String url,
            @Param("sort") Integer sort);

    @Select("select * from note_image where note_id = #{noteId} order by sort")
    List<NoteImage> findByNoteId(Integer noteId);

    @Delete("delete  from note_image where note_id =#{noteId}")
    int deleteByNoteId(Integer noteId);
}

