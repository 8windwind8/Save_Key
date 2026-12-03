package org.example.stores;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MetaDao {
    public  boolean hasMeta()
    {
        String sql = "SELECT COUNT(*) FROM vault_meta WHERE id = 1";
        try(Connection conn=DatabaseManager.getConnection(); PreparedStatement pstmt=conn.prepareStatement(sql); ResultSet rs=pstmt.executeQuery())
        {
            if(rs.next())
            {
                return rs.getInt(1) > 0;
            }

        }catch (Exception e)
        {
            throw new RuntimeException("数据库启动失败",e);
        }
        return false;
    }

    public void saveMeta(byte[] salt,byte[] verifier)
    {
        String sql = "INSERT INTO vault_meta (id, salt, verifier) VALUES (1, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBytes(1, salt);
            pstmt.setBytes(2, verifier);
            pstmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("保存元数据失败", e);
        }

    }

    public static class MetaData {
        public final byte[] salt;
        public final byte[] verifier;

        public MetaData(byte[] salt, byte[] verifier) {
            this.salt = salt;
            this.verifier = verifier;
        }
    }


    public MetaData loadMeta() {
        String sql = "SELECT salt, verifier FROM vault_meta WHERE id = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                byte[] salt = rs.getBytes("salt");
                byte[] verifier = rs.getBytes("verifier");
                return new MetaData(salt, verifier);
            }
            return null;

        } catch (Exception e) {
            throw new RuntimeException("读取元数据失败", e);
        }
    }






}
