package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.model.Manufacturer;
import chsu.example.sports_medicine.service.ManufacturerService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;

@Route(value = "manufacturers", layout = MainLayout.class)
public class ManufacturerView extends VerticalLayout {

    private final ManufacturerService manufacturerService;
    private final Grid<Manufacturer> grid = new Grid<>(Manufacturer.class, false);

    private final TextField name = new TextField("Название");
    private final TextField country = new TextField("Страна");

    private final Button save = new Button("Сохранить");
    private final Button delete = new Button("Удалить");
    private final Button clear = new Button("Очистить");

    private final Binder<Manufacturer> binder = new Binder<>(Manufacturer.class);
    private Manufacturer currentManufacturer;

    public ManufacturerView(ManufacturerService manufacturerService) {
        this.manufacturerService = manufacturerService;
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
        grid.addColumn(Manufacturer::getName).setHeader("Название").setSortable(true);
        grid.addColumn(Manufacturer::getCountry).setHeader("Страна").setSortable(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));

        grid.asSingleSelect().addValueChangeListener(event -> editManufacturer(event.getValue()));
    }

    private HorizontalLayout getToolbar() {
        TextField filterText = new TextField();
        filterText.setPlaceholder("Поиск...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList(e.getValue()));

        Button addButton = new Button("Добавить");
        addButton.addClickListener(click -> {
            grid.deselectAll();
            editManufacturer(new Manufacturer());
        });

        return new HorizontalLayout(filterText, addButton);
    }

    private VerticalLayout createFormLayout() {
        binder.bindInstanceFields(this);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> {
            if (binder.validate().isOk() && currentManufacturer != null) {
                manufacturerService.save(currentManufacturer);
                updateList("");
                closeEditor();
            }
        });

        delete.addClickListener(event -> {
            if (currentManufacturer != null && currentManufacturer.getId() != null) {
                var dependencies = manufacturerService.getDependencies(currentManufacturer.getId());
                CascadeDeleteDialog dialog = new CascadeDeleteDialog("производителя", currentManufacturer.getName(), dependencies, () -> {
                    manufacturerService.cascadeDelete(currentManufacturer.getId());
                    updateList("");
                    closeEditor();
                    Notification.show("Производитель и связанные с ним мониторы удалены");
                });
                dialog.open();
            }
        });

        clear.addClickListener(event -> closeEditor());

        HorizontalLayout buttons = new HorizontalLayout(save, delete, clear);
        VerticalLayout form = new VerticalLayout(name, country, buttons);
        form.setWidth("25em");
        return form;
    }

    private void updateList(String filterText) {
        grid.setItems(manufacturerService.findAll(filterText));
    }

    private void editManufacturer(Manufacturer manufacturer) {
        if (manufacturer == null) closeEditor();
        else { currentManufacturer = manufacturer; binder.setBean(currentManufacturer); }
    }
    private void closeEditor() { binder.setBean(null); currentManufacturer = null; grid.deselectAll(); }
}