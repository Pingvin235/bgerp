// "use strict";

$$.process.queue = new function () {
	const debug = $$.debug("processQueue");

	const changed = (savedSetId) => {
		const queueId = $("#processQueueSelect > input[type=hidden]").val();

		let filterLoadDfd;
		let typeTreeLoadDfd;

		// search and create required filter and buttons
		const $processQueueFilter = $("#processQueueFilter");
		if ($processQueueFilter.find("> div#" + queueId).length == 0)
			filterLoadDfd = $$.ajax.load("/user/process/queue.do?method=queueGet&id=" + queueId, $processQueueFilter, { append: true });

		// process type tree for a process creation
		if (savedSetId == undefined)
			typeTreeLoadDfd = $$.ajax.load("/user/process/queue.do?method=typeTree&queueId=" + queueId, $("#processQueueCreateProcess > #typeTree"));

		return $.when(filterLoadDfd, typeTreeLoadDfd).done(() => {
			$processQueueFilter.find("> div[id!=" + queueId + "]").hide();

			// show needed filter and buttons
			const $filter = $processQueueFilter.find("div#" + queueId);

			$filter.show()

			if (savedSetId >= 0) {
				$filter.find("*[id=savedFilters]").toggle(savedSetId > 0);
				$filter.find("*[id='" + queueId + "-0']").toggle(savedSetId == 0);

				$filter.find("form").attr("active", "");
				$filter.find("form[id='" + queueId + "-" + savedSetId + "']").attr("active", "1");
			}

			if (savedSetId > 0) {
				$filter.find("#savedFilters div[draggable=true]").each(function() {
					if ($(this).attr("id") == savedSetId) {
						if ($(".combo.dropFilterArea").find("div[id=" + savedSetId + "]").length == 0) {
							$(".combo.dropFilterArea").find("div.text-value").html("");
						}
						$(this).removeClass("btn-white").addClass("btn-blue");

					} else {
						$(this).removeClass("btn-blue").addClass("btn-white");
					}
				})
			}

			const url = $$.ajax.formUrl($filter.find("form[active=1]"));
			if (url) {
				$$.ajax
					.load(url, $('#processQueueData'))
					.done(() => {
						$$.shell.stateFragment(queueId)
					});
			}
		});
	}

	const showSelected = (id) => {
		// clear add icon from the current value in combo-single
		$('#processQueueSelect').find('.text-value div.icon-add').remove();

		if (id) {
			$(".btn-panel input[type=hidden]").each(function () {
				if ($(this).val() == id) {
					$(this).parent().removeClass("btn-white");
					$(this).parent().addClass("btn-blue");
				}
				else {
					$(this).parent().removeClass("btn-blue");
					$(this).parent().addClass("btn-white");
				}
			});

			if (id != $('#processQueueSelect').find('input[type=hidden]').val()) {
				$('#processQueueSelect').find('input[type=hidden]').val(id);
			}

			if ($(".btn-panel.btn-blue").length < 1) {
				$("#processQueueSelect .drop li").each(function () {
					if ($(this).val() == id) {
						$("#processQueueSelect > .text-value").html($(this).html());
						$('#processQueueSelect').find('.text-value div.icon-add').remove();
					}
				});
			}
		}

		changed();
	}

	const updateSelected = (id) => {
		$$.ajax
			.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedPanelSet', command: 'updateSelected', queueId: id }))
			.done(() => {
				$(".btn-panel input[type=hidden]").each(function () {
					if ($(this).val() == id) {
						$("#processQueueSelect").find(".text-value").empty();
					}
				});
			});
	}

	// events
	// TODO: move client event processing logic here

	// public functions
	this.debug = debug;
	this.changed = changed;
	this.showSelected = showSelected;
	this.updateSelected = updateSelected;
}

function processQueueChanged(savedSetId) {
	console.warn($$.deprecated);
	$$.process.queue.changed(savedSetId);
}

function processQueueMarkFilledFilters($form) {
	$$.ui.comboInputs($form.find('.filtersSelect')).each( function() {
		const id = $(this).attr('id');
		const $filterItem = $('#' + id + '.filter-item');

		// отметка жирным заполненных фильтров
		const $span = $(this).parent().find("span");
		$span.css("font-weight", "");

		if ($filterItem.find('input[type=text]').val() ||
			$filterItem.find('input[type=hidden]').val() ||
			$filterItem.find('input[type=checkbox]:checked').length) {
			$span.css("font-weight", "bold");
		}
	});
}

function processQueueFilterSetSelect(queueId) {
	$('#processQueueFilter').find('div#' + queueId).remove();
	$$.process.queue.changed();
}

