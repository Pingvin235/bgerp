<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:if test="${not empty urlAdd}">
	<button type="button" class="btn-white btn-small" onclick="$$.ajax.loadContent('${urlAdd}')" title="Add">+</button>
	<c:remove var="urlAdd"/>
</c:if>

<c:if test="${not empty addCommand}">
	<button type="button" class="btn-white btn-small" onclick="${addCommand}" value="+" title="Add">+</button>
	<c:remove var="addCommand"/>
</c:if>

<c:if test="${not empty urlEdit}">
	<button type="button" class="btn-white btn-small" onclick="$$.ajax.loadContent('${urlEdit}')" title="Edit">*</button>
	<c:remove var="urlEdit"/>
</c:if>

<c:if test="${not empty editCommand}">
	<button type="button" class="btn-white btn-small" onclick="${editCommand}" title="Edit">*</button>
	<c:remove var="editCommand"/>
</c:if>

<c:if test="${not empty urlDelete}">
	<button type="button" class="btn-white btn-small" onclick="if (confirm('Are you sure you want to delete it?')){ $$.ajax.loadContent('${urlDelete}') }" title="${l.l('Delete')}"><i class="ti-close"></i></button>
	<c:remove var="urlDelete"/>
</c:if>

<c:if test="${not empty urlDeleteAjax}">
	<button type="button" class="btn-white btn-small" onclick="if (confirm('Are you sure you want to delete it?')) $$.ajax.post('${urlDeleteAjax}').done(() => { ${deleteAjaxCommandAfter} })" title="${l.l('Delete')}"><i class="ti-close"></i></button>
	<c:remove var="urlDeleteAjax"/>
</c:if>
