(() => {
  const root = document.getElementById('assetMap');
  if (!root || !window.L) return;
  const map = L.map(root, {scrollWheelZoom: false}).setView([12.94, 77.59], 13);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
  }).addTo(map);
  const markerLayer = L.layerGroup().addTo(map);
  const category = document.getElementById('mapCategory');
  const condition = document.getElementById('mapCondition');
  const count = document.getElementById('mapCount');
  const error = document.getElementById('mapError');
  let allAssets = [];
  const markerColors = {OPERATIONAL:'#34a36b', NEEDS_INSPECTION:'#e3aa32', UNDER_MAINTENANCE:'#eb8c45', DAMAGED:'#d85050', DECOMMISSIONED:'#7d8790'};
  const escapeText = (value) => String(value ?? '').replace(/[&<>"']/g, (char) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));

  function render() {
    markerLayer.clearLayers();
    const visible = allAssets.filter((asset) => (!category.value || asset.category === category.value) && (!condition.value || asset.condition === condition.value));
    const bounds = [];
    visible.forEach((asset) => {
      const color = markerColors[asset.condition] || '#718092';
      const icon = L.divIcon({className:'',html:`<span class="map-marker" style="display:block;background:${color}"></span>`,iconSize:[18,18],iconAnchor:[9,9]});
      const marker = L.marker([asset.latitude, asset.longitude], {icon}).addTo(markerLayer);
      const popup = `<div class="map-popup"><strong>${escapeText(asset.name)}</strong><span>${escapeText(asset.assetCode)} · ${escapeText(asset.category)}</span><small>${escapeText(asset.location)}<br>Condition: ${escapeText(asset.condition.replaceAll('_',' ').toLowerCase())}<br>Last maintenance: ${escapeText(asset.lastMaintenanceDate || 'Not recorded')}</small><a href="/assets/${encodeURIComponent(asset.assetCode)}">View asset details →</a></div>`;
      marker.bindPopup(popup);
      bounds.push([asset.latitude, asset.longitude]);
    });
    count.textContent = `${visible.length} mapped ${visible.length === 1 ? 'asset' : 'assets'}`;
    if (bounds.length > 1) map.fitBounds(bounds, {padding:[35,35],maxZoom:15});
    else if (bounds.length === 1) map.setView(bounds[0], 15);
  }

  fetch('/api/admin/assets/map', {headers:{'Accept':'application/json'}})
    .then((response) => { if (!response.ok) throw new Error('Map data unavailable'); return response.json(); })
    .then((data) => { allAssets = data.filter((asset) => Number.isFinite(asset.latitude) && Number.isFinite(asset.longitude)); render(); })
    .catch(() => { error?.classList.remove('d-none'); count.textContent = 'Map data unavailable'; });
  category?.addEventListener('change', render);
  condition?.addEventListener('change', render);
  window.setTimeout(() => map.invalidateSize(), 150);
})();