function addToPanelScript(id, title, isNew)
{
	const checkedQueue = $('#processQueueSelect').find('input[type=hidden]').val();

	if ( isNew )
	{
		$("#processQueueSelect").find("li[value="+id+"]").remove();

		$$.ajax.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedPanelSet', command: "add", queueId: id, queueTitle: title }));
	}

	$( '#processQueueSelect' ).before(	"<div onclick=$('#processQueueSelect').find('input[type=hidden]').val("+id+");$$.process.queue.changed();$$.process.queue.updateSelected("+id+"); class='btn-white btn-panel'>" +
			"<input type='hidden' value="+id+" />" +
			"<span class='icon ti-close mr05'></span>" +
			"<span title='" + title + "' class='title'>" + title + "</span>" +
		"</div>");

	$(".btn-panel").find("input[value="+id+"]").parent().find("span.icon").click(function(event){
		event.stopPropagation();
		removeFromPanel(id,title);
		$(this).parent().remove();
	})

	//Если добавляем на панель очередь выбранную в выпадающем списке, то подсвечиваем ее после добавления.
	if ( id == checkedQueue )
	{
		$(".btn-panel").find("input[value="+id+"]").parent().removeClass("btn-white");
		$(".btn-panel").find("input[value="+id+"]").parent().addClass("btn-blue");
	}

	$(".btn-panel").on("click", function(event){
		$(".btn-panel").removeClass("btn-blue");
		$(".btn-panel").addClass("btn-white");
		$(this).removeClass("btn-white");
		$(this).addClass("btn-blue");
	});
}

function removeFromPanel(id, title) {
	$$.ajax
		.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedPanelSet', command: "delete", queueId: id }))
		.done(() => {
			$("#processQueueSelect").find(".drop").append("<li value="+id+" onclick='$$.process.queue.updateSelected("+id+");$$.process.queue.showSelected(("+id+");'><div style='display: inline;'>"+ title +
			"</div><div class='icon-add'></div></li>");

			$("#processQueueSelect .icon-add").click(function(event){
				event.stopPropagation();
				addToPanelScript(id,title,true);
				$(this).parent().remove();
			});
		});
}

function exportFilterToCommons()
{
	const queueId = $("#processQueueSelect > input[type=hidden]").val();
	const buttonId = $("#savedFilters .btn-blue").attr("id");
	const url = $("#savedFilters form[id='" + queueId + "-" + buttonId + "']").attr("action");
	const title = $("#savedFilters .btn-blue").html();

	if (!buttonId) {
		alert("Не выбран сохранённый фильтр!");
		return;
	}

	$$.ajax
		.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'addCommon', url: url, queueId: queueId, title: title }))
		.done(() => {
			location.reload();
		})
}

function importFilterFromCommons()
{
	const queueId = $("#processQueueSelect > input[type=hidden]").val();
	const id = $("#commonFiltersPanel input[type=hidden]").val();
	const title = $("#commonFiltersPanel .text-value").html();

	if (!id) {
		alert("Не выбран общий фильтр для импорта!");
		return;
	}

	$$.ajax
		.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'importCommon', id: id, queueId: queueId, title: title }))
		.done(() => {
			location.reload();
		});
}

function deleteFilterFromCommons()
{
	if ( confirm("Вы уверены что хотите удалить общий фильтр?") )
	{
		const queueId = $("#processQueueSelect > input[type=hidden]").val();
		const id = $("#commonFiltersPanel input[type=hidden]").val();
		const title = $("#commonFiltersPanel .text-value").html();

		$$.ajax
			.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'deleteCommon', id: id, queueId: queueId, title: title }))
			.done(() => {
				location.reload();
			});
	}
}

function showCommonFiltersMenu()
{
	if ( $("#commonFiltersPanel.box").css("display") == "none" )
	{
		$("#commonFiltersPanel.box").show();
		$("#commonFiltersPanel.box").css("display", "inline-block");
	}
	else
	{
		$("#commonFiltersPanel.box").hide();
	}
}

function getCheckedProcessIds()
{
	let processIds='';

	$( '#processQueueData input[name=processId]:checked' ).each(function()
	{
		if(processIds != '') processIds+=',';
		processIds += $(this).val();
	});

	return processIds;
}

function moveFilterToRare( container, filterButtonId, firstLoad )
{
	if ( firstLoad == undefined )
	{
		firstLoad = false;
	}

	const filterButton = $("div[id="+filterButtonId+"][draggable=true]");

	if ( $(filterButton).attr("class") == "btn-blue" )
	{
		$(".dropFilterArea > .text-value").html( $(filterButton).html() );
	}

	$(filterButton).attr("style", "display: block");

	$(filterButton).click(function(event)
	{
		$(".dropFilterArea > .drop").hide();
		$(".dropFilterArea > .text-value").html( $(filterButton).html() );
		event.stopPropagation();
	});

	$(container).find("ul[class=drop]").prepend( $(filterButton) );

	if( !firstLoad )
	{
		setFilterStatusRare( filterButtonId, true );
	}
}

