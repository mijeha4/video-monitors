package chsu.example.sports_medicine.service;

import chsu.example.sports_medicine.model.MatrixType;
import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.repository.MatrixTypeRepository;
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
public class MatrixTypeService {
    private final MatrixTypeRepository matrixTypeRepository;
    private final MonitorRepository monitorRepository;
    private final WarehouseRepository warehouseRepository;
    private final ReviewRepository reviewRepository;

    public List<MatrixType> findAll() {
        return matrixTypeRepository.findAll();
    }

    public List<MatrixType> findAll(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            return matrixTypeRepository.findAll();
        }
        return matrixTypeRepository.search(filterText);
    }

    public void save(MatrixType matrixType) {
        matrixTypeRepository.save(matrixType);
    }

    public void delete(MatrixType matrixType) {
        matrixTypeRepository.delete(matrixType);
    }

    public Map<String, Long> getDependencies(Long id) {
        Map<String, Long> dependencies = new HashMap<>();
        dependencies.put("Связанные мониторы", monitorRepository.countByMatrixTypeId(id));
        return dependencies;
    }

    @Transactional
    public void cascadeDelete(Long id) {
        List<Monitor> monitors = monitorRepository.findByMatrixTypeId(id);
        for (Monitor monitor : monitors) {
            warehouseRepository.deleteByMonitorId(monitor.getId());
            reviewRepository.deleteByMonitorId(monitor.getId());
        }
        monitorRepository.deleteByMatrixTypeId(id);
        matrixTypeRepository.deleteById(id);
    }
}