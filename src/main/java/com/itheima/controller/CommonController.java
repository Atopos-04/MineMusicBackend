package com.itheima.controller;

import com.itheima.mapper.AlbumMapper;
import com.itheima.mapper.ArtistMapper;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.Result;
import com.itheima.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/upload")
public class CommonController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ArtistMapper artistMapper;
    @Autowired
    private AlbumMapper albumMapper;
    /**
     * 更新用户头像接口
     * @param file 前端上传的文件对象
     * @param uid  用户的唯一标识 (注意这里改为 uid)
     */
    @PostMapping("/avatar")
    public Result uploadAvatar(MultipartFile file, @RequestParam Integer uid) {
        log.info("开始上传用户UID为 {} 的头像", uid);

        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        try {
            // 1. 处理文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = "avatars/" + UUID.randomUUID().toString() + extension;

            // 2. 上传到阿里云 OSS
            String url = AliOssUtil.upload(file.getBytes(), objectName);

            // 3. 写入数据库 (调用刚才修改过字段名的 Mapper)
            userMapper.updateAvatar(url, uid);

            return Result.success(url);

        } catch (Exception e) {
            // 重要：打印堆栈日志，这样你能在 IDEA 控制台看到具体的报错原因
            log.error("上传失败，原因: ", e);
            // 也可以临时把 e.getMessage() 返回给前端查看
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 更新歌手头像接口
     * @param file 前端上传的文件对象
     * @param aid  歌手的唯一标识
     */
    @PostMapping("/artist/avatar")
    public Result uploadArtistAvatar(MultipartFile file, @RequestParam Integer aid) {
        log.info("开始上传歌手AID为 {} 的头像", aid);

        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        try {
            // 1. 生成 OSS 对象名称 (存放在 artist_avatars 文件夹下)
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = "artist_avatars/" + UUID.randomUUID().toString() + extension;

            // 2. 上传到阿里云 OSS
            String url = AliOssUtil.upload(file.getBytes(), objectName);

            // 3. 更新 artist 表
            artistMapper.updateAvatar(url, aid);

            log.info("歌手头像更新成功，URL: {}", url);
            return Result.success(url);

        } catch (Exception e) {
            log.error("歌手头像上传失败，原因: ", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 更新专辑封面接口
     * @param file 前端上传的文件对象
     * @param alid 专辑的唯一标识 (alid)
     */
    @PostMapping("/album/cover")
    public Result uploadAlbumCover(MultipartFile file, @RequestParam Integer alid) {
        log.info("开始上传专辑ALID为 {} 的封面", alid);

        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        try {
            // 1. 处理文件名并生成 OSS 对象名称
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            // 存放在 OSS 的 album_covers 文件夹下
            String objectName = "album_covers/" + UUID.randomUUID().toString() + extension;

            // 2. 上传到阿里云 OSS
            String url = AliOssUtil.upload(file.getBytes(), objectName);

            // 3. 更新 album 数据库表
            albumMapper.updateCover(url, alid);

            log.info("专辑封面更新成功，URL: {}", url);
            return Result.success(url);

        } catch (Exception e) {
            log.error("专辑封面上传失败，原因: ", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}