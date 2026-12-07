/* Renderer Menu 6: graf SVG (simpul heksagon + edge) di kiri, panel Queue,
   Visited, dan Order di kanan. Visited hijau, simpul aktif kuning. */
(function () {
    var W = 640;

    function escapeHtml(text) {
        return String(text == null ? '' : text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    function positions(nodes, edges, start) {
        var adjacency = {};
        var distances = {};
        var map = {};
        var queue = [];
        var maxDepth = 0;

        nodes.forEach(function (node) {
            adjacency[node.id] = [];
        });

        edges.forEach(function (edge) {
            if (adjacency[edge.from] && adjacency[edge.to]) {
                adjacency[edge.from].push(edge.to);
                adjacency[edge.to].push(edge.from);
            }
        });

        if (adjacency[start]) {
            distances[start] = 0;
            queue.push(start);
        }

        while (queue.length) {
            var current = queue.shift();
            adjacency[current].forEach(function (neighbor) {
                if (distances[neighbor] == null) {
                    distances[neighbor] = distances[current] + 1;
                    maxDepth = Math.max(maxDepth, distances[neighbor]);
                    queue.push(neighbor);
                }
            });
        }

        var layers = {};
        nodes.forEach(function (node) {
            var layer = distances[node.id] == null ? maxDepth + 1 : distances[node.id];
            if (!layers[layer]) {
                layers[layer] = [];
            }
            layers[layer].push(node);
        });

        var layerNumbers = Object.keys(layers).map(Number);
        var lastLayer = Math.max.apply(null, layerNumbers);
        layerNumbers.forEach(function (layer) {
            var layerNodes = layers[layer];
            layerNodes.forEach(function (node, index) {
                map[node.id] = {
                    x: layerNodes.length === 1 ? W / 2 : 80 + (520 * index) / (layerNodes.length - 1),
                    y: 52 + layer * 66
                };
            });
        });

        return {
            nodes: map,
            height: Math.max(340, 106 + lastLayer * 66),
            lastLayer: lastLayer,
            maxDepth: maxDepth
        };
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
            var layout = positions(nodes, edges, state.start);
            var pos = layout.nodes;

            var stage = document.createElement('div');
            stage.className = 'bfs-stage';

            /* ------------------------------------------------------- graf */
            var graphWrap = document.createElement('div');
            graphWrap.className = 'bfs-graph-wrap';

            var label = document.createElement('p');
            label.className = 'bfs-label';
            label.textContent = 'GRAF · LAPISAN DEPTH BFS · START ' + (state.start || '—');
            graphWrap.appendChild(label);

            var svg = '<svg class="bfs-svg" viewBox="0 0 ' + W + ' ' + layout.height +
                '" role="img" aria-label="Graf BFS, simpul disusun berdasarkan depth">';

            for (var layer = 0; layer <= layout.lastLayer; layer++) {
                var layerLabel = layer > layout.maxDepth ? '?' : 'D' + layer;
                svg += '<text class="bfs-layer-label" x="14" y="' + (57 + layer * 66) + '">' +
                    layerLabel + '</text>';
            }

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
