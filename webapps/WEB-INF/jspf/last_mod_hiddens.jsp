<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<input type="hidden" name="lastModUserId" value="${modified.lastMod.userId}"/>
<input type="hidden" name="lastModTime" value="${tu.format(modified.lastMod.time, 'yyyy-MM-dd HH:mm:ss')}"/>