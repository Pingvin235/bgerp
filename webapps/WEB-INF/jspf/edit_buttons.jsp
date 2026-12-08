<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:if test="${not empty addUrl}">
	<button type="button" class="btn-white btn-small" onclick="$$.ajax.loadContent('${addUrl}')" title="Add">+</button>
	<c:remove var="addUrl"/>
</c:if>

<c:if test="${not empty addCommand}">
	<button type="button" class="btn-white btn-small" onclick="${addCommand}" value="+" title="Add">+</button>
	<c:remove var="addCommand"/>
</c:if>

<c:if test="${not empty editUrl}">
	<button type="button" class="btn-white btn-small" onclick="$$.ajax.loadContent('${editUrl}')" title="Edit">*</button>
	<c:remove var="editUrl"/>
</c:if>

<c:if test="${not empty editCommand}">
	<button type="button" class="btn-white btn-small" onclick="${editCommand}" title="Edit">*</button>
	<c:remove var="editCommand"/>
</c:if>

<c:if test="${not empty deleteUrl}">
	<button type="button" class="btn-white btn-small" onclick="if (confirm('Are you sure you want to delete it?')){ $$.ajax.loadContent('${deleteUrl}') }" title="${l.l('Delete')}"><i class="ti-close"></i></button>
	<c:remove var="deleteUrl"/>
</c:if>

<c:if test="${not empty deleteAjaxUrl}">
	<button type="button" class="btn-white btn-small" onclick="if (confirm('Are you sure you want to delete it?')) $$.ajax.post('${deleteAjaxUrl}').done(() => { ${deleteAjaxCommandAfter} })" title="${l.l('Delete')}"><i class="ti-close"></i></button>
	<c:remove var="deleteAjaxUrl"/>
</c:if>
