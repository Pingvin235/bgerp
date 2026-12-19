<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="allowedEdit" value="${ctxUser.checkPerm('${form.requestURI}:entityGet')}"/>
<c:set var="allowedDelete" value="${ctxUser.checkPerm('${form.requestURI}:entityDelete')}"/>
<c:set var="allowedChange" value="${allowedEdit or allowedDelete}"/>

<html:form action="${form.requestURI}">
	<html:hidden property="method"/>
	<c:if test="${allowedEdit}">
		<c:url var="url" value="${form.requestURI}">
			<c:param name="method" value="entityGet"/>
			<c:param name="returnUrl" value="${form.requestUrl}"/>
		</c:url>
		<ui:button type="add" styleClass="mr1" onclick="$$.ajax.load('${url}', $(this.form).parent(), {control: this})"/>
	</c:if>
	<ui:input-text name="filter" value="${form.param.filter}" onChange="$$.ajax.load(this.form, $(this.form).parent())"/>
	<ui:page-control/>
</html:form>

<table class="data hl mt1">
	<tr>
		<c:if test="${allowedChange}">
			<td width="1em"></td>
		</c:if>
		<td width="30em">ID</td>
		<td width="100%">Title</td>
	</tr>
	<c:forEach var="item" items="${frd.list}">
		<tr>
			<c:if test="${allowedChange}">
				<td class="nowrap">
					<c:if test="${allowedEdit}">
						<c:url var="url" value="${form.requestURI}">
							<c:param name="method" value="entityGet"/>
							<c:param name="returnUrl" value="${form.requestUrl}"/>
							<c:param name="id" value="${item.id}"/>
						</c:url>
						<ui:button type="edit" styleClass="btn-small" onclick="$$.ajax.load('${url}', $(this).closest('table').parent(), {control: this})"/>
					</c:if>
					<c:if test="${allowedDelete}">
						<c:url var="url" value="${form.requestURI}">
							<c:param name="method" value="entityDelete"/>
							<c:param name="id" value="${item.id}"/>
						</c:url>
						<ui:button type="del" styleClass="btn-small ml05" onclick="$$.ajax.post('${url}', {control: this}).done(() => $$.ajax.load('${form.requestUrl}', $(this).closest('table').parent()))"/>
					</c:if>
				</td>
			</c:if>
			<td>${item.id}</td>
			<td>${item.title}</td>
		</tr>
	</c:forEach>
</table>