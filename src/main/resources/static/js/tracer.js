/* Java Code Tracer: render kode + sorot baris aktif (activeLine). */
(function () {
    var KEYWORDS = ['public', 'private', 'static', 'void', 'int', 'new', 'for', 'while', 'if',
        'else', 'return', 'class', 'final', 'boolean', 'true', 'false'];

    var container = null;
    var rows = [];

    function escapeHtml(text) {
        return text
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    var TOKEN = new RegExp('\\b(' + KEYWORDS.join('|') + ')\\b|\\b(\\d+)\\b', 'g');

    /* Satu pass saja: markup hasil replace tidak boleh diproses ulang,
       karena kata "class" di dalam atribut akan ikut ter-highlight. */
    function highlight(text) {
        return escapeHtml(text).replace(TOKEN, function (match, keyword, number) {
            if (keyword) {
                return '<span class="tok-kw">' + keyword + '</span>';
            }
            return '<span class="tok-num">' + number + '</span>';
        });
    }

    window.Tracer = {
        render: function (target, sourceCode) {
            container = target;
            rows = [];
            target.innerHTML = '';

            var lines = String(sourceCode || '').split('\n');
            lines.forEach(function (text, index) {
                var row = document.createElement('div');
                row.className = 'code-line';

                var number = document.createElement('span');
                number.className = 'code-ln';
                number.textContent = String(index + 1);

                var marker = document.createElement('span');
                marker.className = 'code-marker';
                marker.textContent = '\u25B6';

                var code = document.createElement('span');
                code.className = 'code-text';
                code.innerHTML = highlight(text);

                row.appendChild(number);
                row.appendChild(marker);
                row.appendChild(code);
                target.appendChild(row);
                rows.push(row);
            });
        },

        setActiveLine: function (lineNumber) {
            rows.forEach(function (row, index) {
                row.classList.toggle('active', index + 1 === lineNumber);
            });

            var active = rows[lineNumber - 1];
            if (active && container) {
                var target = active.offsetTop - (container.clientHeight / 2) + (active.offsetHeight / 2);
                container.scrollTo({
                    top: Math.max(0, target),
                    behavior: 'smooth'
                });
            }
        }
    };
})();
