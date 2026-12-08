package sn.isi.biblio.dao;

import java.sql.*;

public interface RowMapper<R> {
    R map(ResultSet rs) throws SQLException;
}
