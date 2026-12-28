<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="uiidForm" value="${u:uiid()}"/>

<c:set var="uiidHeightSample" value="${u:uiid()}"/>
<c:set var="uiidHeightTo" value="${u:uiid()}"/>

<c:set var="typeChangedScript">
	$$.param.editorTypeChanged('${uiidForm}', '${uiidHeightSample}', '${uiidHeightTo}');
</c:set>

<%@ include file="/WEB-INF/jspf/admin/directory/directory.jsp"%>

<c:set var="parameter" value="${frd.parameter}"/>

<html:form action="/admin/directory" styleClass="center1020" styleId="${uiidForm}">
	<input type="hidden" name="method" value="parameterUpdate"/>
	<html:hidden property="directoryId"/>

	<div class="in-inline-block in-pr1 in-va-top">
		<div style="width: 50%;">
			<h2>ID</h2>
			<input type="text" name="id" value="${form.id}" disabled="disabled" style="width: 100%;"/>

			<div id="${uiidHeightSample}">
				<h2>${l.l('Title')}</h2>
				<input type="text" name="title" style="width: 100%" value="${u.escapeXml( parameter.title )}"/>

				<h2>${l.l('Type')}</h2>
				<c:choose>
					<c:when test="${form.id ne '-1'}">
						<input type="text" name="type" value="${parameter.type}" disabled="disabled" style="width: 100%;"/>
					</c:when>
					<c:otherwise>
						<ui:combo-single name="type" list="<%=ru.bgcrm.model.param.Parameter.TYPES%>" styleClass="w100p" onChange="${typeChangedScript}"/>
					</c:otherwise>
				</c:choose>

				<div id="listValues">
					<h2>${l.l('Values')}</h2>

					<textarea name="listValues" rows="30" style="width: 100%; resize:none;" wrap="off">${parameter.valuesConfig}</textarea>
					<span class="hint list listcount">${l.l('hint.list.values')}</span>
					<span class="hint tree treecount">${l.l('hint.tree.values')}</span>
				</div>

				<h2>${l.l('Order')}</h2>
				<input type="text" name="order" value="${parameter.order}" style="width: 100%;"/>

				<span class="hint">${l.l('hint.param.order')}</span>
			</div>
		</div><%--
	--%><div style="width: 50%;">
			<h2>${l.l('Comment')}</h2>
			<input type="text" name="comment" style="width: 100%" value="${u.escapeXml( parameter.comment )}"/>

			<h2>${l.l('Configuration')}</h2>
			<textarea id="${uiidHeightTo}" name="config" rows="7" style="width: 100%; resize:none;" wrap="off">${parameter.config}</textarea>
		</div>
	</div>

	<div class="mt1">
		<ui:form-ok-cancel/>
	</div>
</html:form>

<script>
	${typeChangedScript}
</script>

<shell:state text="${l.l('Editor')}" help="kernel/setup.html#param"/>
