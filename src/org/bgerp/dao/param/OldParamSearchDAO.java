package org.bgerp.dao.param;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.bgerp.model.Pageable;
import org.bgerp.util.sql.PreparedQuery;

import ru.bgcrm.dao.CommonDAO;
import ru.bgcrm.model.Page;
import ru.bgcrm.model.param.ParameterSearchedObject;
import ru.bgcrm.util.Utils;

/**
 * Old style parameter value search DAO
 *
 * @author Shamil Vakhitov
 */
@Deprecated
public class OldParamSearchDAO extends CommonDAO {
    public OldParamSearchDAO(Connection con) {
        super(con);
    }

    public static interface Extractor<T> {
        public T extract(ResultSet rs) throws SQLException;
    }

    /**
     * Searches object IDs by list parameter value
     * @param parameterId
     * @param value
     * @return the object IDs
     * @throws Exception
     */
    public Set<Integer> searchObjectByParameterList(int parameterId, int value) throws Exception {
        Set<Integer> result = new HashSet<>();

        try (var pq = new PreparedQuery(con)) {
            pq.addQuery(SQL_SELECT);
            pq.addQuery("list.id AS object_id");
            pq.addQuery(SQL_FROM);
            pq.addQuery(Tables.TABLE_PARAM_LIST);
            pq.addQuery(" AS list ");
            pq.addQuery(SQL_WHERE);
            pq.addQuery("list.param_id=? AND list.value=?");

            pq.addInt(parameterId);
            pq.addInt(value);

            try (var rs = pq.executeQuery()) {
                while (rs.next())
                    result.add(rs.getInt(1));
            }
        }

        return result;
    }

    public <T> void searchObjectListByEmail(String tableName, Extractor<T> extractor,
            Pageable<ParameterSearchedObject<T>> searchResult, List<Integer> emailParamIdList, String email) throws SQLException {
        if (searchResult != null) {
            Page page = searchResult.getPage();
            List<ParameterSearchedObject<T>> list = searchResult.getList();

            StringBuilder query = new StringBuilder();
            String ids = Utils.toString(emailParamIdList);

            query.append(SQL_SELECT);
            query.append("DISTINCT param.param_id, param.value, c.*");
            query.append(SQL_FROM);
            query.append(tableName);
            query.append("AS c ");
            query.append(SQL_INNER_JOIN);
            query.append(Tables.TABLE_PARAM_EMAIL);
            query.append("AS param ON c.id=param.id AND param.value IN (?,?)");
            if (Utils.notBlankString(ids)) {
                query.append(" AND param.param_id IN (");
                query.append(ids);
                query.append(")");
            }
            query.append(" GROUP BY c.id ");
            query.append(SQL_ORDER_BY);
            query.append("c.title");
            query.append(page.getLimitSql());


            String domainName = StringUtils.substringAfter(email, "@");

            PreparedStatement ps = con.prepareStatement(query.toString());
            ps.setString(1, email);
            ps.setString(2, domainName);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ParameterSearchedObject<>(extractor.extract(rs), rs.getInt(1), rs.getString(2)));
            }

            page.setRecordCount(ps);
            ps.close();

        }
    }
}
