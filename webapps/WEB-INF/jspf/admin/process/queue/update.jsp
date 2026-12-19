<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="queue" value="${frd.queue}"/>
<c:set var="formUiid" value="${u:uiid()}"/>

<html:form action="/admin/process/queue" styleId="${formUiid}" styleClass="center1020">
	<input type="hidden" name="method" value="queueUpdate"/>

	<u:sc>
		<c:set var="modified" value="${queue}"/>
		<%@ include file="/WEB-INF/jspf/last_mod_hiddens.jsp"%>
	</u:sc>

	<div class="in-inline-block" style="height: 700px;">
		<div style="width: 50%; height: 100%;">
			<h2>ID</h2>
			<input type="text" name="id" style="width: 100%;" value="${queue.id}" disabled="disabled"/>

			<h2>${l.l('Title')}</h2>
			<input type="text" name="title" style="width: 100%" value="${queue.title}"/>

			<h2>${l.l('Process Types')}</h2>

			<c:set var="processTypeIds" value="${queue.processTypeIds}" scope="request"/>

			<c:set var="treeId" value="${u:uiid()}"/>
			<ul id="${treeId}" class="layout-height-rest" style="overflow: auto;">
				<c:forEach var="node" items="${typeTreeRoot.children}">
					<c:set var="node" value="${node}" scope="request"/>
					<jsp:include page="../process_type_check_tree_item.jsp"/>
				</c:forEach>
			</ul>

			<script>
				$(function () {
					$("#${treeId}").Tree();
				});
			</script>
		</div><%--
	--%><div style="width: 50%; height: 100%;" class="pl1">
			<h2>${l.l('Configuration')}
				<u:sc>
					<c:set var="source" value="${queue.source()}"/>
					<%@ include file="/WEB-INF/jspf/admin/config/version/versions.jsp"%>
				</u:sc>
			</h2>
			<c:set var="taUiid" value="${u:uiid()}"/>
			<textarea id="${taUiid}" name="config" class="layout-height-rest" style="width: 100%; resize: none;" wrap="off">${queue.config}</textarea>
		</div>
	</div>

	<div class="mt1">
		<c:set var="saveCommand" value="$$.ajax.post(this)"/>
		<c:set var="returnCommand" value="$$.ajax.loadContent('${form.returnUrl}', this)"/>

		<button type="button" class="btn-grey mr1"  onclick="${saveCommand}.done(() => ${returnCommand})">OK</button>
		<button type="button" class="btn-white" onclick="${returnCommand}">${l.l('Cancel')}</button>

		<c:url var="editUrl" value="/admin/process/queue.do">
			<c:param name="method" value="queueGet"/>
			<c:param name="returnUrl" value="${form.returnUrl}"/>
		</c:url>

		<button type="button" class="btn-grey" onclick="
				${saveCommand}.done((result) => {
					$$.ajax.load('${editUrl}&id=' + result.data.queue.id, $(this.form).parent())
				})"
			style="float: right;" title="${l.l('Save without leaving editor')}">${l.l('Save')}</button>
	</div>
</html:form>

<%@ include file="/WEB-INF/jspf/layout_process.jsp"%>

<script>
	$(function () {
		$$.config.codeMirror('${taUiid}');
	})
</script>

<shell:state text="${l.l('Editor')}" help="kernel/process/queue.html#setup"/>
