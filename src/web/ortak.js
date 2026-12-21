// Bütün sayfalarda ortak: üst menü, alt bilgi, sunucuyla konuşma, biçimlendirme, simgeler
const IKON = {
  kulaklik: '<path d="M4 15v-3a8 8 0 0 1 16 0v3"/><rect x="3" y="14" width="4.5" height="6.5" rx="1.6"/><rect x="16.5" y="14" width="4.5" height="6.5" rx="1.6"/>',
  mont: '<path d="M8.5 3 12 5.5 15.5 3l4.5 3-2 4.5V21H6V10.5L4 6z"/><path d="M12 5.5V21M9 13h1.5M13.5 13H15"/>',
  kitap: '<path d="M4 4.5h5.5A2.5 2.5 0 0 1 12 7v13a2 2 0 0 0-2-2H4z"/><path d="M20 4.5h-5.5A2.5 2.5 0 0 0 12 7v13a2 2 0 0 1 2-2h6z"/>',
  saat: '<rect x="6.5" y="6.5" width="11" height="11" rx="3"/><path d="M9 6.5 10 3h4l1 3.5M9 17.5l1 3.5h4l1-3.5M12 9.5V12l1.8 1.2"/>',
  ayakkabi: '<path d="M3 17.5V12l4.2-1.2L10 7l2.3 1-1 3.2 4.2 2.2 5.5 1.1v2.4a1.6 1.6 0 0 1-1.6 1.6H3z"/><path d="M3 15.5h18M13 12.5l-1.2 1.6M15.2 13.6 14 15.2"/>',
  bilgisayar: '<rect x="3.5" y="4.5" width="17" height="11.5" rx="1.6"/><path d="M8 20h8M12 16v4M7 12.5l2.5-2.5 2 2 3.5-3.5"/>',
  kutu: '<path d="M3.5 7.5 12 3l8.5 4.5v9L12 21l-8.5-4.5z"/><path d="M3.5 7.5 12 12l8.5-4.5M12 12v9"/>',
  sepet: '<path d="M3 4h2.2l2.2 11.2a1.6 1.6 0 0 0 1.6 1.3h8.3a1.6 1.6 0 0 0 1.6-1.2L20.5 8H6.1"/><circle cx="9.5" cy="20" r="1.3"/><circle cx="17" cy="20" r="1.3"/>',
  zil: '<path d="M6 16.5V11a6 6 0 0 1 12 0v5.5l1.5 2h-15z"/><path d="M10 20.5a2.2 2.2 0 0 0 4 0"/>',
  kamyon: '<path d="M2.5 6.5h11v9.5h-11zM13.5 10h4l3 3v3h-7"/><circle cx="6.5" cy="17.5" r="1.8"/><circle cx="17" cy="17.5" r="1.8"/>',
  hediye: '<rect x="3.5" y="8.5" width="17" height="4" rx="1"/><path d="M5 12.5V21h14v-8.5M12 8.5V21M12 8.5c-1.5-3.5-5.5-4-5.5-1.5S10 8.5 12 8.5zm0 0c1.5-3.5 5.5-4 5.5-1.5S14 8.5 12 8.5z"/>',
  kalkan: '<path d="M12 3 4.5 6v5.5c0 4.6 3.2 8.2 7.5 9.5 4.3-1.3 7.5-4.9 7.5-9.5V6z"/><path d="m8.8 12 2.2 2.2 4.4-4.4"/>',
  donus: '<path d="M4 11a8 8 0 1 1 2.3 5.7"/><path d="M4 5.5V11h5.5"/>',
  tamam: '<circle cx="12" cy="12" r="9"/><path d="m8 12.2 2.8 2.8L16.2 9.5"/>',
  kart: '<rect x="2.5" y="5.5" width="19" height="13" rx="2"/><path d="M2.5 10h19M6 15h4"/>'
};
const svg = (ad, ek = '') => `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" ${ek}>${IKON[ad] || IKON.kutu}</svg>`;
const tl = n => n.toLocaleString('tr-TR', {minimumFractionDigits: 2, maximumFractionDigits: 2}) + ' TL';
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));
const $ = id => document.getElementById(id);
const parametre = ad => new URLSearchParams(location.search).get(ad);

function stokYazisi(u) {
  if (u.stok === 0) return '<span class="stokyazi yok">Tükendi</span>';
  if (u.stok <= 5) return `<span class="stokyazi az">Son ${u.stok} ürün</span>`;
  return '<span class="stokyazi">Stokta</span>';
}

