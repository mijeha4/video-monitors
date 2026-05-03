package chsu.example.sports_medicine.service;

import chsu.example.sports_medicine.model.Manufacturer;
import chsu.example.sports_medicine.model.MatrixType;
import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.model.Warehouse;
import chsu.example.sports_medicine.repository.ManufacturerRepository;
import chsu.example.sports_medicine.repository.MatrixTypeRepository;
import chsu.example.sports_medicine.repository.MonitorRepository;
import chsu.example.sports_medicine.repository.ReviewRepository;
import chsu.example.sports_medicine.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonitorService {
    private final MonitorRepository monitorRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final MatrixTypeRepository matrixTypeRepository;
    private final WarehouseRepository warehouseRepository;
    private final ReviewRepository reviewRepository;

    public List<Monitor> findAllMonitors(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            return monitorRepository.findAll();
        }
        return monitorRepository.search(filterText);
    }

    public void saveMonitor(Monitor monitor) {
        monitorRepository.save(monitor);
    }

    public Map<String, Long> getDependencies(Long monitorId) {
        Map<String, Long> dependencies = new java.util.HashMap<>();
        dependencies.put("Записи на складе", warehouseRepository.countByMonitorId(monitorId));
        dependencies.put("Отзывы", reviewRepository.countByMonitorId(monitorId));
        return dependencies;
    }

    @Transactional
    public void cascadeDeleteMonitor(Long monitorId) {
        warehouseRepository.deleteByMonitorId(monitorId);
        reviewRepository.deleteByMonitorId(monitorId);
        monitorRepository.deleteById(monitorId);
    }

    public void deleteMonitor(Monitor monitor) {
        monitorRepository.delete(monitor);
    }

    public List<Manufacturer> findAllManufacturers() {
        return manufacturerRepository.findAll();
    }

    public List<MatrixType> findAllMatrixTypes() {
        return matrixTypeRepository.findAll();
    }

    public long countMonitors() {
        return monitorRepository.count();
    }

    public double getAveragePrice() {
        return monitorRepository.findAll().stream()
                .filter(m -> m.getPrice() != null)
                .mapToDouble(m -> m.getPrice().doubleValue())
                .average()
                .orElse(0.0);
    }

    public int getTotalWarehouseQuantity() {
        return warehouseRepository.findAll().stream()
                .filter(w -> w.getQuantity() != null)
                .mapToInt(Warehouse::getQuantity)
                .sum();
    }

    public Map<String, Long> getMonitorsByManufacturer() {
        return monitorRepository.findAll().stream()
                .filter(m -> m.getManufacturer() != null && m.getManufacturer().getName() != null)
                .collect(Collectors.groupingBy(m -> m.getManufacturer().getName(), Collectors.counting()));
    }
}