package com.itheima.controller;

import com.itheima.mapper.AlbumMapper;
import com.itheima.pojo.Album;
import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.pojo.SongDetailDTO;
import com.itheima.service.SongService;
import com.itheima.utils.AliOssUtil;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/song")
public class SongController {

    @Autowired
    private SongService songService;
    @Autowired
    private AlbumMapper albumMapper;
    /**
     * 获取专辑下的所有歌曲
     * GET /api/song/albumSongs?alid=2
     */
    @GetMapping("/albumSongs")
    public Result getAlbumSongs(@RequestParam Integer alid) {
        if (alid == null) {
            return Result.error("专辑ID不能为空");
        }

        List<Song> songs = songService.getSongsByAlid(alid);
        return Result.success(songs);
    }

    /**
     * 添加歌曲接口
     * 接收方式：multipart/form-data
     */
    @PostMapping("/add")
    public Result addSong(
            @RequestParam("musicFile") MultipartFile musicFile, // 歌曲音频
            @RequestParam("lrcFile") MultipartFile lrcFile,     // 歌词文件
            @RequestParam(value = "mvFile", required = false) MultipartFile mvFile, // MV视频(可选)
            Integer alid,
            Integer aid,
            String title,
            String duration
    ) {
        try {
            // 1. 获取专辑封面 URL 设为歌曲封面
            Album album = albumMapper.getByAlid(alid);
            String albumCover = (album != null) ? album.getCover() : null;

            // 2. 上传音频文件到 OSS
            String musicName = "songs/" + UUID.randomUUID() + "_" + musicFile.getOriginalFilename();
            String musicUrl = AliOssUtil.upload(musicFile.getBytes(), musicName);

            // 3. 上传 MV 文件到 OSS (如果存在)
            String mvUrl = null;
            if (mvFile != null && !mvFile.isEmpty()) {
                String mvName = "mvs/" + UUID.randomUUID() + "_" + mvFile.getOriginalFilename();
                mvUrl = AliOssUtil.upload(mvFile.getBytes(), mvName);
            }

            // 4. 【核心】解析歌词文件为字符串
            // 使用 UTF-8 编码读取字节流并转换为 String
            String lyricContent = new String(lrcFile.getBytes(), StandardCharsets.UTF_8);

            // 5. 封装对象并保存
            Song song = new Song();
            song.setTitle(title);
            song.setAid(aid);
            song.setAlid(alid);
            song.setDuration(duration);
            song.setCover(albumCover); // 设置为专辑封面
            song.setUrl(musicUrl);
            song.setMvUrl(mvUrl);
            song.setLyric(lyricContent); // 存储解析后的字符串

            songService.add(song);

            return Result.success(song);
        } catch (Exception e) {
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 从指定专辑中删除歌曲
     * DELETE /api/song/delete/10?aid=1&alid=5
     */
    @DeleteMapping("/delete/{sid}")
    public Result delete(@PathVariable Integer sid,
                         @RequestParam Integer aid,
                         @RequestParam Integer alid) {
        return songService.deleteSong(sid, aid, alid);
    }

    /**
     * 根据歌曲ID获取详情（用于获取mvUrl等）
     */
//    @GetMapping("/detail/{sid}")
//    public Result getSongDetail(@PathVariable Integer sid) {
//        // 建议在 Service 中封装，如果涉及到多表关联（如获取歌手名）
//        Song song = songService.getById(sid);
//        if (song != null) {
//            return Result.success(song);
//        } else {
//            return Result.error("未找到该歌曲信息");
//        }
//    }

//    @GetMapping("/detail")
//    public Map<String, Object> getSongDetail(
//            @RequestParam Integer sid,
//            @RequestHeader("token") String token) {
//
//        // 此处通常会有 token 校验逻辑，这里省略
//
//        Song song = songService.getSongDetail(sid);
//
//        Map<String, Object> response = new HashMap<>();
//        if (song != null) {
//            response.put("code", 1);
//            response.put("data", song);
//            response.put("msg", "success");
//        } else {
//            response.put("code", 0);
//            response.put("msg", "歌曲不存在");
//        }
//
//        return response;
//    }
    /**
     * 获取歌曲详情信息
     * @param sid 歌曲ID
     * @return 包含歌曲、专辑、歌手信息的 DTO
     */
    @GetMapping("/detail")
    public Result getDetail(@RequestParam Integer sid) {
        // 直接执行业务逻辑，拦截器已处理 Token 校验
        SongDetailDTO detail = songService.getSongDetail(sid);

        if (detail != null) {
            return Result.success(detail);
        } else {
            return Result.error("未找到相关歌曲信息");
        }
    }


    @PostMapping("/updatePlayCount/{sid}")
    public Result updatePlayCount(@PathVariable Integer sid) {
        songService.updatePlayCount(sid);
        Song song = songService.getById(sid);
        return Result.success(song);
    }

    @GetMapping("/cover")
    public Result getCover(@RequestParam Integer sid) {
        String coverUrl = songService.getCoverUrlBySid(sid);
        if (coverUrl != null) {
            return Result.success(coverUrl);
        } else {
            return Result.error("未找到该歌曲封面");
        }
    }

    /**
     * 获取我订阅的专辑中最新的10首歌曲
     */
    @GetMapping("/latest-subscribed")
    public Result getLatestSubscribed(@RequestHeader("token") String token) {
        // 1. 从 Token 中解析出 uid
        Integer uid = JwtUtils.getUserId(token);

        // 2. 调用服务获取数据
        List<Song> songs = songService.getLatestSubscribedSongs(uid);

        // 3. 返回结果
        return Result.success(songs);
    }

    /**
     * 获取我关注的歌手最新发表的10首歌曲
     */
    @GetMapping("/artist-latest")
    public Result getArtistLatestSongs(@RequestHeader("token") String token) {
        // 使用你已经修复好的 JwtUtils 获取 uid
        Integer uid = JwtUtils.getUserId(token);
        List<Song> songs = songService.getLatestSongsBySubscribedArtists(uid);

        return Result.success(songs);
    }

    /**
     * 获取MV相关推荐接口
     * 请求路径示例: GET /api/song/mv/recommend?sid=1
     */
    @GetMapping("/mv/recommend")
    public Result getMvRecommend(@RequestParam Integer sid) {
        List<Song> recommendations = songService.getRelatedMvList(sid);
        return Result.success(recommendations);
    }
}