package org.bgerp.cache;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bgerp.app.cfg.Preferences;
import org.bgerp.app.cfg.Setup;
import org.bgerp.app.event.EventProcessor;
import org.bgerp.model.base.IdTitle;
import org.bgerp.util.Log;

import org.bgerp.app.exception.nf.ProcessTypeNotFoundException;
import ru.bgcrm.dao.ConfigDAO;
import ru.bgcrm.dao.process.ProcessTypeDAO;
import ru.bgcrm.dao.process.StatusDAO;
import ru.bgcrm.event.SetupChangedEvent;
import ru.bgcrm.model.process.ProcessType;
import ru.bgcrm.model.process.Status;
import ru.bgcrm.util.Utils;

/**
 * In-memory process types cache
 *
 * @author Shamil Vakhitov
 */
public class ProcessTypeCache extends Cache<ProcessTypeCache> {
    private static final Log log = Log.getLog();

    private static final CacheHolder<ProcessTypeCache> HOLDER = new CacheHolder<>(new ProcessTypeCache());

    public static Map<Integer, ProcessType> getProcessTypeMap() {
        return HOLDER.getInstance().typeMap;
    }

    /**
     * Retrieves process type object
     * @param id ID
     * @return type instance or {@code null}
     */
    public static ProcessType getProcessType(int id) {
        return HOLDER.getInstance().typeMap.get(id);
    }

    /**
     * Gets process type by ID
     * @param id ID
     * @return the process type
     * @throws ProcessTypeNotFoundException
     */
    public static ProcessType getProcessTypeOrThrow(int id) throws ProcessTypeNotFoundException {
        var result = getProcessType(id);
        if (result == null)
            throw new ProcessTypeNotFoundException(id);
        return result;
    }

    /**
     * Retrieves process type object null-safe
     * @param id ID
     * @return type instance or mock object with a title, generated out of {@code id}
     */
    public static ProcessType getProcessTypeSafe(int id) {
        return Utils.maskNull(getProcessType(id), new ProcessType(id, IdTitle.unknown(id)));
    }

    public static ProcessType getTypeTreeRoot() {
        return HOLDER.getInstance().typeTreeRoot;
    }

    public static List<ProcessType> getTypeList() {
        return HOLDER.getInstance().typeList;
    }

    public static List<Status> getStatusList() {
        return HOLDER.getInstance().statusList;
    }

    public static Map<Integer, Status> getStatusMap() {
        return HOLDER.getInstance().statusMap;
    }

    public static Status getStatusSafe(int statusId) {
        return Utils.maskNull(getStatusMap().get(statusId), new Status(statusId, IdTitle.unknown(statusId)));
    }

    public static List<ProcessType> getTypePath(int id) {
        List<ProcessType> result = new ArrayList<>();

        ProcessType type = new ProcessType();
        type.setParentId(id);

        while (type.getParentId() != 0) {
            final int parentId = type.getParentId();

            type = HOLDER.getInstance().typeMap.get(parentId);
            if (type == null) {
                type = new ProcessType();
                type.setTitle(IdTitle.unknown(parentId));
            }
            result.add(0, type);
        }

        return result;
    }

    public static void flush(Connection con) {
        HOLDER.flush(con);
    }

    // end of static

    private List<ProcessType> typeList;
    private Map<Integer, ProcessType> typeMap;

    private ProcessType typeTreeRoot;
    private List<Status> statusList;
    private Map<Integer, Status> statusMap;

    @Override
    protected ProcessTypeCache newInstance() {
        ProcessTypeCache result = new ProcessTypeCache();

        try (var con = Setup.getSetup().getDBConnectionFromPool()) {
            ConfigDAO configDao = new ConfigDAO(con);
            ProcessTypeDAO typeDAO = new ProcessTypeDAO(con);

            result.typeList = typeDAO.getFullProcessTypeList();
            result.typeMap = new HashMap<>();

            for (ProcessType type : result.typeList) {
                if (!type.isUseParentProperties())
                    type.getProperties().setConfigMap(
                            Preferences.processIncludes(configDao, type.getProperties().source(), type.getProperties().getConfig(), false));
                result.typeMap.put(type.getId(), type);
            }

            result.typeTreeRoot = getTypeTreeRoot(result.typeList);

            result.statusList = new StatusDAO(con).getStatusList();
            result.statusMap = new HashMap<>();
            for (Status status : result.statusList)
                result.statusMap.put(status.getId(), status);
        } catch (Exception e) {
            log.error(e);
        }

        // because process type configurations may include global configs
        EventProcessor.subscribe((conSet, e) -> {
            ProcessTypeCache.flush(null);
        }, SetupChangedEvent.class);

        return result;
    }

    private ProcessType getTypeTreeRoot(List<ProcessType> types) {
        ProcessType result = new ProcessType();
        result.setId(0);

        result.setChildren(types.stream().filter(type -> type.getParentId() <= 0).toList());

        return result;
    }
}
