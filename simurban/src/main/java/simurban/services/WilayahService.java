package simurban.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import simurban.models.wilayah.*;
import simurban.repositories.wilayah.*;

import java.util.List;

@Service
public class WilayahService {

    @Autowired private ProvinsiRepository provinsiRepo;
    @Autowired private KabupatenRepository kabupatenRepo;
    @Autowired private KecamatanRepository kecamatanRepo;
    @Autowired private DesaRepository desaRepo;

    public List<Provinsi> allProvinsi() {
        return provinsiRepo.findAllByOrderByNamaAsc();
    }

    public List<Kabupaten> kabupatenByProvinsi(String idProvinsi) {
        return kabupatenRepo.findByProvinsiIdProvinsiOrderByNamaAsc(idProvinsi);
    }

    public List<Kecamatan> kecamatanByKabupaten(String idKabupaten) {
        return kecamatanRepo.findByKabupatenIdKabupatenOrderByNamaAsc(idKabupaten);
    }

    public List<Desa> desaByKecamatan(String idKecamatan) {
        return desaRepo.findByKecamatanIdKecamatanOrderByNamaAsc(idKecamatan);
    }
}