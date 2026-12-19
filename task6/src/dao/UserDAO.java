package dao;

import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public List<User> findAll() throws SQLException {
        String sql = "SELECT User_id, Username, Full_name, Email_address FROM `user` ORDER BY User_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("User_id"),
                        rs.getString("Username"),
                        rs.getString("Full_name"),
                        rs.getString("Email_address")
                ));
            }
        }
        return users;
    }
}
