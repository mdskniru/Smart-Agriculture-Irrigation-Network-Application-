const NS = 'http://www.w3.org/2000/svg';
const el = (name, attrs = {}) => {
  const node = document.createElementNS(NS, name);
  for (const [key, value] of Object.entries(attrs)) node.setAttribute(key, String(value));
  return node;
};

function point(node, index, total) {
  if (node.x !== null && node.x !== '' && node.y !== null && node.y !== '' && Number.isFinite(+node.x) && Number.isFinite(+node.y)) return { x: +node.x, y: +node.y };
  const cols = Math.max(1, Math.ceil(Math.sqrt(total * 1.5)));
  const row = Math.floor(index / cols), col = index % cols;
  return { x: 150 + col * Math.min(190, 700 / Math.max(1, cols - 1)), y: 100 + row * 145 + (col % 2) * 25 };
}

export function renderGraph(svg, nodes, edges, { interactive = false, panEnabled = true, selectedNode = '', edgeClick = null, nodeClick = null, positionsChanged = null, zoom = 1, onZoom = null, stepState = null } = {}) {
  svg.replaceChildren();
  svg.setAttribute('viewBox', '0 0 1000 560');
  const root = el('g');
  svg.append(root);
  const pts = new Map(nodes.map((node, i) => [node.id, point(node, i, nodes.length)]));
  let scale = zoom || 1, tx = 500 - 500 * scale, ty = 280 - 280 * scale;
  const transform = () => root.setAttribute('transform', `translate(${tx} ${ty}) scale(${scale})`);
  transform();
  if (onZoom) svg.onwheel = event => {
    event.preventDefault();
    scale = Math.max(.55, Math.min(2.4, scale * (event.deltaY < 0 ? 1.1 : .9)));
    tx = 500 - 500 * scale; ty = 280 - 280 * scale;
    transform(); onZoom(scale);
  };
  for (const edge of edges) {
    const a = pts.get(edge.from), b = pts.get(edge.to);
    if (!a || !b) continue;
    const attrs = { 'data-from': edge.from, 'data-to': edge.to };
    const line = el('line', { x1: a.x, y1: a.y, x2: b.x, y2: b.y, class: `graph-edge ${stepState?.edgeClass?.(edge) || ''}`, 'data-edge-id': edge.id || `${edge.from}:${edge.to}`, ...attrs });
    if (edgeClick) line.addEventListener('click', event => { event.stopPropagation(); edgeClick(edge); });
    root.append(line);
    const label = el('text', { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2 - 8, class: 'edge-label', 'text-anchor': 'middle', ...attrs });
    label.textContent = `${Number(edge.length).toLocaleString()} m \u00b7 \u09f3${Number(edge.cost ?? Number(edge.length) * Number(edge.costPerMeter)).toLocaleString()}`;
    root.append(label);
  }
  nodes.forEach(node => {
    const p = pts.get(node.id);
    const group = el('g', { class: `node-group ${selectedNode === node.id ? 'selected' : ''}`, transform: `translate(${p.x} ${p.y})`, 'data-node': node.id });
    group.append(el('circle', { r: 20, class: `node-circle ${node.isMainSource ? 'source' : ''} ${stepState?.nodeClass?.(node) || ''}` }));
    const id = el('text', { y: 35, class: 'node-label-id' }); id.textContent = node.id; group.append(id);
    const name = el('text', { y: 48, class: 'node-label-name' }); name.textContent = (node.name || '').slice(0, 24); group.append(name);
    if (nodeClick) group.addEventListener('click', event => { event.stopPropagation(); nodeClick(node); });
    if (interactive) {
      let dragging = false;
      group.addEventListener('pointerdown', event => { event.stopPropagation(); dragging = true; group.setPointerCapture(event.pointerId); });
      group.addEventListener('pointermove', event => {
        if (!dragging) return;
        const rect = svg.getBoundingClientRect();
        const x = (event.clientX - rect.left) / rect.width * 1000;
        const y = (event.clientY - rect.top) / rect.height * 560;
        p.x = Math.max(30, Math.min(970, (x - tx) / scale));
        p.y = Math.max(40, Math.min(520, (y - ty) / scale));
        group.setAttribute('transform', `translate(${p.x} ${p.y})`);
        root.querySelectorAll(`[data-from="${CSS.escape(node.id)}"],[data-to="${CSS.escape(node.id)}"]`).forEach(item => {
          const from = pts.get(item.dataset.from), to = pts.get(item.dataset.to);
          if (item.tagName === 'line') { item.setAttribute('x1', from.x); item.setAttribute('y1', from.y); item.setAttribute('x2', to.x); item.setAttribute('y2', to.y); }
          else { item.setAttribute('x', (from.x + to.x) / 2); item.setAttribute('y', (from.y + to.y) / 2 - 8); }
        });
      });
      group.addEventListener('pointerup', () => { if (!dragging) return; dragging = false; positionsChanged?.([...pts].map(([id, pos]) => ({ id, x: pos.x, y: pos.y }))); });
    }
    root.append(group);
  });
  if (interactive && panEnabled) {
    let pan = null;
    svg.onpointerdown = event => {
      if (event.target !== svg) return;
      pan = { x: event.clientX, y: event.clientY, tx, ty };
      svg.setPointerCapture(event.pointerId);
    };
    svg.onpointermove = event => {
      if (!pan) return;
      const rect = svg.getBoundingClientRect();
      tx = pan.tx + (event.clientX - pan.x) / rect.width * 1000;
      ty = pan.ty + (event.clientY - pan.y) / rect.height * 560;
      transform();
    };
    svg.onpointerup = svg.onpointercancel = () => { pan = null; };
  } else {
    svg.onpointerdown = svg.onpointermove = svg.onpointerup = svg.onpointercancel = null;
  }
  return pts;
}
