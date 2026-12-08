<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:if test="${process.id le 0}">
	<c:set var="command">
		if (confirm('${l.l('Abort process creation?')}')) {
			const command = 'process.do?method=processDeleteTmp&id=${process.id}';
			$$.ajax.post(command).done(() => {
				${param.returnBreakCommand}
			})
		}
	</c:set>
	<button type="button" class="btn-grey mr2" onclick="${command}">${l.l('Creation abort')}</button>

	<c:if test="${wizardData.allFilled}">
		<c:set var="command">
			const command = 'process.do?method=processFinishCreateTmp&id=${process.id}';
			$$.ajax.post(command).done((result) => {
				${param.returnOkCommand}
			})
		</c:set>
		<button type="button" class="btn-grey" onclick="${command}">${l.l('Finish')}</button>
	</c:if>
</c:if>