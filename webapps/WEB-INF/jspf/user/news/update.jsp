<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<c:set var="news" value="${frd.news}"/>

<form id="newsCreateForm" class="center1020" action="/user/news.do" method="post" name="dynForm" onsubmit="return false;">
	<input type="hidden" name="method" value="newsUpdate" />
	<input type="hidden" name="id" value="${news.id}" />

	<c:if test="${form.param.requestUserId > 0}">
		<input type="hidden" name="requestUserId" value="${form.param.requestUserId}" />
	</c:if>

	<h2>${l.l('Title')}</h2>
	<input type="text" name="title" style="width: 100%;" value="${news.title}"/>
	<h2>${l.l('Text')}&nbsp;${isMsg == 1 ? l.l('of message') : l.l('of news')}</h2>
	<textarea style="width: 100%;" rows="10" name="description"></textarea>
	<span class="hint">${l.l('HTML markup is allowed in the news text.')}</span>

	<div>
		<div style="width: 50%; display: inline-block;">
			<h2>${l.l('Time to read')}</h2>
			<input type="text" name="readTime" value="${not empty news ? news.readTime : 240}" style="text-align: center; width: 102px;"/>
			<span class="hint">${l.l('After how many hours the news will be marked as read for the addressees, regardless of the actual reading.')}</span>

			<h2>${l.l('Life time')}</h2>
			<input type="text" name="lifeTime" value="${not empty news ? news.lifeTime : 300}" style="text-align: center; width: 102px;"/>
			<span class="hint">${l.l('After how many days the news will be deleted for all recipients.')}</span>

			<h2>${l.l('Type')}</h2>
			<ui:combo-single style="width: 150px;" name="type">
				<jsp:attribute name="valuesHtml">
					<li value="-1">----</li>
					<li value="0">${l.l('Regular')}</li>
					<li value="1">${l.l('Popup')}</li>
				</jsp:attribute>
			</ui:combo-single>
		 </div><%--
	 --%><div style="width: 50%; display: inline-block; vertical-align: top;">
	 		<c:if test="${not(form.param.requestUserId > 0 )}">
				<h2>${l.l('Groups')}</h2>

				<ui:select-mult list="${ctxUserGroupList}" name="group" values="${news.groupIds}" style="width: 100%;"/>

				<span class="hint">${l.l('If groups are not specified, all users receive the news.')}</span>
			</c:if>
		</div>
	</div>

	<ui:form-ok-cancel styleClass="mt1"/>
</form>

<shell:state text="${l.l('News creation')}"/>