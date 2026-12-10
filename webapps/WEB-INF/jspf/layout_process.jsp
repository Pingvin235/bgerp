<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<%--
Call the layout manager function to arrange element sizes.
--%>

<u:sc>
	<c:set var="uiid" value="${u:uiid()}"/>
	<span id="${uiid}" style="display:none;"></span>

	<script>
		$(function () {
			$$.ui.layout($('#${uiid}').parent());

			// the second call is needed because the first does not always work correctly, especially with table-style divs
			// calling it only makes the interface stretching visible continuously
			setTimeout(function () {
				$$.ui.layout($('#${uiid}').parent());
			}, 0 );
		});
	</script>
</u:sc>
