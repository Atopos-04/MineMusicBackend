package com.itheima.controller;

import com.itheima.pojo.Artist;
import com.itheima.pojo.Result;
import com.itheima.service.ArtistService;
import com.itheima.utils.AliOssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/artist")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    /**
     * 添加歌手接口（含头像上传）
     * 接收方式：multipart/form-data
     */
    @PostMapping("/add")
    public Result addArtist(
            MultipartFile file,    // 歌手头像文件
            String name,           // 歌手姓名
            String area,           // 地区
            String intro           // 歌手简介
    ) {
        if (file == null || file.isEmpty()) {
            return Result.error("请上传歌手头像");
        }

        try {
            // 1. 上传图片到阿里云 OSS
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            // 存放在 OSS 的 artist_avatars 文件夹下
            String objectName = "artist_avatars/" + UUID.randomUUID().toString() + extension;
            String url = AliOssUtil.upload(file.getBytes(), objectName);

            // 2. 封装歌手对象
            Artist artist = new Artist();
            artist.setName(name);
            artist.setArea(area);
            artist.setAvatar(url); // 将上传后的 URL 存入 avatar 字段
            artist.setIntro(intro);

            // 3. 调用 Service 写入数据库
            artistService.add(artist);

            return Result.success(artist);

        } catch (Exception e) {
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 删除歌手及其关联的所有作品
     * DELETE /api/artist/delete/1
     */
    @DeleteMapping("/delete/{aid}")
    public Result delete(@PathVariable Integer aid) {
        return artistService.deleteArtist(aid);
    }

    /**
     * 获取库中所有歌手信息
     */
    @GetMapping("/all")
    public Result<List<Map<String, Object>>> listAll() {
        List<Map<String, Object>> list = artistService.getAllArtists();
        return Result.success(list);
    }

    /**
     * 根据ID获取歌手详细信息
     * 接口路径: GET /api/artist/info/{aid}
     */
    @GetMapping("/info/{aid}")
    public Result getInfo(@PathVariable Integer aid) {
        Artist artist = artistService.getById(aid);
        if (artist != null) {
            return Result.success(artist);
        } else {
            return Result.error("未找到该歌手信息");
        }
    }

    @PutMapping("/update/{aid}")
    public Result updateArtist(
            @PathVariable Integer aid,
            MultipartFile file,    // 对应前端 formData.append('file', ...)
            String name,           // 对应前端 formData.append('name', ...)
            String area,
            String intro
    ) {
        try {
            // 1. 检查歌手是否存在
            Artist oldArtist = artistService.getById(aid);
            if (oldArtist == null) return Result.error("歌手不存在");

            // 2. 构造更新对象
            Artist artist = new Artist();
            artist.setAid(aid);
            artist.setName(name);
            artist.setArea(area);
            artist.setIntro(intro);

            // 3. 只有当用户上传了新文件时，才更新头像字段
            if (file != null && !file.isEmpty()) {
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String objectName = "artist_avatars/" + UUID.randomUUID() + extension;

                // 上传并获取新URL
                String newAvatarUrl = AliOssUtil.upload(file.getBytes(), objectName);
                artist.setAvatar(newAvatarUrl);
            } else {
                // 如果没传新图，avatar 字段为 null，Mapper 中的 <if> 逻辑会跳过该字段的更新
                artist.setAvatar(null);
            }

            // 4. 执行更新
            artistService.update(artist);
            return Result.success("修改成功");

        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }
}