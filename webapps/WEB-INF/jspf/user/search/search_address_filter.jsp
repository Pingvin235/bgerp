<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<u:sc>
	<c:set var="ep" value="if (!$$.keys.enterPressed(event)) return;"/>
	<div>
		<html:hidden property="streetId"/>
		<html:hidden property="houseId"/>
		<input type="text" name="street" placeholder="${l.l('Street')}" style="width: 100%;"
					title="${l.l('Pressing Enter - street search')}"
					onkeypress="${ep} this.form.elements['searchBy'].value='address';
									$$.ajax.load(this.form, '#searchResult')"/>
	</div>
	<div>
		<div style="display: table-cell; width: 60%">
			<input type="text" name="house" style="width: 100%;" placeholder="${l.l('House/frac')}"
					title="${l.l('Pressing Enter - search by house')}"
					onkeypress="${ep} this.form.elements['searchBy'].value='address';
									$$.ajax.load(this.form, '#searchResult')"/>
		</div>
		<div style="display: table-cell; width: 40%;" class="pl1">
			<ui:input-text name="flat" styleClass="w100p" title="${l.l('Pressing Enter - search by apartment')}" placeholder="${l.l('Apartment')}"
				onChange="this.form.elements['searchBy'].value='address';
										$$.ajax.load(this.form , '#searchResult')"/>
		</div>
	</div>
</u:sc>