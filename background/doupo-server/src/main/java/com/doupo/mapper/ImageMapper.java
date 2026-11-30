package com.doupo.mapper;

import com.doupo.entity.Image;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ImageMapper {

    /**
     * 保存图片
     */
    @Insert("insert into image_store(file_name, content_type, file_size, object_key, create_time) " +
            "values(#{fileName}, #{contentType}, #{fileSize}, #{objectKey}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Image image);

    /**
     * 根据id查询图片
     */
    @Select("select id, file_name, content_type, file_size, object_key, data, create_time " +
            "from image_store where id = #{id}")
    Image getById(Long id);
}
