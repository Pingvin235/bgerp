package org.bgerp.action.admin;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts.action.ActionForward;
import org.bgerp.app.cfg.ConfigMap;
import org.bgerp.app.event.EventProcessor;
import org.bgerp.app.exception.BGException;
import org.bgerp.app.exception.BGMessageException;
import org.bgerp.app.exception.nf.PermissionSetNotFoundException;
import org.bgerp.app.exception.nf.UserGroupNotFoundException;
import org.bgerp.app.exception.nf.UserNotFoundException;
import org.bgerp.cache.UserCache;
import org.bgerp.model.Pageable;
import org.bgerp.util.sql.LikePattern;

import ru.bgcrm.dao.user.UserDAO;
import ru.bgcrm.dao.user.UserGroupDAO;
import ru.bgcrm.dao.user.UserPermsetDAO;
import ru.bgcrm.event.user.UserChangedEvent;
import ru.bgcrm.model.user.Group;
import ru.bgcrm.model.user.PermissionNode;
import ru.bgcrm.model.user.Permset;
import ru.bgcrm.model.user.User;
import ru.bgcrm.model.user.UserGroup;
import ru.bgcrm.servlet.ActionServlet.Action;
import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.PswdUtil.UserPswdUtil;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.SingleConnectionSet;

@Action(path = "/admin/user")
public class UserAction extends org.bgerp.action.base.BaseAction {
    private static final String PATH_JSP = PATH_JSP_ADMIN + "/user";

    public ActionForward permsetList(DynActionForm form, Connection con) throws Exception {
        new UserPermsetDAO(con).searchPermset(new Pageable<>(form),
                LikePattern.SUB.get(form.getParam("filter")));

        return html(con, form, PATH_JSP + "/permset/list.jsp");
    }

    public ActionForward permsetGet(DynActionForm form, Connection con) throws Exception {

        Permset permset = new UserPermsetDAO(con).getPermsetById(form.getId());
        if (permset != null) {
            UserPermsetDAO permsetDao = new UserPermsetDAO(con);
            form.setResponseData("permset", permset);
            form.setResponseData("grantedPermission",
                    PermissionNode.primaryActions(permsetDao.getPermissions(permset.getId())));
        }

        form.setRequestAttribute("permTrees", PermissionNode.getPermissionTrees());

        return html(con, form, PATH_JSP + "/permset/update.jsp");
    }

