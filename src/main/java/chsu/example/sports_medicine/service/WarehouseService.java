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

    public List<Warehouse> findAll(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            return warehouseRepository.findAll();
        }
        return warehouseRepository.search(filterText);
    }

    public void save(Warehouse warehouse) {
        warehouseRepository.save(warehouse);
    }

    public void delete(Warehouse warehouse) {
        warehouseRepository.delete(warehouse);
    }
}