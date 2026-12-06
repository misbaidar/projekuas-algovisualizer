/* Renderer Menu 3: node DATA | NEXT, panah SVG, pointer HEAD / CURR. */
(function () {
    var ARROW_SVG = '<svg viewBox="0 0 44 20" width="44" height="20" aria-hidden="true">' +
        '<line x1="2" y1="10" x2="27" y2="10" stroke="currentColor" stroke-width="3" stroke-dasharray="6 4"/>' +
        '<polygon points="27,3 42,10 27,17" fill="currentColor"/></svg>';

    function arrow() {
        var wrap = document.createElement('div');
        wrap.className = 'll-arrow';
        wrap.innerHTML = ARROW_SVG;
        return wrap;
    }

    function nodeById(nodes, id) {
        for (var i = 0; i < nodes.length; i++) {
            if (Number(nodes[i].id) === Number(id)) {
                return nodes[i];
            }
        }
        return null;
    }

    function pointerNames(pointers, id) {
        var names = [];
        Object.keys(pointers || {}).forEach(function (key) {
            if (key === 'action' || key === 'newNode') {
                return;
            }
            if (Number(pointers[key]) === id) {
                names.push(key.toUpperCase());
            }
        });
        return names;
    }

    window.LinkedListRenderer = {
        render: function (container, snapshot) {
            var state = snapshot.state || {};
            var nodes = Array.isArray(state.nodes) ? state.nodes : [];
            var pointers = snapshot.pointers || {};
            var highlighted = (snapshot.highlightedIds || []).map(Number);
            var action = pointers.action || '';

            var stage = document.createElement('div');
            stage.className = 'll-stage';

            var chain = document.createElement('div');
            chain.className = 'll-chain';

            if (!nodes.length) {
                var empty = document.createElement('p');
                empty.className = 'll-empty';
                empty.textContent = 'LIST KOSONG // head = null';
                chain.appendChild(empty);
            }

            nodes.forEach(function (node, index) {
                var id = Number(node.id);
                var isHighlighted = highlighted.indexOf(id) !== -1;

                var wrap = document.createElement('div');
                wrap.className = 'll-node-wrap';

                var pointerRow = document.createElement('div');
                pointerRow.className = 'll-ptrs';
                pointerNames(pointers, id).forEach(function (name) {
                    var tag = document.createElement('span');
                    tag.className = 'll-ptr' + (name === 'CURR' ? ' ll-ptr--curr' : '');
                    tag.textContent = name;
                    pointerRow.appendChild(tag);
                });
                wrap.appendChild(pointerRow);

                var box = document.createElement('div');
                box.className = 'll-node';
                if (isHighlighted && action === 'DELETE') {
                    box.classList.add('is-removed');
                } else if (isHighlighted && action === 'LINK') {
                    box.classList.add('is-new');
                }
                if (Number(pointers.curr) === id) {
                    box.classList.add('is-current');
                }
                if (Number(pointers.head) === id) {
                    box.classList.add('is-head');
                }

                var data = document.createElement('span');
                data.className = 'll-data';
                data.textContent = String(node.data);

                var next = document.createElement('span');
                next.className = 'll-next';

                var nextLabel = document.createElement('span');
                nextLabel.className = 'll-next-label';
                nextLabel.textContent = 'NEXT';

                var nextId = document.createElement('span');
                nextId.className = 'll-next-id';
                nextId.textContent = node.nextId == null ? 'NULL' : String(node.nextId);

                next.appendChild(nextLabel);
                next.appendChild(nextId);

                box.appendChild(data);
                box.appendChild(next);
                wrap.appendChild(box);

                var indexLabel = document.createElement('span');
                indexLabel.className = 'll-index';
                indexLabel.textContent = '#' + node.id;
                wrap.appendChild(indexLabel);

                chain.appendChild(wrap);

                if (index < nodes.length - 1) {
                    var link = arrow();
                    if (Number(pointers.curr) === id) {
                        link.classList.add('is-active');
                    }
                    chain.appendChild(link);
                }
            });

            if (nodes.length) {
                var tailArrow = arrow();
                tailArrow.classList.add('is-tail');
                chain.appendChild(tailArrow);

                var nullNode = document.createElement('span');
                nullNode.className = 'll-null';
                nullNode.textContent = 'NULL';
                chain.appendChild(nullNode);
            }

            stage.appendChild(chain);

            var parts = ['size = ' + nodes.length];
            var headNode = pointers.head == null ? null : nodeById(nodes, pointers.head);
            if (headNode) {
                parts.push('head = #' + headNode.id + ' (' + headNode.data + ')');
            }
            var currNode = pointers.curr == null ? null : nodeById(nodes, pointers.curr);
            if (currNode) {
                parts.push('curr = #' + currNode.id + ' (' + currNode.data + ')');
            }

            var note = document.createElement('p');
            note.className = 'll-note';
            note.textContent = parts.join(' · ');
            stage.appendChild(note);

            container.innerHTML = '';
            container.appendChild(stage);
        }
    };
})();
