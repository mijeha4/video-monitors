package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.model.MatrixType;
import chsu.example.sports_medicine.service.MatrixTypeService;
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

@Route(value = "matrix-types", layout = MainLayout.class)
public class MatrixTypeView extends VerticalLayout {

    private final MatrixTypeService matrixTypeService;
    private final Grid<MatrixType> grid = new Grid<>(MatrixType.class, false);

    private final TextField name = new TextField("Тип матрицы");
    private final TextField description = new TextField("Описание");

    private final Button save = new Button("Сохранить");
    private final Button delete = new Button("Удалить");
    private final Button clear = new Button("Очистить");

    private final Binder<MatrixType> binder = new Binder<>(MatrixType.class);
    private MatrixType currentMatrixType;

    public MatrixTypeView(MatrixTypeService matrixTypeService) {
        this.matrixTypeService = matrixTypeService;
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
        grid.addColumn(MatrixType::getName).setHeader("Тип матрицы").setSortable(true);
        grid.addColumn(MatrixType::getDescription).setHeader("Описание");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));

        grid.asSingleSelect().addValueChangeListener(event -> editMatrixType(event.getValue()));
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
            editMatrixType(new MatrixType());
        });

        return new HorizontalLayout(filterText, addButton);
    }

    private VerticalLayout createFormLayout() {
        binder.bindInstanceFields(this);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> {
            if (binder.validate().isOk() && currentMatrixType != null) {
                matrixTypeService.save(currentMatrixType);
                updateList("");
                closeEditor();
            }
        });

        delete.addClickListener(event -> {
            if (currentMatrixType != null && currentMatrixType.getId() != null) {
                var dependencies = matrixTypeService.getDependencies(currentMatrixType.getId());
                CascadeDeleteDialog dialog = new CascadeDeleteDialog("типа матрицы", currentMatrixType.getName(), dependencies, () -> {
                    matrixTypeService.cascadeDelete(currentMatrixType.getId());
                    updateList("");
                    closeEditor();
                    Notification.show("Тип матрицы и связанные с ним мониторы удалены");
                });
                dialog.open();
            }
        });

        clear.addClickListener(event -> closeEditor());

        HorizontalLayout buttons = new HorizontalLayout(save, delete, clear);
        VerticalLayout form = new VerticalLayout(name, description, buttons);
        form.setWidth("25em");
        return form;
    }

    private void updateList(String filterText) {
        grid.setItems(matrixTypeService.findAll(filterText));
    }

    private void editMatrixType(MatrixType matrixType) {
        if (matrixType == null) closeEditor();
        else { currentMatrixType = matrixType; binder.setBean(currentMatrixType); }
    }
    private void closeEditor() { binder.setBean(null); currentMatrixType = null; grid.deselectAll(); }
}