function moveFilterToMain( container, filterButtonId, e )
{
	const xPosition = e.originalEvent.clientX;
	$$.debug('queueFilterDrag', "Drop to: ", xPosition);

	const filterButton = $("div[id="+filterButtonId+"][draggable=true]");

	let maxXPos = 0;
	let $putBefore = undefined;

	$(container).find(">div.btn-white,>div.btn-blue").each(function(){
		const x = $(this).position().left;
		if( x < xPosition) {
			maxXPos = x;
			$putBefore = $(this);
		}
	});

	$$.debug('queueFilterDrag', "Put before: ", $putBefore);

	if ($putBefore) {
		$putBefore.before($(filterButton).attr("style", "display: inline-block;").off("click"));
	} else {
		$(container).prepend($(filterButton).attr("style", "display: inline-block;").off("click"));
	}

	if ( $(filterButton).attr("class") == "btn-blue" )
	{
		$(".dropFilterArea .text-value").html("");
	}
	setFilterStatusRare( filterButtonId, false );

	updateSavedFiltersOrder(container);
}

function updateSavedFiltersOrder(container) {
	let order = "";
	$(container).find(">div.btn-white,>div.btn-blue").each(function(){
		const id = $(this).attr("id");
		if (id) {
			order += "&setId=" + id;
		}
	});

	const queueId = $("#processQueueSelect > input[type=hidden]").val();
	$$.ajax.post("/user/process/queue.do?method=queueSavedFilterSet&command=updateFiltersOrder&queueId=" + queueId + order);
}

function setFilterStatusRare( filterId, value )
{
	const queueId = $("#processQueueSelect > input[type=hidden]").val();
	$$.ajax.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'setRareStatus', filterId: filterId, rare: value, queueId: queueId }));
}

//Drag&Drop filters
function filterHandleDragStart(e) {
	this.style.opacity = '0.4';

	e.originalEvent.dataTransfer.effectAllowed = 'move';
	e.originalEvent.dataTransfer.setData('text/html', $(this).attr("id"));
}

function filterHandleDragOver(e) {
	if (e.preventDefault) {
		e.preventDefault();
	}

	e.originalEvent.dataTransfer.dropEffect = 'move';
	return false;
}

function filterHandleDragEnter(e) {
	this.classList.add('over');
}

function filterHandleDragLeave(e) {
	this.classList.remove('over');
}

function filterHandleDragEnd(e) {
	this.style.opacity = '';
}

function filterHandleDrop(e) {
	if (e.preventDefault) e.preventDefault();
	if (e.stopPropagation) e.stopPropagation();

	const filterButtonId = e.originalEvent.dataTransfer.getData('text/html');
	const allDraggableButtons = $("#savedFilters div[draggable=true]").length;
	const rareDraggableButtons = $("div.dropFilterArea ul div").length;

	if ($(this).attr("id") == "savedFilters") {
		moveFilterToMain(this, filterButtonId, e);
	}
	else if ((allDraggableButtons - rareDraggableButtons) == 1)//Если на панели осталсz один фильтр и его пытаются перенести в редко используемые
	{
		alert("Вы не можете сделать все фильтры редко используемыми.");
	}
	else {
		moveFilterToRare(this, filterButtonId);
	}
	return false;
}

function updateSelectedFilterAndOpen( queueId, filterId )
{
	$$.shell.followLink("/user/process/queue", "");
	$$.ajax
		.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'select', id: filterId, queueId: queueId }))
		.done(() => {
			$$.process.queue.updateSelected(queueId);
			$$.process.queue.showSelected(queueId);
		});
}

// counters

function generateUrlForFilterCounter() {
	const queueId = $("#processQueueSelect > input[type=hidden]").val();

	const excludeRareFilters = [];
	$(".dropFilterArea .drop div[draggable='true']").each(function () {
		excludeRareFilters.push($(this).attr("id"))
	});

	const urlArray = [];
	$("#processQueueFilter").find("form[id^=" + queueId + "-][action!='/user/process/queue.do']").each(function () {
		const buttonId = $(this).attr("id").split("-")[1];
		for (let i = 0; i < excludeRareFilters.length; i++) {
			if (buttonId == excludeRareFilters[i]) {
				return;
			}
		}
		urlArray.push(buttonId + ":" + queueId + ":" + $$.ajax.formUrl(this));
	});

	$("#filterCounterPanel a").each(function () {
		const filterButtonId = $(this).attr("id").split("-")[2];
		const filterQueueId = $(this).attr("queue");
		const filterUrl = $(this).attr("url");
		const concatedUrl = filterButtonId + ":" + filterQueueId + ":" + filterUrl;

		if ($.inArray(concatedUrl, urlArray) == -1 && filterButtonId != undefined && filterQueueId != undefined && filterUrl != undefined) {
			urlArray.push(concatedUrl);
		}
	});

	return urlArray;
}