    public ActionForward permsetUpdate(DynActionForm form, Connection con) throws Exception {
        UserPermsetDAO permsetDAO = new UserPermsetDAO(con);

        int id = form.getId();

        Permset permset = new Permset();
        if (id > 0) {
            permset = permsetDAO.getPermsetById(id);
        }

        if (permset == null) {
            throw new PermissionSetNotFoundException(id);
        }

        permset.setTitle(form.getParam("title", Utils::notBlankString));
        permset.setComment(form.getParam("comment", ""));
        permset.setConfig(form.getParam("permsetConfig", ""));

        permsetDAO.updatePermset(permset);
        Set<String> config = form.getParamValuesStr("permConfig");
        permsetDAO.updatePermissions(form.getParamValuesStr("permAction"), config, permset.getId());

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward permsetDelete(DynActionForm form, Connection con) throws Exception {
        new UserPermsetDAO(con).deletePermset(form.getId());

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward permsetReplacePermissions(DynActionForm form, Connection con) throws Exception {
        new UserPermsetDAO(con).replacePermissions(form.getParamInt("fromId"), form.getId());

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward groupList(DynActionForm form, Connection con) throws SQLException {
        int parentId = form.getParamInt("parentGroupId", 0);

        HttpServletRequest request = form.getHttpRequest();

        request.setAttribute("groupPath", UserCache.getGroupPath(parentId));

        new UserGroupDAO(con).searchGroup(new Pageable<>(form), parentId, LikePattern.SUB.get(form.getParam("filter")));

        int id = form.getParamInt("markGroup", -1);
        if (id > 0) {
            Group group = new UserGroupDAO(con).getGroupById(id);
            if (group != null) {
                request.setAttribute("markGroupString", group.getTitle());
            }
        }

        return html(con, form, PATH_JSP + "/group/list.jsp");
    }

    public ActionForward groupGet(DynActionForm form, Connection con) throws Exception {
        UserGroupDAO groupDAO = new UserGroupDAO(con);

        Group group = groupDAO.getGroupById(form.getId());
        if (group != null) {
            group.setQueueIds(groupDAO.getGroupQueueIds(form.getId()));
            group.setPermsetIds(groupDAO.getGroupPermsetIds(form.getId()));

            form.setResponseData("group", group);
        }

        return html(con, form, PATH_JSP + "/group/update.jsp");
    }

    public ActionForward groupUpdate(DynActionForm form, Connection con) throws Exception {
        UserGroupDAO groupDAO = new UserGroupDAO(con);

        int id = form.getId();

        Group group = new Group();
        if (id > 0) {
            group = groupDAO.getGroupById(id);
        }

        if (group == null) {
            throw new UserGroupNotFoundException(id);
        }

        group.setTitle(form.getParam("title").replace("\"", ""));
        group.setComment(form.getParam("comment"));
        group.setQueueIds(form.getParamValues("queue"));
        group.setPermsetIds(form.getParamValuesList("permset"));
        group.setParentId(Utils.parseInt(form.getParam("parentGroupId")));
        group.setConfig(form.getParam("groupConfig"));

        if (Utils.isBlankString(group.getTitle())) {
            throw new BGMessageException("Title is not specified");
        }

        groupDAO.updateGroup(group);

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward groupDelete(DynActionForm form, Connection con) throws Exception {

        List<User> userInGroupList = new UserDAO(con).getUserList(Collections.singleton(form.getId()));

        if (!userInGroupList.isEmpty()) {
            throw new BGMessageException("Cannot delete the group because it contains users");
        }

        new UserGroupDAO(con).deleteGroup(form.getId());

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward groupInsertMark(DynActionForm form, Connection con) throws Exception {
        int parentId = form.getParamInt("parentGroupId", 0);
        int id = form.getParamInt("markGroup", -1);

        if (id != -1) {
            UserGroupDAO groupDAO = new UserGroupDAO(con);
            Group group = groupDAO.getGroupById(id);

            if (!groupDAO.checkGroup(0, parentId, group.getTitle())) {
                throw new BGMessageException("Such name already exists here");
            }

            if (parentId == id) {
                throw new BGMessageException("Cannot copy to itself");
            }

            group.setParentId(parentId);
            groupDAO.updateGroup(group);
            UserCache.flush(con);
            form.setParam("markGroup", "0");
        }

        return json(con, form);
    }

    public ActionForward userList(DynActionForm form, Connection con) throws Exception {
        Date actualDate = form.getParamDate("date", new Date());

        ConfigMap perm = form.getPermission();
        Set<Integer> groups = form.getParamValues("group");
        String allowOnlyGroups = perm.get("allowOnlyGroups", "");
        Set<Integer> permsets = form.getParamValues("permset");
        int status = form.getParamInt("status", 0);

        if (!(groups != null && groups.size() > 0) && Utils.notBlankString(allowOnlyGroups)) {
            groups = Utils.toIntegerSet(allowOnlyGroups);
        }

        new UserDAO(con).searchUser(new Pageable<>(form), LikePattern.SUB.get(form.getParam("filter")),
                groups, null, actualDate, permsets, status);

        return html(con, form, PATH_JSP + "/user/list.jsp");
    }

    public ActionForward userGet(DynActionForm form, Connection con) throws Exception {
        UserDAO userDAO = new UserDAO(con);

        User user = userDAO.getUser(form.getId());
        if (user != null) {
            form.setResponseData("user", user);
            form.setResponseData("grantedPermission",
                    PermissionNode.primaryActions(userDAO.getPermissions(user.getId())));
            form.setRequestAttribute("userGroupList", userDAO.getUserGroupList(user.getId(), form.getParamDate("date")));
        }

        form.setRequestAttribute("permTrees", PermissionNode.getPermissionTrees());

        return html(con, form, PATH_JSP + "/user/update.jsp");
    }

    public ActionForward userUpdate(DynActionForm form, Connection con) throws Exception {
        UserDAO userDAO = new UserDAO(con);

        int id = form.getId();

        User user = new User();
        if (id > 0) {
            user = userDAO.getUser(id);
            if (user == null) {
                throw new UserNotFoundException(id);
            }
        }

        ConfigMap perm = form.getPermission();

        user.setTitle(form.getParam("title", Utils::notBlankString));
        user.setLogin(form.getParam("login", Utils::notBlankString));
        user.setPassword(form.getParam("pswd", ""));
        user.setStatus(form.getParamInt("status", 0));

        if (!perm.getBoolean("configDisable", false)) {
            user.setConfig(form.getParam("userConfig", ""));
        }
        user.setComment(form.getParam("description", ""));

        String setConfVars = perm.get("setConfigVars");
        if (Utils.notBlankString(setConfVars)) {
            if (id <= 0)
                user.setConfig(user.getConfig() + "\n" + setConfVars.replace(';', '\n'));
        }

        String permsetSet = perm.get("permsetSet", "");
        if (Utils.notBlankString(permsetSet)) {
            if (id <= 0) {
                user.setPermsetIds(Utils.toIntegerList(permsetSet));
            }
        } else {
            user.setPermsetIds(form.getParamValuesList("permset"));
        }

        String groupSet = perm.get("groupSet", "");
        if (Utils.notBlankString(groupSet)) {
            if (id <= 0) {
                user.setGroupIds(Utils.toIntegerSet(groupSet));
            }
        }

        String queueSet = perm.get("queueSet", "");
        if (Utils.notBlankString(queueSet)) {
            if (id <= 0) {
                user.setQueueIds(Utils.toIntegerSet(queueSet));
            }
        } else {
            user.setQueueIds(form.getParamValues("queue"));
        }

        User existingUser = userDAO.getUserByLogin(user.getLogin());
        if (existingUser != null && (id != existingUser.getId())) {
            throw new BGMessageException("Login is already in use by an active user");
        }

        new UserPswdUtil(setup).checkPassword(user.getPassword());

        userDAO.updateUser(user);

        if (!perm.getBoolean("permDisable", false)) {
            userDAO.updatePermissions(form.getParamValuesStr("permAction"),
                    form.getParamValuesStr("permConfig"), user.getId());
        }

        UserCache.flush(con);

        EventProcessor.processEvent(new UserChangedEvent(form, user), new SingleConnectionSet(con));

        form.setResponseData("newUserId", user.getId());

        return json(con, form);
    }

    public ActionForward userDelete(DynActionForm form, Connection con) throws Exception {
        UserDAO userDAO = new UserDAO(con);
        userDAO.deleteUser(form.getId());

        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward userGroupList(DynActionForm form, Connection con) throws Exception {
        ConfigMap perm = form.getPermission();

        String allowOnlyGroups = perm.get("allowOnlyGroups", "");

        if (Utils.notBlankString(allowOnlyGroups)) {
            boolean contains = false;
            Set<Integer> allowOnlyGroupsSet = Utils.toIntegerSet(allowOnlyGroups);

            for (Integer allowGroup : allowOnlyGroupsSet) {
                if (UserCache.getUser(form.getId()).getGroupIds().contains(allowGroup)) {
                    contains = true;
                    break;
                }
            }

            if (!contains) {
                throw new BGException("Viewing this user's groups is prohibited");
            }
        }

        form.setRequestAttribute("userGroupList", UserCache.getUserGroupList(form.getId(), form.getParamDate("date")));

        return html(con, form, PATH_JSP + "/user/update_usergroup.jsp");
    }

    public ActionForward userAddGroup(DynActionForm form, Connection con) throws Exception {
        Date fromDate = form.getParamDate("fromDate");
        Date toDate = form.getParamDate("toDate");

        int groupId = form.getParamInt("group");
        int userId = form.getParamInt("userId", 0);

        if (userId == 0) {
            userId = form.getId();
        }

        addGroup(form, con, fromDate, toDate, groupId, userId);

        return json(con, form);
    }

    public void addGroup(DynActionForm form, Connection con, Date fromDate, Date toDate, int groupId, int userId)
            throws Exception {
        if (groupId <= 0) {
            throw new BGMessageException("Group is not specified");
        }

        if (UserCache.getUserGroup(groupId) == null) {
            throw new UserGroupNotFoundException(groupId);
        }

        ConfigMap perm = form.getPermission();

        String allowOnlyGroups = perm.get("allowOnlyGroups", "");

        if (Utils.notBlankString(allowOnlyGroups)) {
            Set<Integer> allowOnlyGroupsSet = Utils.toIntegerSet(allowOnlyGroups);

            if (!allowOnlyGroupsSet.contains(groupId)) {
                throw new BGMessageException("Adding this group is not allowed");
            }
        }

        UserGroup group = new UserGroup(groupId, fromDate, toDate);
        new UserDAO(con).addUserGroup(userId, group);

        UserCache.flush(con);
    }

    public ActionForward userRemoveGroup(DynActionForm form, Connection con) throws Exception {
        int userId = form.getParamInt("userId", -1);
        int groupId = form.getParamInt("groupId", -1);
        Date dateFrom = form.getParamDate("dateFrom");
        Date dateTo = form.getParamDate("dateTo");

        ConfigMap perm = form.getPermission();

        String allowOnlyGroups = perm.get("allowOnlyGroups", "");

        if (Utils.notBlankString(allowOnlyGroups)) {
            Set<Integer> allowOnlyGroupsSet = Utils.toIntegerSet(allowOnlyGroups);
            if (!allowOnlyGroupsSet.contains(groupId)) {
                throw new BGMessageException("Removing this user group is not allowed");
            }
        }

        new UserDAO(con).removeUserGroup(userId, groupId, dateFrom, dateTo);
        UserCache.flush(con);

        return json(con, form);
    }

    public ActionForward userClosePeriodGroup(DynActionForm form, Connection con) throws Exception {
        int userId = form.getParamInt("userId", -1);
        int groupId = form.getParamInt("groupId", -1);
        Date date = form.getParamDate("date");
        Date dateFrom = form.getParamDate("dateFrom");
        Date dateTo = form.getParamDate("dateTo");

        closeGroup(form, con, userId, groupId, date, dateFrom, dateTo);
        UserCache.flush(con);

        return json(con, form);
    }

    public void closeGroup(DynActionForm form, Connection con, int userId, int groupId, Date date, Date dateFrom,
            Date dateTo) throws Exception {
        if (date == null) {
            throw new BGException("Date must not be empty");
        }

        ConfigMap perm = form.getPermission();
        String allowOnlyGroups = perm.get("allowOnlyGroups", "");

        if (Utils.notBlankString(allowOnlyGroups)) {
            Set<Integer> allowOnlyGroupsSet = Utils.toIntegerSet(allowOnlyGroups);

            if (!allowOnlyGroupsSet.contains(groupId)) {
                throw new BGException("Closing the period for this user's group is prohibited");
            }
        }

        new UserDAO(con).closeUserGroupPeriod(userId, groupId, date, dateFrom, dateTo);
    }

}
