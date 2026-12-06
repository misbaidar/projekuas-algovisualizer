/* Renderer Menu 4: node BST + edge SVG. Garis menyala mengikuti jalur perbandingan
   kiri (<) / kanan (>) dan hijau saat node baru tersambung atau target ditemukan. */
(function () {
    var COL = 96;      // jarak antar kolom (indeks in-order)
    var ROW = 98;      // jarak antar level
    var PAD_X = 46;
    var PAD_Y = 32;
    var BOX_W = 60;
    var BOX_H = 48;

    function nodeMap(nodes) {
        var map = {};
        nodes.forEach(function (node) {
            map[Number(node.id)] = node;
        });
        return map;
    }

    function centreX(node) {
        return PAD_X + COL / 2 + Number(node.order) * COL;
    }

    function centreY(node) {
        return PAD_Y + BOX_H / 2 + Number(node.depth) * ROW;
    }

    function buildEdge(parent, child, isActive, isDone) {
        var line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
        line.setAttribute('x1', centreX(parent));
        line.setAttribute('y1', centreY(parent) + BOX_H / 2);
        line.setAttribute('x2', centreX(child));
        line.setAttribute('y2', centreY(child) - BOX_H / 2);
        line.setAttribute('class', 'bst-edge' + (isDone ? ' is-done' : (isActive ? ' is-active' : '')));
        return line;
    }

    window.BstRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var nodes = Array.isArray(state.nodes) ? state.nodes : [];
            var pointers = snapshot.pointers || {};
            var highlighted = (snapshot.highlightedIds || []).map(Number);
            var path = Array.isArray(pointers.path) ? pointers.path.map(Number) : [];
            var action = pointers.action || '';

            var stage = document.createElement('div');
            stage.className = 'bst-stage';

            if (state.pending != null) {
                var pending = document.createElement('div');
                pending.className = 'bst-pending';
                pending.textContent = 'NODE BARU (' + state.pending + ') // MENUNGGU DISAMBUNGKAN';
                stage.appendChild(pending);
            }

            if (!nodes.length) {
                var empty = document.createElement('p');
                empty.className = 'bst-empty';
                empty.textContent = 'TREE KOSONG // root = null';
                stage.appendChild(empty);

                container.innerHTML = '';
                container.appendChild(stage);
                return;
            }

            var map = nodeMap(nodes);
            var maxDepth = 0;
            nodes.forEach(function (node) {
                maxDepth = Math.max(maxDepth, Number(node.depth) || 0);
            });

            var cols = nodes.length;
            var width = PAD_X * 2 + cols * COL;
            var height = PAD_Y * 2 + (maxDepth + 1) * ROW;

            var scroll = document.createElement('div');
            scroll.className = 'bst-scroll';

            var tree = document.createElement('div');
            tree.className = 'bst-tree';
            tree.style.width = width + 'px';
            tree.style.height = height + 'px';

            var svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
            svg.setAttribute('class', 'bst-edges');
            svg.setAttribute('width', width);
            svg.setAttribute('height', height);
            svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
            svg.setAttribute('aria-hidden', 'true');

            var pathPairs = {};
            for (var i = 0; i < path.length - 1; i++) {
                pathPairs[path[i] + '>' + path[i + 1]] = true;
            }

            nodes.forEach(function (parent) {
                [parent.left, parent.right].forEach(function (childId) {
                    if (childId == null || !map[Number(childId)]) {
                        return;
                    }
                    var child = map[Number(childId)];
                    var isActive = !!pathPairs[Number(parent.id) + '>' + Number(child.id)];
                    var isDone = isActive && (action === 'LINK' || action === 'FOUND' || action === 'DONE');
                    svg.appendChild(buildEdge(parent, child, isActive, isDone));
                });
            });

            tree.appendChild(svg);

            nodes.forEach(function (node) {
                var id = Number(node.id);

                var wrap = document.createElement('div');
                wrap.className = 'bst-node-wrap';
                wrap.style.left = centreX(node) + 'px';
                wrap.style.top = centreY(node) + 'px';

                var pointerName = null;
                if (Number(pointers.curr) === id) {
                    pointerName = 'CURR';
                } else if (Number(pointers.root) === id) {
                    pointerName = 'ROOT';
                }
                if (pointerName) {
                    var label = document.createElement('span');
                    label.className = 'bst-node-label';
                    label.textContent = pointerName;
                    wrap.appendChild(label);
                }

                var box = document.createElement('div');
                box.className = 'bst-node';

                if (path.indexOf(id) !== -1) {
                    box.classList.add('is-path');
                }
                if (Number(pointers.curr) === id) {
                    box.classList.add('is-current');
                }
                if (highlighted.indexOf(id) !== -1) {
                    if (action === 'LINK') {
                        box.classList.add('is-new');
                    } else if (action === 'FOUND' || action === 'DONE') {
                        box.classList.add('is-found');
                    } else if (action === 'LEFT' || action === 'RIGHT' || action === 'DUP') {
                        box.classList.add('is-compare');
                    }
                }

                box.textContent = String(node.value);
                wrap.appendChild(box);

                tree.appendChild(wrap);
            });

            scroll.appendChild(tree);
            stage.appendChild(scroll);

            var parts = ['size = ' + nodes.length, 'tinggi = ' + (maxDepth + 1)];
            if (pointers.key != null) {
                parts.push('target = ' + pointers.key);
            }
            if (pointers.curr != null && map[Number(pointers.curr)]) {
                var curr = map[Number(pointers.curr)];
                parts.push('curr = #' + curr.id + ' (' + curr.value + ')');
            }
            if (pointers.found != null && map[Number(pointers.found)]) {
                parts.push('ditemukan = #' + pointers.found);
            }

            var note = document.createElement('p');
            note.className = 'bst-note';
            note.textContent = parts.join(' · ');
            stage.appendChild(note);

            container.innerHTML = '';
            container.appendChild(stage);
        }
    };
})();
