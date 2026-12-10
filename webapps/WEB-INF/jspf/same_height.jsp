<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<%--
	JS that sets an element height based on another element's height.
	TODO: Try using flex CSS properties, as in process type properties.
--%>
<script>
	$(function () {
		const resize = function () {
			$("${selectorTo}").css("height", $("${selectorSample}").height() + "px" );
		};
		resize();
		<c:if test="${not empty track}">
			$("${selectorSample}").resize(function () {
				resize();
			})
		</c:if>
		<c:remove var="track"/>
	})
</script>
