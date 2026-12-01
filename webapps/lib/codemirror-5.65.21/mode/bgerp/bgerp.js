// BGERP configuration mode for CodeMirror, based on the 'properties' mode there

// CodeMirror, copyright (c) by Marijn Haverbeke and others
// Distributed under an MIT license: https://codemirror.net/5/LICENSE

(function(mod) {
  if (typeof exports == "object" && typeof module == "object") // CommonJS
    mod(require("../../lib/codemirror"));
  else if (typeof define == "function" && define.amd) // AMD
    define(["../../lib/codemirror"], mod);
  else // Plain browser env
    mod(CodeMirror);
})(function(CodeMirror) {
"use strict";

CodeMirror.defineMode("bgerp", function() {
  const variable = (ch, stream) => ch === "{" && stream.eat("@") && stream.eatWhile(/[\w:]/) && stream.eat("}");

  return {
    token: function(stream, state) {
      const sol = stream.sol();

      if (sol) {
        state.position = state.multiline ? "quote" : "def";
      }

      const ch = stream.next();

      if (state.multiline) {
        if (sol && ch === state.multiline.charAt(0) && stream.eatWhile(/\w/)) {
          if (state.multiline === stream.current()) {
            stream.skipToEnd();
            state.position = "keyword";
            state.multiline = null;
          }
        }

        if (variable(ch, stream)) {
          return "string";
        }
      } else {
        if (sol && ch === "#") {
          state.position = "comment";
          stream.skipToEnd();
          return "comment";
        }

        if (ch === "+" && state.position == "def" && stream.eat(".")) {
          return "header";
        }

        if (ch === "=" || (ch === "+" && stream.eat("="))) {
          state.position = "quote";
          return null;
        }

        if (variable(ch, stream)) {
          return "string";
        }

        // start of multiline
        if (state.position === "quote" && ch === "<" && stream.eat("<")) {
          state.position = "keyword";
          stream.eatWhile(/\w/);
          if (stream.eol()) {
            state.multiline = stream.current().substr(2);
          }
        }
      }

      return state.position;
    },

    startState: function() {
      return {
        position : "def",       // Current position, "def", "quote" or "comment"
        multiline : null       // No current multiline value
      };
    }
  };
});
});
