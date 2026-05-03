package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.model.Warehouse;
import chsu.example.sports_medicine.service.MonitorService;
import chsu.example.sports_medicine.service.WarehouseService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;

@Route(value = "warehouse", layout = MainLayout.class)
public class WarehouseView extends VerticalLayout {

    private final WarehouseService warehouseService;
    private final MonitorService monitorService;
    private final Grid<Warehouse> grid = new Grid<>(Warehouse.class, false);

    private final ComboBox<Monitor> monitor = new ComboBox<>("Монитор");
    private final IntegerField quantity = new IntegerField("Количество на складе");
    private final DatePicker lastDeliveryDate = new DatePicker("Дата последней поставки");

    private final Button save = new Button("Сохранить");
    private final Button delete = new Button("Удалить");
    private final Button clear = new Button("Очистить");

    private final Binder<Warehouse> binder = new Binder<>(Warehouse.class);
    private Warehouse currentWarehouse;

    public WarehouseView(WarehouseService warehouseService, MonitorService monitorService) {
        this.warehouseService = warehouseService;
        this.monitorService = monitorService;
        setSizeFull();

        configureGrid();
        VerticalLayout form = createFormLayout();

        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setFlexGrow(2, grid);
        content.setFlexGrow(1, form);
        content.setSizeFull();

        add(getToolbar(), content);
        updateList("");
        closeEditor();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(w -> w.getMonitor() != null ? w.getMonitor().getModelName() : "").setHeader("Монитор").setSortable(true);
        grid.addColumn(Warehouse::getQuantity).setHeader("Количество").setSortable(true);
        grid.addColumn(Warehouse::getLastDeliveryDate).setHeader("Дата поставки");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));

        grid.asSingleSelect().addValueChangeListener(event -> editWarehouse(event.getValue()));
    }

    private HorizontalLayout getToolbar() {
        TextField filterText = new TextField();
        filterText.setPlaceholder("Поиск по монитору...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList(e.getValue()));

        Button addButton = new Button("Добавить на склад");
        addButton.addClickListener(click -> {
            grid.deselectAll();
            editWarehouse(new Warehouse());
        });

        return new HorizontalLayout(filterText, addButton);
    }

    private VerticalLayout createFormLayout() {
        monitor.setItems(monitorService.findAllMonitors(""));
        monitor.setItemLabelGenerator(Monitor::getModelName);

        binder.bindInstanceFields(this);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> {
            if (binder.validate().isOk() && currentWarehouse != null) {
                warehouseService.save(currentWarehouse);
                updateList("");
                closeEditor();
            }
        });

        delete.addClickListener(event -> {
            if (currentWarehouse != null && currentWarehouse.getId() != null) {
                String itemName = currentWarehouse.getMonitor() != null ? currentWarehouse.getMonitor().getModelName() : "ID " + currentWarehouse.getId();
                CascadeDeleteDialog dialog = new CascadeDeleteDialog("записи на складе", itemName, java.util.Collections.emptyMap(), () -> {
                    warehouseService.delete(currentWarehouse);
                    updateList("");
                    closeEditor();
                    Notification.show("Запись удалена со склада");
                });
                dialog.open();
            }
        });

        clear.addClickListener(event -> closeEditor());

        HorizontalLayout buttons = new HorizontalLayout(save, delete, clear);
        VerticalLayout form = new VerticalLayout(monitor, quantity, lastDeliveryDate, buttons);
        form.setWidth("25em");
        return form;
    }

    private void updateList(String filterText) { grid.setItems(warehouseService.findAll(filterText)); }
    private void editWarehouse(Warehouse warehouse) {
        if (warehouse == null) closeEditor();
        else { currentWarehouse = warehouse; binder.setBean(currentWarehouse); }
    }
    private void closeEditor() { binder.setBean(null); currentWarehouse = null; grid.deselectAll(); }
}