package org.example.stores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EntryDao {

    public void insert(ValutEntry entry,byte[] passwordBlob) {
        String sql="INSERT INTO entries (title,username,password_blob,url,note,created_at,updated_at) VALUES (?,?,?,?,?,?,?)";
        try(Connection conn=DatabaseManager.getConnection()){
            PreparedStatement pstmt=conn.prepareStatement(sql);
            pstmt.setString(1,entry.getTitle());
            pstmt.setString(2,entry.getUsername());
            pstmt.setBytes(3,passwordBlob);
            pstmt.setString(4,entry.getUrl());
            pstmt.setString(5,entry.getNote());
            pstmt.setLong(6,entry.getCreatedAt());
            pstmt.setLong(7,entry.getUpdatedAt());
            pstmt.executeUpdate();

        }catch (Exception e){
            throw new RuntimeException("插入条目失败",e);

        }
    }

    public List<ValutEntry> findAll() {
        String sql="SELECT * FROM entries";
        List<ValutEntry> list=new ArrayList<>();
        try(Connection conn=DatabaseManager.getConnection(); PreparedStatement pstmt=conn.prepareStatement(sql);
            ResultSet rs=pstmt.executeQuery()){
            while(rs.next())
            {
                ValutEntry entry=new ValutEntry();
                entry.setId(rs.getLong("id"));
                entry.setTitle(rs.getString("title"));
                entry.setUsername(rs.getString("username"));
                entry.setUrl(rs.getString("url"));
                entry.setNote(rs.getString("note"));
                entry.setCreatedAt(rs.getLong("created_at"));
                entry.setUpdatedAt(rs.getLong("updated_at"));
                list.add(entry);

            }

        }catch (Exception e){
            throw new RuntimeException("查询所有条目失败",e);
        }
        return list;

    }

    public byte[] findPasswordBlobById(long id) {
        String sql="SELECT password_blob FROM entries WHERE id=?";
        try(Connection conn=DatabaseManager.getConnection(); PreparedStatement pstmt=conn.prepareStatement(sql);)
        {
            pstmt.setLong(1,id);
            try (ResultSet rs=pstmt.executeQuery()){
                if(rs.next())
                {
                    return rs.getBytes("password_blob");
                }
                return null;
            }

        }
        catch (Exception e){
            throw new RuntimeException("查询密码失败",e);
        }

    }

    public void deleteById(long id) {
        String sql="DELETE FROM entries WHERE id=?";
        try(Connection conn=DatabaseManager.getConnection(); PreparedStatement pstmt=conn.prepareStatement(sql);)
        {
            pstmt.setLong(1,id);
            pstmt.executeUpdate();
        }
        catch (Exception e){
            throw new RuntimeException("删除条目失败",e);
        }
    }


}
