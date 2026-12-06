/* Renderer Menu 2: antrean item di kiri, wadah Set di kanan,
   item duplikat ditolak dengan animasi magenta. */
(function () {
    function makeChip(value, className, tag) {
        var chip = document.createElement('div');
        chip.className = className;

        var text = document.createElement('span');
        text.className = 'set-chip-value';
        text.textContent = value;
        chip.appendChild(text);

        if (tag) {
            var label = document.createElement('span');
            label.className = 'set-chip-tag';
            label.textContent = tag;
            chip.appendChild(label);
        }
        return chip;
    }

    function caption(text, count) {
        var node = document.createElement('p');
        node.className = 'set-caption';
        node.textContent = text;

        var counter = document.createElement('span');
        counter.className = 'set-count';
        counter.textContent = String(count);
        node.appendChild(counter);
        return node;
    }

    window.SetRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var queue = Array.isArray(state.queue) ? state.queue : [];
            var set = Array.isArray(state.set) ? state.set : [];
            var rejected = Array.isArray(state.rejected) ? state.rejected : [];
            var cursor = state.cursor == null ? -1 : Number(state.cursor);

            var pointers = snapshot.pointers || {};
            var currentItem = pointers.currentItem == null ? null : String(pointers.currentItem);
            var action = pointers.action || '';

            var stage = document.createElement('div');
            stage.className = 'set-stage';

            /* ------------------------------------------------ antrean input */
            var left = document.createElement('div');
            left.className = 'set-col set-col--queue';
            left.appendChild(caption('ANTREAN INPUT', queue.length));

            var track = document.createElement('div');
            track.className = 'queue-track';

            queue.forEach(function (item, index) {
                var classes = ['set-chip', 'queue-chip'];
                if (index < cursor) {
                    classes.push('is-done');
                }
                if (index === cursor) {
                    classes.push('is-current');
                }
                if (index === cursor && action === 'REJECT') {
                    classes.push('is-rejected');
                }
                track.appendChild(makeChip(item, classes.join(' '), String(index + 1)));
            });

            left.appendChild(track);

            /* ------------------------------------------------------ panah */
            var arrow = document.createElement('div');
            arrow.className = 'set-arrow';
            arrow.innerHTML = '<span>&#8594;</span><small>MASUK</small>';

            /* ------------------------------------------------- wadah set */
            var right = document.createElement('div');
            right.className = 'set-col set-col--box';
            right.appendChild(caption('WADAH SET', set.length));

            var box = document.createElement('div');
            box.className = 'set-box';

            if (!set.length) {
                var empty = document.createElement('span');
                empty.className = 'set-box-empty';
                empty.textContent = 'KOSONG';
                box.appendChild(empty);
            }

            set.forEach(function (value) {
                var classes = ['set-chip', 'set-chip--stored'];
                if (action === 'ADD' && value === currentItem) {
                    classes.push('is-new');
                }
                if (action === 'REJECT' && value === currentItem) {
                    classes.push('is-duplicate');
                }
                box.appendChild(makeChip(value, classes.join(' ')));
            });

            right.appendChild(box);

            /* ------------------------------------------------ item ditolak */
            var rejectRow = document.createElement('div');
            rejectRow.className = 'set-rejected';

            var rejectLabel = document.createElement('span');
            rejectLabel.className = 'set-rejected-label';
            rejectLabel.textContent = 'DITOLAK: ' + rejected.length;
            rejectRow.appendChild(rejectLabel);

            rejected.forEach(function (value, index) {
                var isNew = action === 'REJECT' && index === rejected.length - 1 && value === currentItem;
                rejectRow.appendChild(makeChip(value,
                    'set-chip set-chip--rejected' + (isNew ? ' is-new' : '')));
            });

            right.appendChild(rejectRow);

            stage.appendChild(left);
            stage.appendChild(arrow);
            stage.appendChild(right);

            container.innerHTML = '';
            container.appendChild(stage);
        }
    };
})();
