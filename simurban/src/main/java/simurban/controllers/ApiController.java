package simurban.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import simurban.services.LaporanService;
import simurban.services.WilayahService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private WilayahService wilayahService;
    @Autowired
    private LaporanService laporanService;

    public record WilayahItem(String id, String idKabupaten, String idKecamatan, String idDesa, String nama) {
    }

    @GetMapping("/wilayah/kabupaten/{idProvinsi}")
    public List<WilayahItem> kabupaten(@PathVariable String idProvinsi) {
        return wilayahService.kabupatenByProvinsi(idProvinsi).stream()
                .map(k -> {
                    String id = k.getIdKabupaten().trim();
                    return new WilayahItem(id, id, null, null, k.getNama());
                })
                .toList();
    }

    @GetMapping("/wilayah/kecamatan/{idKabupaten}")
    public List<WilayahItem> kecamatan(@PathVariable String idKabupaten) {
        return wilayahService.kecamatanByKabupaten(idKabupaten).stream()
                .map(k -> {
                    String id = k.getIdKecamatan().trim();
                    return new WilayahItem(id, null, id, null, k.getNama());
                })
                .toList();
    }

    @GetMapping("/wilayah/desa/{idKecamatan}")
    public List<WilayahItem> desa(@PathVariable String idKecamatan) {
        return wilayahService.desaByKecamatan(idKecamatan).stream()
                .map(d -> {
                    String id = d.getIdDesa().trim();
                    return new WilayahItem(id, null, null, id, d.getNama());
                })
                .toList();
    }

    @GetMapping({ "/map/severity", "/map/keparahan" })
    public Map<String, LaporanService.KeparahanItem> mapSeverity() {
        return laporanService.getKeparahanMap();
    }
}