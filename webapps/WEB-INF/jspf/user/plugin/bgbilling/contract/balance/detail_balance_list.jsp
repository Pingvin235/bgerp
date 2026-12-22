<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<%@ include file="balance_form.jsp"%>

<table class="data hl">
	<tr>
		<td>Дата</td>
		<td>Сумма</td>
		<td>Тип</td>
		<td width="100%">Комментарий</td>
	</tr>
	<c:forEach var="detailBalance" items="${frd.list}">
		<tr>
			<td class="nowrap">${detailBalance.date}</td>
			<td class="nowrap">${detailBalance.summa}</td>
			<td class="nowrap">${detailBalance.type}</td>
			<td>${detailBalance.comment}</td>
		</tr>
	</c:forEach>
</table>