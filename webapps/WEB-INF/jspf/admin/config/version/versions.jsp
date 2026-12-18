<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<%--
Incoming variables:
	source  - config source
--%>

<p:check action="${form.actionId()}:versions">
	<c:url var="url" value="${form.requestURI}">
		<c:param name="method" value="versions"/>
		<c:param name="source" value="${source}"/>
	</c:url>

	<span class="normal"> [<a href="#" onclick="$$.config.version.list(this, '${url}'); return false;">${l.l('versions')}</a>]</span>
</p:check>