package chsu.example.sports_medicine.service;

import chsu.example.sports_medicine.model.Manufacturer;
import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.repository.ManufacturerRepository;
import chsu.example.sports_medicine.repository.MonitorRepository;
import chsu.example.sports_medicine.repository.ReviewRepository;
import chsu.example.sports_medicine.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ManufacturerService {
    private final ManufacturerRepository manufacturerRepository;
    private final MonitorRepository monitorRepository;
    private final WarehouseRepository warehouseRepository;
    private final ReviewRepository reviewRepository;

    public List<Manufacturer> findAll() {
        return manufacturerRepository.findAll();
    }

    public List<Manufacturer> findAll(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            return manufacturerRepository.findAll();
        }
        return manufacturerRepository.search(filterText);
    }

    public void save(Manufacturer manufacturer) {
        manufacturerRepository.save(manufacturer);
    }

    public void delete(Manufacturer manufacturer) {
        manufacturerRepository.delete(manufacturer);
    }

    public Map<String, Long> getDependencies(Long id) {
        Map<String, Long> dependencies = new HashMap<>();
        dependencies.put("Связанные мониторы", monitorRepository.countByManufacturerId(id));
        return dependencies;
    }

    @Transactional
    public void cascadeDelete(Long id) {
        List<Monitor> monitors = monitorRepository.findByManufacturerId(id);
        for (Monitor monitor : monitors) {
            warehouseRepository.deleteByMonitorId(monitor.getId());
            reviewRepository.deleteByMonitorId(monitor.getId());
        }
        monitorRepository.deleteByManufacturerId(id);
        manufacturerRepository.deleteById(id);
    }
}