package com.ruangong234.mall.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruangong234.mall.entity.FileUploadRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UploadMapper extends BaseMapper<FileUploadRecord> {
}
