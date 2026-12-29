<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="allowedGenerate" value="${ctxUser.checkPerm(form.actionId().concat(':generate'))}"/>
<c:set var="allowedDownload" value="${ctxUser.checkPerm(form.actionId().concat(':download'))}"/>

<html:form action="${form.requestURI}" styleClass="in-table-cell nowrap">
	<html:hidden property="billingId"/>
	<html:hidden property="contractId"/>
	<c:if test="${allowedGenerate}">
		<div class="pr2">
			<ui:button type="add" onclick="$(this.form).hide(); $(this.form).next('form').show();" title="Генерация документа"/>
		</div>
	</c:if>
	<div class="pr05">Название:</div>
	<div class="w100p"><html:text property="title" styleClass="w100p"/></div>
	<div class="pl05">
		Создан с: <ui:date-time name="dateFrom" value="${form.param.dateFrom}"/>
		по: <ui:date-time name="dateTo" value="${form.param.dateTo}"/>
	</div>
	<div class="pl2">
		<ui:button type="out" onclick="$$.ajax.load(this.form, this.form.parentNode)"/>
	</div>
</html:form>

<c:if test="${allowedGenerate}">
	<html:form action="${form.requestURI}" styleClass="in-table-cell in-pr1 " style="display: none;">
		<html:hidden property="method" value="generate"/>
		<html:hidden property="billingId"/>
		<html:hidden property="contractId"/>

		<div class="in-mr1 nowrap" style="display: flex;">
			<ui:combo-single name="patternId" list="${frd.patterns}" style="width: 33%;" prefixText="Шаблон:"/>
			<ui:combo-single name="journalId" list="${frd.journals}" style="width: 33%;" prefixText="Журнал:"/>
			<ui:combo-single name="typeId" list="${frd.types}" style="width: 33%;" prefixText="Тип:"/>
			<div class="pl1">
				<ui:button type="ok" onclick="$$.ajax.post(this).done(() => $$.ajax.load('${form.requestUrl}', this.form.parentNode))"/>
				<ui:button type="cancel" onclick="$(this.form).hide(); $(this.form).prev('form').show();" styleClass="ml05"/>
			</div>
		</div>
	</html:form>
</c:if>

<c:url var="urlDownload" value="${form.requestURI}">
	<c:param name="method" value="download"/>
	<c:param name="billingId" value="${form.param.billingId}"/>
	<c:param name="contractId" value="${form.param.contractId}"/>
</c:url>

<table class="data hl mt1">
	<tr>
		<td>Журнал</td>
		<td>Тип</td>
		<td>Название</td>
		<td>Создан</td>
		<td>Изменён</td>
		<td>Пользователь</td>
	</tr>
	<c:forEach var="item" items="${frd.list}">
		<tr>
			<td>${item.journalTitle}</td>
			<td>${item.typeTitle}</td>
			<td>
				<c:if test="${allowedDownload}">
					<c:url var="url" value="${urlDownload}">
						<c:param name="id" value="${item.id}"/>
					</c:url>
					<a href="${url}" title="Скачать">
				</c:if>
				${item.title}
				<c:if test="${allowedDownload}"></a></c:if>
			</td>
			<td>${tu.format(item.createDate, 'ymdhms')}</td>
			<td>${tu.format(item.lastModifyDate, 'ymdhms')}</td>
			<td>${item.userTitle}</td>
		</tr>
	</c:forEach>
</table>

