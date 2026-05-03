package chsu.example.sports_medicine.service;

import chsu.example.sports_medicine.model.Warehouse;
import chsu.example.sports_medicine.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;

    public List<Warehouse> findAll() {
        return warehouseRepository.findAll();
    }

    public void save(Warehouse warehouse) {
        warehouseRepository.save(warehouse);
    }

    public void delete(Warehouse warehouse) {
        warehouseRepository.delete(warehouse);
    }
}