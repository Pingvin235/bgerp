<%@ page contentType="text/html; charset=UTF-8"%>
<%@ include file="/WEB-INF/jspf/taglibs.jsp"%>

<ui:page-control pageFormId="${uiidForm}" nextCommand="; $$.ajax.loadContent(document.getElementById('${uiidForm}'), this)"/>