package com.itheima.service.impl;

import com.itheima.mapper.PlaylistMapper;
import com.itheima.mapper.PlaylistSongMapper;
import com.itheima.mapper.SongMapper;
import com.itheima.pojo.Playlist;
import com.itheima.pojo.Result;
import com.itheima.pojo.Song;
import com.itheima.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class PlaylistServiceImpl implements PlaylistService {

    @Autowired
    private PlaylistMapper playlistMapper;

    @Autowired
    private PlaylistSongMapper playlistSongMapper;

    /**
     * 获取用户所有歌单
     */
    @Override
    public List<Playlist> findAllByUid(Integer uid) {
        return playlistMapper.findByUid(uid);
    }

    /**
     * 添加新歌单
     */
    @Override
    public void add(Playlist playlist) {
        // 设置初始播放次数为 0
        playlist.setPlayCount(0);
        // 如果未指定类型，默认为自建歌单 (1)
        if (playlist.getType() == null) {
            playlist.setType(1);
        }
        playlistMapper.insert(playlist);
    }

    /**
     * 删除歌单（级联删除关联歌曲）
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务，保证多表操作原子性
    public Result deletePlaylist(Integer pid, Integer uid) {
        // 1. 根据pid查询歌单详情
        Playlist playlist = playlistMapper.getByPid(pid);

        // 2. 校验歌单是否存在
        if (playlist == null) {
            return Result.error("歌单不存在");
        }

        // 3. 校验权限：非管理员且不是自己的歌单不能删
        // 注意：这里默认逻辑是仅限本人删除，如需管理员删除可根据 user.role 扩展
        if (!playlist.getUid().equals(uid)) {
            return Result.error("无权删除他人歌单");
        }

        // 4. 保护逻辑：禁止删除“我喜欢的音乐”(type=0)
        if (playlist.getType() == 0) {
            return Result.error("默认歌单不可删除");
        }

        // 5. 先删除中间表 playlist_song 中的歌曲关联记录
        playlistSongMapper.deleteByPid(pid);

        // 6. 再删除歌单主表 playlist 中的记录
        int rows = playlistMapper.deleteByPid(pid, uid);

        if (rows > 0) {
            return Result.success(null);
        } else {
            return Result.error("删除失败");
        }
    }

    @Override
    public Result updateInfo(Integer pid, String name, String description, Integer uid) {
        // 1. 基础校验：名称不能为空
        if (name == null || name.trim().isEmpty()) {
            return Result.error("歌单名称不能为空");
        }

        // 2. 权限校验：先查出该歌单，看是否属于当前用户
        Playlist playlist = playlistMapper.getByPid(pid);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        if (!playlist.getUid().equals(uid)) {
            return Result.error("无权修改他人歌单");
        }

        // 3. 执行更新
        int rows = playlistMapper.updateInfo(pid, name, description, uid);

        if (rows > 0) {
            return Result.success(null);
        }
        return Result.error("修改失败");
    }

    @Autowired
    private SongMapper songMapper;

    @Override
    public List<Song> getSongsInPlaylist(Integer pid) {
        // 直接调用 SongMapper 的关联查询
        return songMapper.findSongsByPid(pid);
    }

    @Override
    public Result addSongToPlaylist(Integer pid, Integer sid) {
        // 1. 检查是否已经存在（防止重复添加提示）
        int count = playlistSongMapper.countByPidAndSid(pid, sid);
        if (count > 0) {
            return Result.error("歌曲已在歌单中");
        }

        // 2. 执行插入
        int rows = playlistSongMapper.insert(pid, sid);

        if (rows > 0) {
            return Result.success(null);
        }
        return Result.error("添加失败");
    }

    @Override
    public Result removeSongFromPlaylist(Integer pid, Integer sid) {
        // 1. 权限校验：先查询歌单信息
        Playlist playlist = playlistMapper.getByPid(pid);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }

        // 假设当前登录用户 ID 已通过参数或 ThreadLocal 获取，这里进行比对
        // if (!playlist.getUid().equals(currentUid)) { return Result.error("无权操作他人歌单"); }

        // 2. 执行移除操作
        int rows = playlistSongMapper.deleteRelation(pid, sid);

        if (rows > 0) {
            return Result.success(null);
        }
        return Result.error("移除失败，歌曲可能不在该歌单中");
    }
}