function urunKarti(u) {
  return `<a class="urunkart" href="urun.html?id=${u.id}">
    <div class="gorsel g-${esc(u.kategori)}">${svg(u.ikon)}</div>
    <div class="icerik">
      <span class="kat">${esc(u.kategori)}</span>
      <h3>${esc(u.ad)}</h3>
      <div class="altsatir"><span class="fiyat">${tl(u.fiyat)}</span>${stokYazisi(u)}</div>
    </div></a>`;
}

let toastZaman;
function mesaj(metin, tur = '') {
  if (!metin) return;
  const t = $('toast');
  t.textContent = metin;
  t.className = 'gorunur ' + tur;
  clearTimeout(toastZaman);
  toastZaman = setTimeout(() => t.className = '', 3800);
}

let SON = null;
async function api(yol, veri = {}, sessiz = false) {
  const c = await fetch('/api/' + yol, {method: 'POST', body: new URLSearchParams(veri)});
  const d = await c.json();
  SON = d;
  ustGuncelle(d);
  if (!sessiz && d.mesaj) mesaj(d.mesaj, d.ok ? 'ok' : 'hata');
  return d;
}

function ustGuncelle(d) {
  const r = $('sepetRozet');
  if (r) { r.textContent = d.sepetAdet || ''; }
  const b = $('bilRozet');
  if (b) { b.textContent = d.okunmamis > 0 ? d.okunmamis : ''; }
  const l = $('bilListe');
  if (l) {
    l.innerHTML = (d.bildirimler || []).length === 0 ? '<div class="bos">Henüz bildiriminiz yok.</div>'
      : d.bildirimler.map(x => { const [saat, metin] = x.split('|'); return `<a class="bil" href="siparisler.html"><time>${esc(saat)}</time><span>${esc(metin)}</span></a>`; }).join('');
  }
}

function iskelet(aktif) {
  const menu = [['index.html', 'Ana sayfa'], ['urunler.html', 'Ürünler'], ['siparisler.html', 'Siparişlerim']];
  document.body.insertAdjacentHTML('afterbegin', `
  <header class="ust"><div class="kap">
    <a class="logo" href="index.html"><b>V</b>Vitrin</a>
    <nav class="menu">${menu.map(([h, a]) => `<a href="${h}" class="${aktif === h ? 'aktif' : ''}">${a}</a>`).join('')}</nav>
    <div class="ikonlar">
      <div class="bildirim-kap">
        <button class="ikondugme" id="bilDugme" aria-label="Bildirimler">${svg('zil')}<span class="rozet" id="bilRozet"></span></button>
        <div class="panel" id="bilPanel"><h4>Bildirimler</h4><div id="bilListe"></div></div>
      </div>
      <a class="ikondugme" href="sepet.html" aria-label="Sepet">${svg('sepet')}<span class="rozet" id="sepetRozet"></span></a>
    </div>
  </div></header>`);
  document.body.insertAdjacentHTML('beforeend', `
  <footer class="alt"><div class="kap">
    <div><a class="logo" href="index.html" style="color:#fff"><b>V</b>Vitrin</a>
      <p style="margin:12px 0 0;max-width:320px">Elektronik, giyim ve kitapta özenle seçilmiş ürünler; hızlı kargo ve güvenli ödeme.</p></div>
    <div><h5>Alışveriş</h5><a href="urunler.html?kategori=Elektronik">Elektronik</a><a href="urunler.html?kategori=Giyim">Giyim</a><a href="urunler.html?kategori=Kitap">Kitap</a></div>
    <div><h5>Hesabım</h5><a href="sepet.html">Sepetim</a><a href="siparisler.html">Siparişlerim</a></div>
    <div><h5>Mağaza</h5><a href="yonetim.html">Satıcı paneli</a></div>
    <div class="telif">© 2026 Vitrin</div>
  </div></footer>
  <div id="toast" role="status" aria-live="polite"></div>`);
  $('bilDugme').onclick = e => {
    e.stopPropagation();
    const p = $('bilPanel');
    p.classList.toggle('acik');
    if (p.classList.contains('acik')) api('bildirim/okundu', {}, true);
  };
  document.addEventListener('click', e => { if (!e.target.closest('.bildirim-kap')) $('bilPanel').classList.remove('acik'); });
}
