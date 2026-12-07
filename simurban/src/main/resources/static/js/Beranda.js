function dapatkanWarnaProvinsi(jumlahHilang) {
    if (jumlahHilang <= 0)    return '#22c55e'; // 0 korban -> Hijau
    if (jumlahHilang <= 50)   return '#facc15'; // 1 - 50 korban -> Kuning
    if (jumlahHilang <= 200)  return '#f97316'; // 51 - 200 korban -> Jingga
    if (jumlahHilang <= 1000) return '#ef4444'; // 201 - 1000 korban -> Merah
    return '#a855f7';                           // > 1000 korban -> Ungu
}

document.addEventListener('DOMContentLoaded', () => {
    const dataKorban = window.dataKorbanHilang || {};
    const elemenProvinsi = document.querySelectorAll('svg path[id], svg g[id]');

    elemenProvinsi.forEach(el => {
        const idProvinsi = el.getAttribute('id').trim();

        // Hanya proses elemen dengan ID kode provinsi 2 digit (misal "11" - "96")
        if (!/^\d{2}$/.test(idProvinsi)) return;

        const totalHilang = Number(dataKorban[idProvinsi] ?? 0);
        const warnaHex = dapatkanWarnaProvinsi(totalHilang);

        // Jika provinsi kepulauan dibungkus tag <g>, warnai semua <path> di dalamnya
        if (el.tagName.toLowerCase() === 'g') {
            el.querySelectorAll('path').forEach(p => {
                p.style.fill = warnaHex;
                p.style.stroke = '#ffffff';
                p.style.strokeWidth = '0.8';
            });
        } else {
            el.style.fill = warnaHex;
            el.style.stroke = '#ffffff';
            el.style.strokeWidth = '0.8';
        }

        const namaProv = el.getAttribute('data-nama') || el.getAttribute('name') || `Provinsi ${idProvinsi}`;
        el.setAttribute('title', `${namaProv}: ${totalHilang} korban hilang`);
    });
});