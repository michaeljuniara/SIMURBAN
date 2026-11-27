const daftarPengumuman = document.getElementById('daftar-pengumuman');
const tombolKiri = document.getElementById('geser-kiri');
const tombolKanan = document.getElementById('geser-kanan');
const hitunganSlide = document.getElementById('hitungan-slide');
const titikList = [
    document.getElementById('titik-1'),
    document.getElementById('titik-2'),
    document.getElementById('titik-3'),
    document.getElementById('titik-4')
];

function perbaruiIndikator() {
    const lebarKartu = daftarPengumuman.clientWidth;
    const indeks = Math.round(daftarPengumuman.scrollLeft / lebarKartu);
    hitunganSlide.textContent = (indeks + 1) + ' / ' + titikList.length;

    titikList.forEach((titik, i) => {
        if (i === indeks) {
            titik.style.width = '22px';
            titik.style.backgroundColor = '#65558f';
        } else {
            titik.style.width = '6px';
            titik.style.backgroundColor = '#d4d4d8';
        }
    });
}

tombolKanan.addEventListener('click', () => {
    daftarPengumuman.scrollBy({ left: daftarPengumuman.clientWidth, behavior: 'smooth' });
});

tombolKiri.addEventListener('click', () => {
    daftarPengumuman.scrollBy({ left: -daftarPengumuman.clientWidth, behavior: 'smooth' });
});

daftarPengumuman.addEventListener('scroll', perbaruiIndikator);
perbaruiIndikator();