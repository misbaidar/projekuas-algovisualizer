/* Renderer Menu 5: kotak kalkulasi key % 7, tabel bucket 0–6 berisi rantai node
   (separate chaining), dan penelusuran rantai saat mode SEARCH. */
(function () {
    function detail(label, value) {
        var chip = document.createElement('span');
        chip.className = 'hash-detail';

        var name = document.createElement('span');
        name.className = 'hash-detail-label';
        name.textContent = label;

        var val = document.createElement('span');
        val.className = 'hash-detail-value';
        val.textContent = String(value);

        chip.appendChild(name);
        chip.appendChild(val);
        return chip;
    }

    function bucketChainText(bucket) {
        if (!bucket.chain.length) {
            return 'null';
        }
        return bucket.chain.map(function (n) { return n.key + ':' + n.value; }).join(' → ') + ' → null';
    }

    function findNode(bucket, id) {
        var found = null;
        (bucket ? bucket.chain : []).forEach(function (n) {
            if (Number(n.id) === id) {
                found = n;
            }
        });
        return found;
    }

    window.HashRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var buckets = Array.isArray(state.buckets) ? state.buckets : [];
            var pointers = snapshot.pointers || {};
            var highlighted = (snapshot.highlightedIds || []).map(Number);
            var action = pointers.action || '';
            var isSearch = state.operation === 'SEARCH';
            var activeIndex = pointers.index == null ? null : Number(pointers.index);
            var activeBucket = activeIndex == null ? null : buckets[activeIndex];
            var activeNodeId = pointers.curr == null ? null : Number(pointers.curr);

            var stage = document.createElement('div');
            stage.className = 'hash-stage';

            /* ------------------------------------------------ kotak kalkulasi */
            var calc = document.createElement('div');
            calc.className = 'hash-calc';

            var calcTitle = document.createElement('span');
            calcTitle.className = 'hash-calc-title';
            calcTitle.textContent = isSearch ? 'PENCARIAN KEY' : 'KALKULASI HASH';
            calc.appendChild(calcTitle);

            var formula = document.createElement('div');
            formula.className = 'hash-formula';

            var formulaMain = document.createElement('span');
            formulaMain.className = 'hash-formula-main';
            formulaMain.textContent = state.key == null
                ? 'key % 7 = ?'
                : state.key + ' % 7 = ' + state.hash;

            var formulaIndex = document.createElement('span');
            formulaIndex.className = 'hash-formula-index';
            formulaIndex.textContent = state.index == null
                ? 'index = —'
                : 'index = ' + state.index;

            formula.appendChild(formulaMain);
            formula.appendChild(formulaIndex);

            if (isSearch && state.found === true) {
                var foundNode = findNode(activeBucket, activeNodeId);
                var found = document.createElement('span');
                found.className = 'hash-result is-found';
                found.textContent = 'DITEMUKAN · VALUE ' + (foundNode ? '"' + foundNode.value + '"' : '—');
                formula.appendChild(found);
            } else if (isSearch && state.found === false) {
                var missing = document.createElement('span');
                missing.className = 'hash-result is-missing';
                missing.textContent = 'TIDAK DITEMUKAN';
                formula.appendChild(missing);
            }

            calc.appendChild(formula);

            var details = document.createElement('div');
            details.className = 'hash-details';
            details.appendChild(detail('COLLISION', state.collisions == null ? 0 : state.collisions));
            details.appendChild(detail('BUCKET TERISI', (state.occupied == null ? 0 : state.occupied) + ' / ' + (state.size || 7)));
            details.appendChild(detail('TOTAL KEY', state.nodes == null ? 0 : state.nodes));
            details.appendChild(detail(isSearch ? 'STEPS' : 'RANTAI',
                isSearch ? (state.steps == null ? 0 : state.steps) : (activeBucket ? activeBucket.chain.length : 0)));
            calc.appendChild(details);

            if (action === 'COLLISION' && activeBucket) {
                var notice = document.createElement('p');
                notice.className = 'hash-notice';
                notice.textContent = 'COLLISION → KEY TETAP DI BUCKET ' + activeIndex
                    + ' · RANTAI: ' + bucketChainText(activeBucket);
                calc.appendChild(notice);
            } else if (isSearch && action === 'CHECK' && activeNodeId != null) {
                var checking = findNode(activeBucket, activeNodeId);
                if (checking) {
                    var note = document.createElement('p');
                    note.className = 'hash-notice';
                    note.textContent = 'PERIKSA NODE ' + checking.key + ':' + checking.value
                        + (checking.key === state.target ? ' == ' : ' ≠ ') + state.target;
                    calc.appendChild(note);
                }
            }

            stage.appendChild(calc);

            /* -------------------------------------------------- tabel bucket */
            var tableTitle = document.createElement('p');
            tableTitle.className = 'hash-table-title';
            tableTitle.textContent = 'TABEL BUCKET 0–' + ((state.size || 7) - 1) + ' (RANTAI / CHAINING)';
            stage.appendChild(tableTitle);

            var list = document.createElement('div');
            list.className = 'hash-buckets';

            buckets.forEach(function (bucket) {
                var index = Number(bucket.index);
                var isActive = activeIndex === index;

                var row = document.createElement('div');
                row.className = 'hash-bucket';
                if (!bucket.chain.length) {
                    row.classList.add('is-empty');
                }
                if (isActive && bucket.chain.length) {
                    row.classList.add('is-active');
                }
                if (action === 'COLLISION' && isActive) {
                    row.classList.add('is-collision');
                }

                var indexLabel = document.createElement('span');
                indexLabel.className = 'hash-bucket-index';
                indexLabel.textContent = String(index);
                row.appendChild(indexLabel);

                var chain = document.createElement('div');
                chain.className = 'hash-chain';

                if (!bucket.chain.length) {
                    var empty = document.createElement('span');
                    empty.className = 'hash-null';
                    empty.textContent = 'null';
                    chain.appendChild(empty);
                } else {
                    bucket.chain.forEach(function (node) {
                        var box = document.createElement('div');
                        box.className = 'hash-node';

                        var keyLabel = document.createElement('span');
                        keyLabel.className = 'hash-node-key';
                        keyLabel.textContent = String(node.key);

                        var valueLabel = document.createElement('span');
                        valueLabel.className = 'hash-node-value';
                        valueLabel.textContent = '"' + node.value + '"';

                        box.appendChild(keyLabel);
                        box.appendChild(valueLabel);

                        var id = Number(node.id);
                        if (activeNodeId === id) {
                            box.classList.add('is-check');
                        }
                        if (highlighted.indexOf(id) !== -1) {
                            if (action === 'PLACE') {
                                box.classList.add('is-placed');
                            } else if (action === 'FOUND') {
                                box.classList.add('is-found');
                            }
                        }

                        chain.appendChild(box);

                        var arrow = document.createElement('span');
                        arrow.className = 'hash-arrow';
                        arrow.textContent = '→';
                        chain.appendChild(arrow);
                    });

                    var tail = document.createElement('span');
                    tail.className = 'hash-null';
                    tail.textContent = 'null';
                    chain.appendChild(tail);
                }

                row.appendChild(chain);
                list.appendChild(row);
            });

            stage.appendChild(list);

            /* ------------------------------------------------------ catatan */
            var parts = [];
            if (state.key != null) {
                parts.push((isSearch ? 'target = ' : 'key = ') + state.key);
            }
            if (state.hash != null) {
                parts.push('bucket = ' + state.hash);
            }
            parts.push('collision = ' + (state.collisions == null ? 0 : state.collisions));
            if (activeBucket) {
                parts.push('rantai aktif: ' + bucketChainText(activeBucket));
            }

            var note = document.createElement('p');
            note.className = 'hash-note';
            note.textContent = parts.join(' · ');
            stage.appendChild(note);

            container.innerHTML = '';
            container.appendChild(stage);
        }
    };
})();
