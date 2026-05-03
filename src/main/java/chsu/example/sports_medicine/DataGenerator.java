package chsu.example.sports_medicine;

import chsu.example.sports_medicine.model.Manufacturer;
import chsu.example.sports_medicine.model.MatrixType;
import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.model.Warehouse;
import chsu.example.sports_medicine.repository.ManufacturerRepository;
import chsu.example.sports_medicine.repository.MatrixTypeRepository;
import chsu.example.sports_medicine.repository.MonitorRepository;
import chsu.example.sports_medicine.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataGenerator implements CommandLineRunner {

    private final ManufacturerRepository manufacturerRepository;
    private final MatrixTypeRepository matrixTypeRepository;
    private final MonitorRepository monitorRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    public void run(String... args) {
        // Проверяем, пуста ли база данных по наличию производителей
        if (manufacturerRepository.count() == 0) {
            System.out.println("База данных пуста. Запуск генерации тестовых данных...");

            // 1. Создаем производителей
            Manufacturer samsung = manufacturerRepository.save(new Manufacturer(null, "Samsung", "South Korea"));
            Manufacturer lg = manufacturerRepository.save(new Manufacturer(null, "LG", "South Korea"));
            Manufacturer asus = manufacturerRepository.save(new Manufacturer(null, "ASUS", "Taiwan"));

            // 2. Создаем типы матриц
            MatrixType ips = matrixTypeRepository.save(new MatrixType(null, "IPS", "Отличная цветопередача и широкие углы обзора"));
            MatrixType va = matrixTypeRepository.save(new MatrixType(null, "VA", "Глубокий черный цвет и высокий контраст"));
            MatrixType oled = matrixTypeRepository.save(new MatrixType(null, "OLED", "Идеальный черный и бесконечная контрастность"));
            MatrixType tn = matrixTypeRepository.save(new MatrixType(null, "TN", "Быстрый отклик, но узкие углы обзора"));

            // 3. Создаем тестовые мониторы
            Monitor m1 = monitorRepository.save(new Monitor(null, "Odyssey G7", 27.0, "2560x1440", 240, new BigDecimal("45000.00"), samsung, va));
            Monitor m2 = monitorRepository.save(new Monitor(null, "UltraGear 27GP850", 27.0, "2560x1440", 165, new BigDecimal("35000.00"), lg, ips));
            Monitor m3 = monitorRepository.save(new Monitor(null, "ROG Swift OLED", 26.5, "2560x1440", 240, new BigDecimal("95000.00"), asus, oled));
            Monitor m4 = monitorRepository.save(new Monitor(null, "TUF Gaming VG249Q", 23.8, "1920x1080", 144, new BigDecimal("18000.00"), asus, ips));
            Monitor m5 = monitorRepository.save(new Monitor(null, "Smart Monitor M8", 32.0, "3840x2160", 60, new BigDecimal("55000.00"), samsung, va));
            Monitor m6 = monitorRepository.save(new Monitor(null, "LG 24MP60G", 23.8, "1920x1080", 75, new BigDecimal("12000.00"), lg, ips));
            Monitor m7 = monitorRepository.save(new Monitor(null, "ASUS VP248H", 24.0, "1920x1080", 75, new BigDecimal("14500.00"), asus, tn));

            // 4. Создаем записи о наличии на складе (привязываем к мониторам)
            warehouseRepository.save(new Warehouse(null, 15, LocalDate.now().minusDays(5), m1));
            warehouseRepository.save(new Warehouse(null, 30, LocalDate.now().minusDays(10), m2));
            warehouseRepository.save(new Warehouse(null, 5, LocalDate.now().minusDays(2), m3));
            warehouseRepository.save(new Warehouse(null, 50, LocalDate.now().minusDays(20), m4));
            warehouseRepository.save(new Warehouse(null, 12, LocalDate.now().minusDays(7), m5));
            warehouseRepository.save(new Warehouse(null, 40, LocalDate.now().minusDays(15), m6));
            warehouseRepository.save(new Warehouse(null, 25, LocalDate.now().minusDays(1), m7));

            System.out.println("Успешно сгенерировано 7 мониторов и записей на складе!");
        }
    }
}