<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="uiid" value="${u:uiid()}"/>

<c:set var="showCode" value="$$.ajax.load($('#${uiid}'), $('#${uiid}').parent());"/>

<c:url var="urlGet" value="/user/plugin/dispatch/dispatch.do">
	<c:param name="method" value="dispatchGet"/>
	<c:param name="returnUrl" value="${form.requestUrl}"/>
</c:url>

<html:form action="/user/plugin/dispatch/dispatch" styleClass="in-mr1 in-mb1" styleId="${uiid}" style="vertical-align: middle;">
	<input type="hidden" name="method" value="dispatchList"/>

	<ui:button type="add" onclick="$$.ajax.load('${urlGet}', $('#${uiid}').parent())"/>

	<ui:page-control/>
</html:form>

<table class="data hl">
	<tr>
		<td width="30">&#160;</td>
		<td width="30">ID</td>
		<td>${l.l('Title')}</td>
		<td>${l.l('Comment')}</td>
		<td>${l.l('Subscribers')}</td>
	</tr>
	<c:forEach var="item" items="${frd.list}">
		<tr>
			<c:url var="urlEdit" value="${urlGet}">
				<c:param name="id" value="${item.id}"/>
			</c:url>
			<c:url var="urlDelete" value="/user/plugin/dispatch/dispatch.do">
				<c:param name="method" value="dispatchDelete"/>
				<c:param name="id" value="${item.id}"/>
			</c:url>

			<td nowrap="nowrap">
				<ui:button type="edit" styleClass="btn-small" onclick="$$.ajax.load('${urlEdit}', $('#${uiid}').parent())"/>
				<ui:button type="del" styleClass="btn-small" onclick="$$.ajax.post('${urlDelete}').done(() => { ${showCode} })"/>
			</td>
			<td>${item.id}</td>
			<td>${item.title}</td>
			<td>${item.comment}</td>
			<td>${item.accountCount}</td>
		</tr>
	</c:forEach>
</table>

<shell:title text="${l.l('Dispatches')}"/>
<shell:state help="plugin/dispatch/index.html#usage"/>
