# SIMURBAN

Syarat menjalankan
1. Download pgAdmin 4
2. Download Java Development Kit
3. Download Git

Cara menjalankan Aplikasi SIMURBAN
1. Salin link github ini:
    https://github.com/michaeljuniara/SIMURBAN.git
2. Buka VSCode/ Terminal
3. Masukan perintah ini
    git clone https://github.com/michaeljuniara/SIMURBAN.git
4. Buka file simurban\build.gradle.kts
5. Sesuaikan versi java di build.gradle.kts dengan versi java di perangkat milik mu
6. Buka file simurban\src\main\resources\application.properties
7. Sesuaikan username dan password dengan di username dan password di pgAdmin 4
8. Buka pgAdmin 4
9. Buat DataBase dengan nama "simurban"
10. Buka QueryTool dan buka file db
11. Jalankan Query nya mulai dari provinsi-kabupaten-kecamatan-desa-orang-laporan-foto
12. Buka VSCode/ Terminal
13. Masukan perintah ini
    \gradlew bootRun -t
14. Buka browser
15. Cari localhost:8080/