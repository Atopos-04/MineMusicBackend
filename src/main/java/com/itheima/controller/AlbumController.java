package com.itheima.controller;

import com.itheima.pojo.Album;
import com.itheima.pojo.Result;
import com.itheima.service.AlbumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.itheima.utils.AliOssUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/album")
public class AlbumController {

    @Autowired
    private AlbumService albumService;

    /**
     * 添加专辑接口（含封面上传）
     * 接收方式：multipart/form-data
     */
    @PostMapping("/add")
    public Result addAlbum(
            MultipartFile file,    // 封面文件
            String title,          // 专辑名称
            Integer aid,           // 歌手ID
            String pubDate,        // 发行日期 (String转LocalDate)
            String intro           // 专辑介绍
    ) {
        //log.info("开始添加新专辑: {}, 歌手ID: {}", title, aid);

        if (file == null || file.isEmpty()) {
            return Result.error("请上传专辑封面");
        }

        try {
            // 1. 上传图片到阿里云 OSS
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = "album_covers/" + UUID.randomUUID().toString() + extension;
            String url = AliOssUtil.upload(file.getBytes(), objectName);

            // 2. 封装专辑对象
            Album album = new Album();
            album.setTitle(title);
            album.setAid(aid);
            album.setCover(url); // 将上传后的 URL 存入 cover 字段
            album.setIntro(intro);
            // 转换日期格式 (注意前端传来的字符串格式应为 yyyy-MM-dd)
            album.setPubDate(LocalDate.parse(pubDate));

            // 3. 调用 Service 写入数据库
            albumService.add(album);

            //log.info("专辑添加成功，生成 alid: {}", album.getAlid());
            return Result.success(album);

        } catch (Exception e) {
            //log.error("专辑添加失败: ", e);
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 获取指定歌手的所有专辑
     * GET /api/album/list?aid=1
     */
    @GetMapping("/list")
    public Result list(@RequestParam Integer aid) {
        if (aid == null) {
            return Result.error("歌手ID不能为空");
        }

        List<Album> list = albumService.findByAid(aid);
        return Result.success(list);
    }

    /**
     * 删除指定歌手的某个专辑
     * DELETE /api/album/delete/5?aid=1
     */
    @DeleteMapping("/delete/{alid}")
    public Result delete(@PathVariable Integer alid, @RequestParam Integer aid) {
        return albumService.deleteAlbum(alid, aid);
    }

    /**
     * 根据ID获取专辑详情
     * GET /api/album/1
     */
    @GetMapping("/{alid}")
    public Result<Album> getAlbumInfo(@PathVariable Integer alid) {
        Album album = albumService.getById(alid);
        if (album != null) {
            return Result.success(album);
        } else {
            return Result.error("专辑不存在");
        }
    }

    @GetMapping("/recommend")
    public Result getRecommendAlbums(@RequestHeader("token") String token) {
        // 注：token 校验通常放在 WebInterceptor 中，这里假设 token 已通过校验

        List<Album> albums = albumService.getRecommendAlbums();

        if (albums != null) {
            return Result.success(albums);
        } else {
            return Result.error("获取推荐专辑失败");
        }
    }
}