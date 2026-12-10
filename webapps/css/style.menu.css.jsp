<%@ page contentType="text/css; charset=UTF-8"%>

/* drop-down lists and menus */

.ui-menu { width: 200px; }

/* drop-down list for read-only and editable selects */
.select ul.ui-menu, .combo > .drop {
	width: 100%;
	position: absolute;
	left: -1px;
	z-index: 999;
}

.ui-menu, .combo > .drop, .ui-tabs.ui-widget-content .ui-menu {
	border: var(--popup-border);
	background-color: #ffffff;
	box-shadow: var(--popup-box-shadow);
	text-align: left;
	z-index: 999;
}

.select ul.ui-menu {
	overflow-x: hidden;
	overflow-y: visible;
	max-height: 30em;
	min-width: 15em;
}

.select ul.ui-menu li {
	white-space: normal;
}

.ui-menu li a, .ui-menu li > div,
.ui-menu li a.ui-state-hover, .ui-menu li > div.ui-state-hover,
.ui-menu li a.ui-state-focus, .ui-menu li > div.ui-state-focus,
.ui-menu li a.ui-state-active, .ui-menu li > div.ui-state-active,
.combo ul.drop li {
	display: block;
	border: none;
	border-top: var(--popup-border);
	padding: 0.5em;
	color: var(--p-color);
	cursor: pointer;
}

.ui-menu li a.ui-state-hover, .ui-menu li > div.ui-state-hover,
.ui-menu li a.ui-state-focus, .ui-menu li > div.ui-state-focus,
.ui-menu li a.ui-state-active, .ui-menu li > div.ui-state-active,
.combo ul.drop li:hover {
	background: #e5e5e5;
	background-image: none;
	background-color: #e5e5e5;
}


/* menu that acts as a pop-up menu for a button */
.menu.ui-menu .ui-menu {
	position: absolute;
}

/* because all menu styles are commented out in the JQueryUI Style CSS */
.menu.ui-menu .ui-menu-icon {
	float: right;
}

