<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<ui:menu-group title="${l.l('Dispatches')}">
	<ui:menu-item title="${l.l('Dispatches')}" href="dispatch"
		action="/user/plugin/dispatch/dispatch:dispatchList" />

	<ui:menu-item title="${l.l('Dispatch messages')}" href="dispatch/message"
		action="/user/plugin/dispatch/dispatch:messageList" />
</ui:menu-group>