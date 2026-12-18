package org.bgerp.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bgerp.model.ConfigVersion;
import org.bgerp.model.base.LastMod;
import org.bgerp.model.base.iface.Modified;
import org.bgerp.util.sql.PreparedQuery;

import ru.bgcrm.dao.CommonDAO;
import ru.bgcrm.util.Utils;

public class ConfigVersionDAO extends CommonDAO {
    private static final String TABLE = " config_version ";
    private static final String QUERY_VERSIONS = SQL_SELECT_ALL_FROM + TABLE + SQL_WHERE + "source=?" + SQL_ORDER_BY + "dt DESC";

    public ConfigVersionDAO(Connection con) {
        super(con);
    }

    public List<ConfigVersion> list(String source) throws SQLException {
        var result = new ArrayList<ConfigVersion>();

        try (var pq = new PreparedQuery(con, QUERY_VERSIONS)) {
            var rs = pq.addString(source).executeQuery();
            while (rs.next()) {
                result.add(getFromRs(rs));
            }
        }

        return result;
    }

    /**
     * Adds a new configuration version if config was changed
     * @param modified
     * @throws SQLException
     */
    public void add(Modified modified) throws SQLException {
        LastMod lastMod = modified.getLastMod();

        try (var pq = new PreparedQuery(con, QUERY_VERSIONS + SQL_LIMIT + "1")) {
            var rs = pq.addString(modified.source()).executeQuery();
            if (rs.next()) {
                String lastVersion = getFromRs(rs).getConfig();
                if (lastVersion.equals(lastMod.getConfig())) {
                    // not changed
                    return;
                }
            } else if (Utils.isBlankString(lastMod.getConfig())) {
                // no previous version and config is empty
                return;
            }
        }

        var query = SQL_INSERT_INTO + TABLE + "(source, user_id, config)" + SQL_VALUES_3;
        try (var pq = new PreparedQuery(con, query)) {
            pq.addString(modified.source()).addInt(lastMod.getUserId()).addString(lastMod.getConfig());
            pq.executeInsert();
        }
    }

    public ConfigVersion get(String source, int id) throws SQLException {
        String query = SQL_SELECT_ALL_FROM + TABLE + SQL_WHERE + "source=?" + SQL_AND + "id=?";
        try (var pq = new PreparedQuery(con, query)) {
            var rs = pq.addString(source).addInt(id).executeQuery();
            if (rs.next())
                return getFromRs(rs);
        }
        return null;
    }

    public void delete(String source, Set<Integer> ids) throws SQLException {
        String query = SQL_DELETE_FROM + TABLE + SQL_WHERE + "source=?" + SQL_AND;
        try (var pq = new PreparedQuery(con, query)) {
            pq.addString(source);
            pq.addQuery("id IN (").addQuery(Utils.toString(ids) + ")");
            pq.executeUpdate();
        }
    }

    private ConfigVersion getFromRs(ResultSet rs) throws SQLException {
        var result = new ConfigVersion();

        result.setId(rs.getInt("id"));
        result.setTime(rs.getTimestamp("dt"));
        result.setUserId(rs.getInt("user_id"));
        result.setConfig(rs.getString("config"));

        return result;
    }
}
