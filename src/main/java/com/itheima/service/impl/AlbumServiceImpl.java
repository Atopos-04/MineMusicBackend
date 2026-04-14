package com.itheima.service.impl;

import com.itheima.mapper.AlbumMapper;
import com.itheima.mapper.SongMapper;
import com.itheima.pojo.Album;
import com.itheima.pojo.Result;
import com.itheima.service.AlbumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlbumServiceImpl implements AlbumService {

    @Autowired
    private AlbumMapper albumMapper;

    @Override
    public void add(Album album) {
        albumMapper.insert(album);
    }

    @Override
    public List<Album> findByAid(Integer aid) {
        return albumMapper.findByAid(aid);
    }

    @Autowired
    private SongMapper songMapper; // 假设你已有 SongMapper 处理歌曲删除

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteAlbum(Integer alid, Integer aid) {
        // 1. 检查专辑是否存在
        Album album = albumMapper.getByAlid(alid);
        if (album == null) {
            return Result.error("专辑不存在");
        }

        // 2. 权限校验：确保这个专辑确实属于这位歌手
        if (!album.getAid().equals(aid)) {
            return Result.error("操作非法：专辑与歌手不匹配");
        }

        // 3. 先清理关联：删除该专辑下的所有歌曲（或取消关联）
        // SQL: delete from song where alid = #{alid}
        songMapper.deleteByAlid(alid);

        // 4. 执行删除专辑
        int rows = albumMapper.deleteByAlid(alid, aid);

        if (rows > 0) {
            return Result.success(null);
        }
        return Result.error("删除失败");
    }

    @Override
    public Album getById(Integer alid) {
        return albumMapper.findById(alid);
    }

    @Override
    public List<Album> getRecommendAlbums() {
        return albumMapper.getLatestAlbums();
    }
}