package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.model.Manufacturer;
import chsu.example.sports_medicine.model.MatrixType;
import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.service.MonitorService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
public class MainView extends VerticalLayout {

    private final MonitorService monitorService;
    private final Grid<Monitor> grid = new Grid<>(Monitor.class, false);

    // Поля формы
    private final TextField modelName = new TextField("Название модели");
    private final NumberField diagonal = new NumberField("Диагональ");
    private final TextField resolution = new TextField("Разрешение");
    private final IntegerField refreshRate = new IntegerField("Частота (Гц)");
    private final BigDecimalField price = new BigDecimalField("Цена");
    private final ComboBox<Manufacturer> manufacturer = new ComboBox<>("Производитель");
    private final ComboBox<MatrixType> matrixType = new ComboBox<>("Матрица");

    // Кнопки действий
    private final Button save = new Button("Сохранить");
    private final Button delete = new Button("Удалить");
    private final Button clear = new Button("Очистить");

    // Binder для автоматического связывания полей UI с сущностью Monitor
    private final Binder<Monitor> binder = new Binder<>(Monitor.class);
    private Monitor currentMonitor;

    public MainView(MonitorService monitorService) {
        this.monitorService = monitorService;
        setSizeFull();

        configureGrid();
        VerticalLayout form = createFormLayout();

        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setFlexGrow(2, grid); // Таблица занимает 2/3 экрана
        content.setFlexGrow(1, form); // Форма занимает 1/3 экрана
        content.setSizeFull();

        add(getToolbar(), content);
        updateList("");
        closeEditor();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Monitor::getModelName).setHeader("Название").setSortable(true);
        grid.addColumn(Monitor::getDiagonal).setHeader("Диагональ").setSortable(true);
        grid.addColumn(Monitor::getResolution).setHeader("Разрешение");
        grid.addColumn(Monitor::getRefreshRate).setHeader("Частота (Гц)").setSortable(true);
        grid.addColumn(Monitor::getPrice).setHeader("Цена").setSortable(true);
        grid.addColumn(m -> m.getManufacturer() != null ? m.getManufacturer().getName() : "").setHeader("Производитель");
        grid.addColumn(m -> m.getMatrixType() != null ? m.getMatrixType().getName() : "").setHeader("Матрица");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));

        grid.asSingleSelect().addValueChangeListener(event -> editMonitor(event.getValue()));
    }

    private HorizontalLayout getToolbar() {
        TextField filterText = new TextField();
        filterText.setPlaceholder("Поиск по названию...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList(e.getValue()));

        Button addMonitorButton = new Button("Добавить монитор");
        addMonitorButton.addClickListener(click -> {
            grid.deselectAll();
            editMonitor(new Monitor());
        });

        return new HorizontalLayout(filterText, addMonitorButton);
    }

    private VerticalLayout createFormLayout() {
        manufacturer.setItems(monitorService.findAllManufacturers());
        manufacturer.setItemLabelGenerator(Manufacturer::getName);

        matrixType.setItems(monitorService.findAllMatrixTypes());
        matrixType.setItemLabelGenerator(MatrixType::getName);

        // Автоматически связывает переменные класса (modelName, diagonal и др.) с полями сущности Monitor
        binder.bindInstanceFields(this);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> {
            if (binder.validate().isOk() && currentMonitor != null) {
                monitorService.saveMonitor(currentMonitor);
                updateList("");
                closeEditor();
            }
        });

        delete.addClickListener(event -> {
            if (currentMonitor != null && currentMonitor.getId() != null) {
                var dependencies = monitorService.getDependencies(currentMonitor.getId());
                CascadeDeleteDialog dialog = new CascadeDeleteDialog("монитора", currentMonitor.getModelName(), dependencies, () -> {
                    monitorService.cascadeDeleteMonitor(currentMonitor.getId());
                    updateList("");
                    closeEditor();
                    Notification.show("Монитор и связанные с ним данные удалены");
                });
                dialog.open();
            }
        });

        clear.addClickListener(event -> closeEditor());

        HorizontalLayout buttons = new HorizontalLayout(save, delete, clear);
        VerticalLayout form = new VerticalLayout(modelName, diagonal, resolution, refreshRate, price, manufacturer, matrixType, buttons);
        form.setWidth("25em");
        return form;
    }

    private void updateList(String filterText) {
        grid.setItems(monitorService.findAllMonitors(filterText));
    }

    private void editMonitor(Monitor monitor) {
        if (monitor == null) {
            closeEditor();
        } else {
            currentMonitor = monitor;
            binder.setBean(currentMonitor);
        }
    }

    private void closeEditor() {
        binder.setBean(null);
        currentMonitor = null;
        grid.deselectAll();
    }
}
