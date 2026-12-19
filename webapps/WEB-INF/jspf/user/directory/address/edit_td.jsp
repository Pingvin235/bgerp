<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<td nowrap="nowrap">
	<ui:button type="edit" styleClass="btn-small" onclick="$$.ajax.loadContent('${urlEdit}', this)"/>
	<ui:button type="del" styleClass="btn-small"
		onclick="$$.ajax.post('${urlDel}').done(() => { $$.ajax.loadContent('${form.requestUrl}', this) })"/>
</td>