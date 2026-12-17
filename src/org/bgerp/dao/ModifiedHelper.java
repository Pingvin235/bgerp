package org.bgerp.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.bgerp.model.base.LastMod;
import org.bgerp.model.base.iface.Modified;
import org.bgerp.util.TimeConvert;
import org.bgerp.util.sql.PreparedQuery;

/**
 * Last modification helper
 *
 * @author Shamil Vakhitov
 */
public class ModifiedHelper {
    public static final String COLUMNS = "last_modify_user_id=?, last_modify_dt=?";

    public static final void setLastModFields(PreparedStatement ps, int pos1, int pos2, Modified modified) throws SQLException {
        LastMod lm = modified.getLastMod();
        ps.setInt(pos1, lm.getUserId());
        ps.setTimestamp(pos2, TimeConvert.toTimestamp(lm.getTime()));
    }

    public static final void setLastModFields(PreparedQuery pq, Modified modified) throws SQLException {
        LastMod lm = modified.getLastMod();
        pq.addInt(lm.getUserId());
        pq.addTimestamp(TimeConvert.toTimestamp(lm.getTime()));
    }

    public static LastMod getLastMod(ResultSet rs) throws SQLException {
        LastMod result = new LastMod();

        result.setUserId(rs.getInt("last_modify_user_id"));
        result.setTime(rs.getTimestamp("last_modify_dt"));

        return result;
    }

    public static void setLastMod(Modified modified, ResultSet rs) throws SQLException {
        modified.setLastMod(getLastMod(rs));
    }
}
