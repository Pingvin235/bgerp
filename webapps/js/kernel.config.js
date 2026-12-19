// "use strict";

$$.config = new function () {
	/**
	 * Code mirror highlight for textarea
	 * @param {String} id textarea CSS ID
	 * @param {String} mode optional mode, if not defined when used 'bgerp'
	 */
	const codeMirror = (id, mode) => {
		const ta = document.getElementById(id);
		if (!ta.checkVisibility()) {
			return;
		}

		const $ta = $(ta);

		const taHeight = $ta.height();

		const editor = CodeMirror.fromTextArea(ta, {
			mode: mode ? mode : "bgerp",
			lineNumbers: true,
			styleActiveLine: true,
			matchBrackets: true
		});

		editor.setSize(null, taHeight);

		const originalConfig = editor.getValue();
		editor.on('change', () => {
			$ta.next('.CodeMirror').toggleClass('CodeMirror-changed', editor.getValue() !== originalConfig);
			$ta.val(editor.getValue());
		});

		return editor;
	}

	// public functions
	this.codeMirror = codeMirror;

	// $$.config.version
	this.version = new function () {
		const CLASS_HIDDEN = "config-version-hidden";

		/**
		 * Loads versions table
		 * @param {HTMLAnchorElement} a
		 * @param {String} url
		 */
		const list = (a, url) => {
			const div = a.closest("div");

			let hidden = div.parentNode.querySelector("." + CLASS_HIDDEN);
			if (!hidden) {
				hidden = document.createElement("div");
				hidden.classList.add(CLASS_HIDDEN);
				$(hidden).hide();
				div.after(hidden);
			}

			div.style.height = div.offsetHeight + "px";

			hidden.replaceChildren(...div.children);

			$$.ajax.load(url, div);
		}

		/**
		 * Closes versions table, back to editor
		 * @param {HTMLButtonElement} button
		 */
		const close = (button) => {
			const div = button.closest("div");
			const hidden = div.parentNode.querySelector("." + CLASS_HIDDEN);
			div.innerHTML = "";
			div.replaceChildren(...hidden.children);
		}

		/**
		 * Deletes selected versions
		 * @param {HTMLButtonElement} button
		 * @param {String} url
		 * @returns deferred of the deletion request
		 */
		const del = (button, url) => {
			const table = button.closest("table");
			table.querySelectorAll("input[name='versionId']:checked").forEach((checkbox) => url += "&id=" + checkbox.value);
			return $$.ajax.post(url);
		}

		/**
		 * Retrieves a configuration version
		 * @param {HTMLButtonElement} button
		 * @param {String} url
		 */
		const get = (button, url) => {
			$$.ajax.post(url).done((result) => {
				const hidden = button.closest("div").parentNode.querySelector("." + CLASS_HIDDEN);
				const cm = hidden.querySelector(".CodeMirror").CodeMirror;

				close(button);

				cm.setValue(result.data.version.config);
			});
		}

		// public functions
		this.list = list;
		this.close = close;
		this.del = del;
		this.get = get;
	}
}