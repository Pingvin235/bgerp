<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<h1>${l.l('Versions')}&nbsp;<ui:button type="close" onclick="$$.config.version.close(this)" styleClass="btn-small"/></h1>

<c:set var="allowedDelete" value="${ctxUser.checkPerm(form.actionId().concat(':versionDelete'))}"/>
<c:set var="allowedGet" value="${ctxUser.checkPerm(form.actionId().concat(':versionGet'))}"/>

<c:url var="urlDelete" value="${form.requestURI}">
	<c:param name="method" value="versionDelete"/>
	<c:param name="source" value="${form.param.source}"/>
</c:url>

<table class="data hl">
	<tr>
		<c:if test="${allowedDelete}">
			<td width="1em">
				<ui:button type="del" styleClass="btn-small" onclick="
					$$.config.version.del(this, '${urlDelete}').done(() => $$.ajax.load('${form.requestUrl}', this.closest('div')))
				"/>
			</td>
		</c:if>
		<td>${l.l('Time')}</td>
		<td>${l.l('User')}</td>
		<td>${l.l('Size')}</td>
		<c:if test="${allowedGet}">
			<td width="1em"></td>
			<c:url var="urlGet" value="${form.requestURI}">
				<c:param name="method" value="versionGet"/>
				<c:param name="source" value="${form.param.source}"/>
			</c:url>
		</c:if>
	</tr>
	<c:forEach var="item" items="${frd.list}">
		<tr>
			<c:if test="${allowedDelete}">
				<td style="text-align: center;">
					<input type="checkbox" name="versionId" value="${item.id}"/>
				</td>
			</c:if>
			<td nowrap="nowrap">${tu.format(item.time, 'ymdhms')}</td>
			<td><ui:user-link id="${item.userId}"/></td>
			<td>${item.config.length()}</td>
			<c:if test="${allowedGet}">
				<td nowrap="nowrap">
					<c:url var="url" value="${urlGet}">
						<c:param name="id" value="${item.id}"/>
					</c:url>

					<button type="button" class="btn-white btn-small icon" onclick="
							$$.config.version.get(this, '${url}');
						" title="${l.l('Restore')}"><i class="ti-share"></i>
					</button>
				</td>
			</c:if>
		</tr>
	</c:forEach>
</table>