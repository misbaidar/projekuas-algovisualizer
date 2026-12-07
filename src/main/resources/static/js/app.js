/* Orkestrasi UI: navigasi menu, input, simulasi, dan sinkronisasi player. */
(function () {
    var el = function (id) {
        return document.getElementById(id);
    };

    var state = {
        menus: [],
        menu: 'insertion-sort',
        mode: 'PRESET',
        response: null,
        meta: {},
        menuInfo: null
    };

    var player = new Player({ onChange: render });

    var CODE_FILES = {
        'insertion-sort': 'InsertionSort.java',
        'set': 'ManualSet.java',
        'linked-list': 'LinkedList.java',
        'bst': 'BinarySearchTree.java',
        'hash-table': 'HashTable.java',
        'graph-bfs': 'GraphBfs.java'
    };

    var LEGENDS = {
        'insertion-sort': [
            ['key', 'KEY'],
            ['compare', 'DIBANDINGKAN / DIGESER'],
            ['sorted', 'SUDAH TERURUT'],
            ['idle', 'BELUM TERURUT']
        ],
        'set': [
            ['key', 'ITEM AKTIF'],
            ['sorted', 'DITERIMA KE SET'],
            ['compare', 'DITOLAK / DUPLIKAT'],
            ['neutral', 'ANTREAN MENUNGGU'],
            ['idle', 'WADAH SET / ARAH MASUK']
        ],
        'linked-list': [
            ['key', 'HEAD / NODE AKTIF'],
            ['sorted', 'NODE BARU'],
            ['compare', 'NODE DIHAPUS / TAIL'],
            ['idle', 'CURR POINTER / NODE NORMAL']
        ],
        'bst': [
            ['key', 'CURR / NODE BARU MENUNGGU'],
            ['compare', 'NODE DIBANDINGKAN'],
            ['sorted', 'NODE BARU / TARGET DITEMUKAN'],
            ['idle', 'NODE NORMAL / JALUR AKTIF']
        ],
        'hash-table': [
            ['key', 'NODE / BUCKET AKTIF'],
            ['sorted', 'DITEMUKAN / NODE BARU'],
            ['compare', 'COLLISION'],
            ['idle', 'ENTRI DALAM RANTAI'],
            ['neutral', 'BUCKET KOSONG']
        ],
        'graph-bfs': [
            ['key', 'SIMPUL / EDGE AKTIF · FRONT'],
            ['sorted', 'VISITED / EDGE PENEMUAN'],
            ['queue', 'QUEUE / URUTAN BFS'],
            ['neutral', 'SIMPUL BELUM DIKUNJUNGI / EDGE LAIN']
        ]
    };

    /* ------------------------------------------------------------ helpers */

    function escapeHtml(text) {
        return String(text == null ? '' : text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    function setStatus(text, statusState) {
        var badge = el('status');
        badge.textContent = text;
        badge.setAttribute('data-state', statusState || text);
    }

    function showError(message) {
        el('error-box').textContent = message || '';
    }

    function updateModeUI() {
        document.querySelectorAll('.toggle-btn').forEach(function (button) {
            button.classList.toggle('is-active', button.dataset.mode === state.mode);
        });

        var manual = state.mode === 'MANUAL';
        el('preset-view').hidden = manual;
        el('manual-view').hidden = !manual;
        el('input-label').textContent = manual ? 'INPUT MANUAL' : 'DATA PRESET';

        if (manual && state.menuInfo && state.menuInfo.input) {
            var input = state.menuInfo.input;
            el('manual-input').placeholder = input.placeholder || '';
            el('input-hint').textContent = input.hint || '';
        }
    }

    function renderLegend(menuId) {
        var items = LEGENDS[menuId] || [];
        var legend = el('legend');
        legend.innerHTML = '';

        items.forEach(function (item) {
            var span = document.createElement('span');
            span.className = 'legend-item';
            span.innerHTML = '<i class="swatch swatch--' + item[0] + '"></i>' + item[1];
            legend.appendChild(span);
        });
    }

    function renderOption() {
        var block = el('option-block');
        var option = state.menuInfo && state.menuInfo.option;

        if (!option) {
            block.hidden = true;
            return;
        }

        block.hidden = false;
        el('option-label').textContent = option.label || 'OPSI';

        var select = el('option-select');
        select.innerHTML = '';

        (option.choices || []).forEach(function (choice) {
            var node = document.createElement('option');
            node.value = choice.value;
            node.textContent = choice.label;
            select.appendChild(node);
        });
    }

    function renderNav() {
        var nav = el('menu-nav');
        nav.innerHTML = '';

        state.menus.forEach(function (menu) {
            var tab = document.createElement('button');
            tab.type = 'button';
            tab.className = 'menu-tab';
            tab.dataset.id = menu.id;

            var locked = menu.status !== 'READY';

            tab.innerHTML =
                '<span class="menu-no">MENU ' + String(menu.no).padStart(2, '0') + '</span>' +
                '<span class="menu-title">' + escapeHtml(menu.title) + '</span>' +
                '<span class="menu-cat">' + escapeHtml(menu.category) + '</span>' +
                (locked ? '<span class="badge-lock">LOCKED</span>' : '');

            if (locked) {
                tab.classList.add('is-locked');
                tab.disabled = true;
                tab.title = 'Menu ini belum tersedia (COMING SOON).';
            } else if (menu.id === state.menu) {
                tab.classList.add('is-active');
            }

            tab.addEventListener('click', function () {
                if (locked) {
                    return;
                }
                selectMenu(menu.id);
            });

            nav.appendChild(tab);
        });
    }

    function selectMenu(menuId) {
        var menu = state.menus.find(function (item) {
            return item.id === menuId;
        });
        if (!menu) {
            return;
        }

        state.menu = menu.id;
        state.menuInfo = menu;
        state.mode = 'PRESET';
        state.meta = {};

        el('preset-chips').textContent = '[ ' + (menu.preset || []).join(', ') + ' ]';
        el('canvas-title').textContent = 'CANVAS // ' + menu.title;
        el('code-meta').textContent = CODE_FILES[menu.id] || '—';
        renderLegend(menu.id);
        renderOption();

        document.querySelectorAll('.menu-tab').forEach(function (tab) {
            tab.classList.toggle('is-active', tab.dataset.id === menu.id);
        });

        updateModeUI();
        showError('');
        runSimulation();
    }

    /* -------------------------------------------------------------- input */

    function parseNumbers(value) {
        var raw = String(value || '').trim();
        if (!raw) {
            return { error: 'Input manual masih kosong. Masukkan angka yang dipisahkan koma.' };
        }

        var tokens = raw.split(/[\s,]+/).filter(function (token) {
            return token.length > 0;
        });

        var info = (state.menuInfo && state.menuInfo.input) || {};
        var maxItems = info.maxItems || 10;
        var minValue = info.minValue == null ? 1 : info.minValue;
        var maxValue = info.maxValue == null ? 99 : info.maxValue;
        var unit = state.menu === 'linked-list' || state.menu === 'bst' ? 'node' : 'angka';

        if (tokens.length > maxItems) {
            return {
                error: 'Maksimal ' + maxItems + ' ' + unit + ', kamu memasukkan '
                    + tokens.length + ' ' + unit + '.'
            };
        }

        var values = [];
        for (var i = 0; i < tokens.length; i++) {
            var token = tokens[i];
            if (!/^-?\d+$/.test(token)) {
                return { error: "'" + token + "' bukan angka bulat. Gunakan angka " + minValue + '–' + maxValue + '.' };
            }
            var number = parseInt(token, 10);
            if (number < minValue || number > maxValue) {
                return { error: 'Nilai ' + number + ' di luar batas ' + minValue + '–' + maxValue + '.' };
            }
            values.push(number);
        }

        return { values: values };
    }

    function parseItems(value) {
        var raw = String(value || '').trim();
        if (!raw) {
            return { error: 'Input manual masih kosong. Masukkan item dipisahkan koma.' };
        }

        var tokens = raw.split(',').map(function (token) {
            return token.trim();
        });

        var info = (state.menuInfo && state.menuInfo.input) || {};
        var maxItems = info.maxItems || 8;

        if (tokens.some(function (token) {
            return token.length === 0;
        })) {
            return { error: 'Ada item kosong (koma ganda atau koma di ujung). Isi setiap item.' };
        }

        if (tokens.length > maxItems) {
            return { error: 'Maksimal ' + maxItems + ' item, kamu memasukkan ' + tokens.length + ' item.' };
        }

        return { values: tokens };
    }

    /* ----------------------------------------------------------- simulasi */

    function runSimulation() {
        var payload;

        if (state.mode === 'MANUAL') {
            var inputType = (state.menuInfo && state.menuInfo.input && state.menuInfo.input.type) || 'number';
            var parsed = inputType === 'text'
                ? parseItems(el('manual-input').value)
                : parseNumbers(el('manual-input').value);
            if (parsed.error) {
                showError(parsed.error);
                setStatus('ERROR', 'ERROR');
                return;
            }
            payload = { mode: 'MANUAL', data: parsed.values };
        } else {
            payload = { mode: 'PRESET', data: [] };
        }

        if (state.menuInfo && state.menuInfo.option) {
            payload.options = {};
            payload.options[state.menuInfo.option.key] = el('option-select').value;
        }

        showError('');
        setStatus('SIMULATING', 'SIMULATING');

        API.simulate(state.menu, payload)
            .then(function (response) {
                state.response = response;
                state.meta = response.meta || {};
                Tracer.render(el('code-view'), response.sourceCode);
                player.load(response.snapshots);
                setStatus('READY', 'READY');
            })
            .catch(function (error) {
                showError(error.message);
                setStatus('ERROR', 'ERROR');
            });
    }

    /* ------------------------------------------------------------- render */

    function updatePlayerUI() {
        var total = player.snapshots.length;
        var current = total ? player.index + 1 : 0;

        el('step-counter').textContent =
            'STEP ' + String(current).padStart(2, '0') + ' / ' + String(total).padStart(2, '0');

        el('btn-play').textContent = player.playing ? 'PAUSE' : 'PLAY';
        el('btn-play').classList.toggle('btn--yellow', player.playing);

        el('btn-reset').disabled = total === 0 || player.index === 0;
        el('btn-prev').disabled = total === 0 || player.index === 0;
        el('btn-next').disabled = total === 0 || player.index >= total - 1;
        el('btn-play').disabled = total === 0;
    }

    function render() {
        updatePlayerUI();

        var snapshot = player.current();
        if (!snapshot) {
            el('canvas').innerHTML = '<p class="empty-state">TEKAN <b>SIMULATE</b> UNTUK MULAI</p>';
            el('terminal-log').textContent = 'Menunggu simulasi...';
            el('canvas-meta').textContent = 'n = 0';
            return;
        }

        if (state.menu === 'set') {
            SetRenderer.render(el('canvas'), snapshot);
        } else if (state.menu === 'linked-list') {
            LinkedListRenderer.render(el('canvas'), snapshot);
        } else if (state.menu === 'bst') {
            BstRenderer.render(el('canvas'), snapshot);
        } else if (state.menu === 'hash-table') {
            HashRenderer.render(el('canvas'), snapshot);
        } else if (state.menu === 'graph-bfs') {
            GraphRenderer.render(el('canvas'), snapshot);
        } else {
            SortRenderer.render(el('canvas'), snapshot);
        }
        Tracer.setActiveLine(snapshot.activeLine);

        el('terminal-log').innerHTML =
            '<span class="log-step">[' + String(snapshot.stepNumber).padStart(2, '0') + ']</span> ' +
            escapeHtml(snapshot.description);

        var snapshotState = snapshot.state || {};
        if (state.menu === 'set') {
            var setSize = Array.isArray(snapshotState.set) ? snapshotState.set.length : 0;
            el('canvas-meta').textContent = '|SET| = ' + setSize + ' · LINE ' + snapshot.activeLine;
        } else if (state.menu === 'linked-list') {
            el('canvas-meta').textContent =
                'n = ' + (snapshotState.size || 0) + ' · LINE ' + snapshot.activeLine;
        } else if (state.menu === 'bst') {
            el('canvas-meta').textContent =
                'n = ' + (snapshotState.size || 0) + ' · h = ' + (snapshotState.height || 0) +
                ' · LINE ' + snapshot.activeLine;
        } else if (state.menu === 'hash-table') {
            el('canvas-meta').textContent =
                'bucket ' + (snapshotState.occupied || 0) + '/' + (snapshotState.size || 7) +
                ' · key ' + (snapshotState.nodes || 0) +
                ' · collision ' + (snapshotState.collisions || 0) + ' · LINE ' + snapshot.activeLine;
        } else if (state.menu === 'graph-bfs') {
            el('canvas-meta').textContent =
                'visited ' + (snapshotState.visited ? snapshotState.visited.length : 0) +
                '/' + (snapshotState.size || 0) +
                ' · queue ' + (snapshotState.queue ? snapshotState.queue.length : 0) +
                ' · LINE ' + snapshot.activeLine;
        } else {
            el('canvas-meta').textContent =
                'n = ' + (snapshotState.length || 0) + ' · LINE ' + snapshot.activeLine;
        }
    }

    /* --------------------------------------------------------------- wiring */

    function init() {
        el('mode-toggle').addEventListener('click', function (event) {
            var button = event.target.closest('.toggle-btn');
            if (!button) {
                return;
            }
            state.mode = button.dataset.mode;
            updateModeUI();
            showError('');
        });

        el('btn-simulate').addEventListener('click', runSimulation);

        el('manual-input').addEventListener('keydown', function (event) {
            if (event.key === 'Enter') {
                runSimulation();
            }
        });

        el('btn-reset').addEventListener('click', function () {
            player.reset();
        });
        el('btn-prev').addEventListener('click', function () {
            player.prev();
        });
        el('btn-next').addEventListener('click', function () {
            player.next();
        });
        el('btn-play').addEventListener('click', function () {
            player.toggle();
        });

        el('speed').addEventListener('input', function (event) {
            var speed = parseFloat(event.target.value);
            player.setSpeed(speed);
            el('speed-value').textContent = speed.toFixed(1) + 'x';
        });

        player.setSpeed(parseFloat(el('speed').value));
        updatePlayerUI();

        API.menus()
            .then(function (menus) {
                state.menus = menus;
                renderNav();
                selectMenu('insertion-sort');
            })
            .catch(function (error) {
                showError(error.message);
                setStatus('ERROR', 'ERROR');
            });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
