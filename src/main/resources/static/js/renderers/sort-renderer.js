/* Renderer Menu 1: Insertion Sort sebagai diagram batang pixel. */
(function () {
    var BAR_MAX_HEIGHT = 210;

    function pointerLabels(pointers, index) {
        var labels = [];
        Object.keys(pointers || {}).forEach(function (key) {
            if (key === 'keyPosition') {
                return;
            }
            var value = Number(pointers[key]);
            if (!Number.isNaN(value) && value === index) {
                labels.push(key);
            }
        });
        return labels.join(' ');
    }

    window.SortRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var array = Array.isArray(state.array) ? state.array : [];
            var sortedUntil = Number(state.sortedUntil) || 0;
            var pointers = snapshot.pointers || {};
            var highlighted = (snapshot.highlightedIds || []).map(Number);
            var keyIndex = pointers.key !== undefined
                ? Number(pointers.keyPosition !== undefined ? pointers.keyPosition : pointers.i)
                : -1;
            var max = Math.max.apply(null, array.concat([1]));
            var allSorted = array.length > 0 && sortedUntil >= array.length;

            var bars = document.createElement('div');
            bars.className = 'bars';

            array.forEach(function (value, index) {
                var compared = highlighted.indexOf(index) !== -1;
                var isKey = index === keyIndex;
                var isSorted = index < sortedUntil;

                var column = document.createElement('div');
                column.className = 'bar-col';

                var pointer = document.createElement('div');
                pointer.className = 'bar-ptr';
                pointer.textContent = pointerLabels(pointers, index);

                var label = document.createElement('div');
                label.className = 'bar-value';
                label.textContent = String(value);

                var bar = document.createElement('div');
                bar.className = 'bar';
                if (allSorted || isSorted) {
                    bar.classList.add('is-sorted');
                } else if (isKey) {
                    bar.classList.add('is-key');
                } else if (compared) {
                    bar.classList.add('is-compared');
                }
                bar.style.height = Math.max(12, Math.round((value / max) * BAR_MAX_HEIGHT)) + 'px';

                var indexLabel = document.createElement('div');
                indexLabel.className = 'bar-index';
                indexLabel.textContent = String(index);

                column.appendChild(pointer);
                column.appendChild(label);
                column.appendChild(bar);
                column.appendChild(indexLabel);
                bars.appendChild(column);
            });

            container.innerHTML = '';
            container.appendChild(bars);
        }
    };
})();
