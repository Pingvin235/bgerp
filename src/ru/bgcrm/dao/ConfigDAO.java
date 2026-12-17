package ru.bgcrm.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.collections4.CollectionUtils;
import org.bgerp.dao.ModifiedHelper;
import org.bgerp.model.Pageable;
import org.bgerp.util.sql.PreparedQuery;

import ru.bgcrm.model.Config;
import ru.bgcrm.model.Page;
import ru.bgcrm.model.Pair;
import ru.bgcrm.util.Utils;

/**
 * Main configuration DAO
 *
 * @author Shamil Vakhitov
 */
public class ConfigDAO extends CommonDAO {
    private static final String TABLE_CONFIG_GLOBAL = " config_global ";

    public ConfigDAO(Connection con) {
        super(con);
    }

    public void search(Pageable<Config> result, Set<Integer> allowedConfigIds, String filterLike) throws SQLException {
        Page page = result.getPage();

        StringBuilder query = new StringBuilder(SQL_SELECT_COUNT_ROWS + "*" + SQL_FROM + TABLE_CONFIG_GLOBAL + SQL_WHERE + "1>0");
        if (CollectionUtils.isNotEmpty(allowedConfigIds)) {
            query.append(SQL_AND + "id IN (");
            query.append(Utils.toString(allowedConfigIds));
            query.append(")");
        }
        if (Utils.notBlankString(filterLike)) {
            query.append(SQL_AND + "data LIKE '");
            query.append(filterLike);
            query.append("' ");
        }
        query.append(SQL_ORDER_BY + "title");
        query.append(page.getLimitSql());

        List<Config> list = result.getList();

        try (var ps = con.prepareStatement(query.toString())) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(getFromRs(rs));
            }

            page.setRecordCount(ps);
        }
    }

    public Config get(int id) throws SQLException {
        Config result = null;

        String query =  SQL_SELECT_ALL_FROM + TABLE_CONFIG_GLOBAL + SQL_WHERE + "id=?";

        try (var ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                result = getFromRs(rs);
                ModifiedHelper.setLastMod(result, rs);
            }
        }

        return result;
    }

    public Config getActive() throws SQLException {
        Config result = null;

        String query = SQL_SELECT_ALL_FROM + TABLE_CONFIG_GLOBAL + SQL_WHERE + "active";
        try (var ps = con.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                result = getFromRs(rs);
            }
        }

        return result;
    }

    public void setActive(int id) throws SQLException {
        var active = getActive();
        if (active == null || active.getId() != id) {
            String query = SQL_UPDATE + TABLE_CONFIG_GLOBAL + SQL_SET + "active=false";
            try (var ps = con.prepareStatement(query)) {
                ps.executeUpdate();
            }

            query = SQL_UPDATE + TABLE_CONFIG_GLOBAL + SQL_SET + "active=true" + SQL_WHERE + "id=?";
            try (var ps = con.prepareStatement(query)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    public void update(Config config) throws SQLException {
        boolean insert = config.getId() <= 0;
        try (var pq = new PreparedQuery(con)) {
            pq.addQuery(insert ? SQL_INSERT_INTO : SQL_UPDATE);
            pq.addQuery(TABLE_CONFIG_GLOBAL + SQL_SET + "title=?, data=?, parent_id=?, " + ModifiedHelper.COLUMNS);

            pq.addString(config.getTitle());
            pq.addString(config.getData());
            pq.addInt(config.getParentId());
            ModifiedHelper.setLastModFields(pq, config);

            if (insert) {
                config.setId(pq.executeInsert());
            } else {
                pq.addQuery(SQL_WHERE + "id=?");
                pq.addInt(config.getId());
                pq.executeUpdate();
            }
        }
    }

    /**
     * Selects included configurations
     * @param parentId the parent config ID
     * @return map with key {@link Config#getId()}
     * @throws SQLException
     */
    public Map<Integer, Pair<String, String>> getIncludes(int parentId) throws SQLException {
        var result = new TreeMap<Integer, Pair<String, String>>();

        String query = SQL_SELECT_ALL_FROM + TABLE_CONFIG_GLOBAL + SQL_WHERE + "parent_id=?";
        var ps = con.prepareStatement(query);
        ps.setInt(1, parentId);

        try (var rs = ps.executeQuery()) {
            while (rs.next()) {
                var config = getFromRs(rs);
                result.put(config.getId(), new Pair<>(config.source(), config.getData()));
            }
        }

        return result;
    }

    /**
     * Deletes INACTIVE configuration by ID
     * @param id the ID
     * @throws SQLException
     */
    public void delete(int id) throws SQLException {
        String query =  SQL_DELETE_FROM + TABLE_CONFIG_GLOBAL + SQL_WHERE + "NOT(active) AND id=?";
        try (var ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Config getFromRs(ResultSet rs) throws SQLException {
        Config config = new Config();
        config.setId(rs.getInt("id"));
        config.setParentId(rs.getInt("parent_id"));
        config.setTitle(rs.getString("title"));
        config.setData(rs.getString("data"));
        config.setActive(rs.getBoolean("active"));
        return config;
    }
}