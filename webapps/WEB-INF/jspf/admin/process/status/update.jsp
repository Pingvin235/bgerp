<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="status" value="${frd.status}"/>

<html:form action="/admin/process" styleClass="center500">
	<input type="hidden" name="method" value="statusUpdate"/>

	<h2>ID</h2>
	<input type="text" name="id" value="${form.param['id']}" disabled="disabled" style="width: 100%;"/>

	<h2>${l.l('Title')}</h2>
	<html:text property="title" style="width: 100%" value="${status.title}"/>

	<h2>${l.l('Position')}</h2>
	<html:text property="pos" style="width: 100%" value="${status.pos}"/>
	<div class="hint">${l.l('Position of status in various lists')}.</div>

	<ui:form-ok-cancel styleClass="mt1"/>
</html:form>

<shell:state text="${l.l('Editor')}" help="kernel/process#setup-status"/>