function addCounterToPanel(buttonId, queueId, buttonName, queueName, color, url) {
	if (!buttonId) {
		buttonId = $("#savedFilters:visible .btn-blue").attr("id");
		if (!buttonId) {
			console.error("No filter selected");
			return;
		}

		queueId = $("#processQueueSelect > input[type=hidden]").val();

		if ($("#savedFilters .btn-blue").html().indexOf("]") > -1) {
			buttonName = $("#savedFilters:visible .btn-blue").html().split("] ")[1];
		}
		else {
			buttonName = $("#savedFilters:visible .btn-blue").html();
		}

		queueName = $("#processQueueSelect > .text-value > div").html() + ":";

		if (!url) {
			url = $("#" + queueId + "-" + buttonId).attr("action");
		}
		$("#colorPickerModal > div.colorPicker-picker").css("background-color", "#005589");
		$("#colorPickerModal > div.colorPicker-picker").css("display", "inline-block");
		$("#colorPickerModal").show();

		$("#colorPickerModal").dialog({
			modal: true,
			buttons: [
				{
					text: 'OK',
					class: 'btn-grey',
					click: function () {
						const color = $("#colorPickerModal > div.colorPicker-picker").css("background-color") || "";
						$("#colorPickerModal").hide();
						$(this).dialog("close");
						$("#filterCounterPanel").prepend("<a style='margin-left: 4px; color:" + color + ";' id='panelFilterCounter-" + queueId + "-" + buttonId + "' queue=" + queueId + " url=" + url + " title='" + queueName + " " + buttonName + "' onclick='updateSelectedFilterAndOpen(" + queueId + "," + buttonId + ")' href=''>X </a>");
						$$.ajax.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'setStatusCounterOnPanel', filterId: buttonId, queueId: queueId, color: color, statusCounterOnPanel: true, title: buttonName, queueName: queueName }));
					}
				},
				{
					text: 'Cancel',
					class: 'btn-white ml1',
					click: function () {
						$("#colorPickerModal").hide();
						$(this).dialog("close");
					}
				}
			]
		});
	}
	else {
		color = color || "";
		$("#filterCounterPanel").append("<a style='margin-left: 4px; color:" + color + ";' id='panelFilterCounter-" + queueId + "-" + buttonId + "' queue=" + queueId + " url=" + url + " title='" + queueName + " " + buttonName + "' onclick='updateSelectedFilterAndOpen(" + queueId + "," + buttonId + ")' href=''>X </a>");
	}

	$("#filterCounterPanel > a").each(function () {
		$(this).click(function (event) { event.preventDefault(); });
	});
}

function delCounterFromPanel() {
	const queueId = $("#processQueueSelect > input[type=hidden]").val();
	const filterButtonId = $("#savedFilters:visible .btn-blue").attr("id");

	if (!filterButtonId) {
		console.error("No filter selected");
		return;
	}

	if (!$$.confirm.del()) {
		return;
	}

	$("a#panelFilterCounter-" + queueId + "-" + filterButtonId).remove();

	$$.ajax.post("/user/process/queue.do?" + $$.ajax.requestParamsToUrl({ method: 'queueSavedFilterSet', command: 'setStatusCounterOnPanel', filterId: filterButtonId, queueId: queueId, statusCounterOnPanel: false }));
}

// processing client events
$$.event.addProcessor('ru.bgcrm.event.client.ProcessCurrentQueueRefreshEvent', () => {
	$("#content > #process-queue #processQueueData button[name='pageControlRefreshButton']").first().click();
});


$$.event.addProcessor('ru.bgcrm.event.client.FilterCounterEvent', (event) => {
	const filters = event.filters;
	$("#filterCounterPanel").empty();
	for (const key in filters) {
		const filter = filters[key];
		addCounterToPanel(key, filter.queueId, filters[key].title, filters[key].queueName, filters[key].color, filters[key].url);
	}

	const count = event["count"];

	for (const queueId in count) {
		for (const btnId in count[queueId]) {
			$("#savedFilters > div[draggable=true]").each(function () {
				if (count[queueId][btnId] == -1) {
					count[queueId][btnId] = "X";
				}

				const buttonId = $(this).attr("id");

				if (buttonId == btnId) {
					const textValue = $(this).html();
					if (textValue.split("] ").length > 1) {
						$(this).html("[" + count[queueId][btnId] + "] " + textValue.split("] ")[1]);
					}
					else {
						$(this).html("[" + count[queueId][btnId] + "] " + textValue);
					}
				}
			});
			$("#panelFilterCounter-" + queueId + "-" + btnId).html(count[queueId][btnId]);
		}
	};
});
