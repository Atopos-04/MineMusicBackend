package com.itheima.controller;

import com.itheima.pojo.Playlist;
import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlist")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    /**
     * 获取指定用户的所有歌单
     * GET /api/playlist/list?uid=2
     */
    @GetMapping("/list")
    public Result list(@RequestParam Integer uid) {
        List<Playlist> list = playlistService.findAllByUid(uid);
        // 即使列表为空，也返回成功，数据为 []
        return Result.success(list);
    }

    /**
     * 新建歌单
     * 请求 JSON: {"uid": 2, "name": "我的摇滚歌单", "description": "带感", "type": 1}
     */
    @PostMapping("/add")
    public Result add(@RequestBody Playlist playlist) {
        // 1. 基础校验
        if (playlist.getUid() == null || !StringUtils.hasLength(playlist.getName())) {
            return Result.error("参数不完整");
        }

        // 2. 调用 Service 保存
        try {
            playlistService.add(playlist);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("创建歌单失败");
        }
    }

    /**
     * 删除歌单
     * DELETE /api/playlist/delete/10?uid=2
     */
    @DeleteMapping("/delete/{pid}")
    public Result delete(@PathVariable Integer pid, @RequestParam Integer uid) {
        // 调用 Service 执行级联删除
        return playlistService.deletePlaylist(pid, uid);
    }

    /**
     * 修改歌单信息
     * PUT /api/playlist/update
     * 请求体 JSON: {"pid": 10, "name": "新歌单名", "description": "新描述", "uid": 2}
     */
    @PutMapping("/update")
    public Result update(@RequestBody Playlist playlist) {
        // 调用 service
        return playlistService.updateInfo(
                playlist.getPid(),
                playlist.getName(),
                playlist.getDescription(),
                playlist.getUid()
        );
    }

    /**
     * 获取歌单内的所有歌曲列表
     * GET /api/playlist/songs?pid=1
     */
    @GetMapping("/songs")
    public Result getSongs(@RequestParam Integer pid) {
        // 校验 pid 是否为空
        if (pid == null) {
            return Result.error("歌单ID不能为空");
        }

        List<Song> songs = playlistService.getSongsInPlaylist(pid);
        return Result.success(songs);
    }

    /**
     * 向歌单添加歌曲
     * POST /api/playlist/addSong
     * 参数示例: pid=1, sid=101
     */
    @PostMapping("/addSong")
    public Result addSong(@RequestParam Integer pid, @RequestParam Integer sid) {
        if (pid == null || sid == null) {
            return Result.error("参数不完整");
        }
        return playlistService.addSongToPlaylist(pid, sid);
    }

    /**
     * 从歌单中移除歌曲
     * DELETE /api/playlist/removeSong?pid=1&sid=10
     */
    @DeleteMapping("/removeSong")
    public Result removeSong(@RequestParam Integer pid, @RequestParam Integer sid) {
        if (pid == null || sid == null) {
            return Result.error("参数不完整");
        }
        return playlistService.removeSongFromPlaylist(pid, sid);
    }
}