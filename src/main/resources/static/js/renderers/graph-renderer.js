/* Renderer Menu 6: graf SVG (simpul heksagon + edge) di kiri, panel Queue,
   Visited, dan Order di kanan. Visited hijau, simpul aktif kuning. */
(function () {
    var W = 640;
    var H = 340;
    var CX = 320;
    var CY = 170;
    var RADIUS = 118;

    function escapeHtml(text) {
        return String(text == null ? '' : text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    function positions(nodes) {
        var map = {};
        var total = nodes.length || 1;
        nodes.forEach(function (node, i) {
            var angle = -Math.PI / 2 + (2 * Math.PI * i) / total;
            map[node.id] = {
                x: CX + RADIUS * Math.cos(angle),
                y: CY + RADIUS * Math.sin(angle)
            };
        });
        return map;
    }

    function edgeMatches(activeEdge, edge) {
        if (!activeEdge) {
            return false;
        }
        return activeEdge === edge.from + '-' + edge.to || activeEdge === edge.to + '-' + edge.from;
    }

    function chips(container, items, extraClass) {
        if (!items.length) {
            var empty = document.createElement('span');
            empty.className = 'bfs-empty';
            empty.textContent = 'KOSONG';
            container.appendChild(empty);
            return;
        }

        items.forEach(function (item, index) {
            var chip = document.createElement('span');
            chip.className = 'bfs-chip' + (extraClass ? ' ' + extraClass : '');
            if (extraClass === 'is-queue' && index === 0) {
                chip.classList.add('is-front');
            }
            chip.textContent = extraClass === 'is-order' ? (index + 1) + '. ' + item : item;
            container.appendChild(chip);
        });
    }

    function box(title, note) {
        var wrap = document.createElement('div');
        wrap.className = 'bfs-box';

        var heading = document.createElement('span');
        heading.className = 'bfs-box-title';
        heading.textContent = title;

        if (note) {
            var em = document.createElement('em');
            em.textContent = note;
            heading.appendChild(em);
        }

        wrap.appendChild(heading);

        var body = document.createElement('div');
        body.className = 'bfs-body';
        wrap.appendChild(body);

        return { wrap: wrap, body: body };
    }

    window.GraphRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var nodes = Array.isArray(state.nodes) ? state.nodes : [];
            var edges = Array.isArray(state.edges) ? state.edges : [];
            var queue = Array.isArray(state.queue) ? state.queue : [];
            var visited = Array.isArray(state.visited) ? state.visited : [];
            var order = Array.isArray(state.order) ? state.order : [];
            var current = state.current;
            var activeEdge = state.activeEdge;
            var pos = positions(nodes);

            var stage = document.createElement('div');
            stage.className = 'bfs-stage';

            /* ------------------------------------------------------- graf */
            var graphWrap = document.createElement('div');
            graphWrap.className = 'bfs-graph-wrap';

            var label = document.createElement('p');
            label.className = 'bfs-label';
            label.textContent = 'GRAF · ADJACENCY LIST · START ' + (state.start || '—');
            graphWrap.appendChild(label);

            var svg = '<svg class="bfs-svg" viewBox="0 0 ' + W + ' ' + H + '" role="img" aria-label="Graf BFS">';

            edges.forEach(function (edge) {
                var from = pos[edge.from];
                var to = pos[edge.to];
                if (!from || !to) {
                    return;
                }
                var cls = 'bfs-edge';
                if (edge.tree) {
                    cls += ' is-tree';
                }
                if (edgeMatches(activeEdge, edge)) {
                    cls += ' is-active';
                }
                svg += '<line class="' + cls + '" x1="' + from.x + '" y1="' + from.y +
                    '" x2="' + to.x + '" y2="' + to.y + '" />';
            });

            nodes.forEach(function (node) {
                var point = pos[node.id];
                var cls = 'bfs-node-group';
                if (node.visited) {
                    cls += ' is-visited';
                }
                if (node.inQueue) {
                    cls += ' is-queued';
                }
                if (node.current || node.id === current) {
                    cls += ' is-current';
                }

                svg += '<g class="' + cls + '">';
                svg += '<rect class="bfs-node-rect" x="' + (point.x - 22) + '" y="' + (point.y - 22) +
                    '" width="44" height="44" />';
                svg += '<text class="bfs-node-label" x="' + point.x + '" y="' + (point.y + 1) + '">' +
                    escapeHtml(node.id) + '</text>';
                svg += '<text class="bfs-depth" x="' + point.x + '" y="' + (point.y + 36) + '">' +
                    (node.depth == null ? 'd—' : 'd' + node.depth) + '</text>';
                if (node.current || node.id === current) {
                    svg += '<text class="bfs-tag" x="' + point.x + '" y="' + (point.y - 30) + '">CURR</text>';
                }
                svg += '</g>';
            });

            svg += '</svg>';
            graphWrap.innerHTML += svg;
            stage.appendChild(graphWrap);

            /* ------------------------------------------------------ panel */
            var panel = document.createElement('div');
            panel.className = 'bfs-panel';

            var queueBox = box('QUEUE', 'FRONT → REAR');
            chips(queueBox.body, queue, 'is-queue');
            panel.appendChild(queueBox.wrap);

            var visitedBox = box('VISITED', visited.length + ' / ' + nodes.length);
            chips(visitedBox.body, visited, 'is-visited');
            panel.appendChild(visitedBox.wrap);

            var orderBox = box('ORDER', order.length + ' simpul');
            chips(orderBox.body, order, 'is-order');
            panel.appendChild(orderBox.wrap);

            stage.appendChild(panel);

            container.innerHTML = '';
            container.appendChild(stage);
        }
    };
})();
