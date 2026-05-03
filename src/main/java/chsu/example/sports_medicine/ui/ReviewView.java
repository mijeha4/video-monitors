package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.model.Monitor;
import chsu.example.sports_medicine.model.Review;
import chsu.example.sports_medicine.service.MonitorService;
import chsu.example.sports_medicine.service.ReviewService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;

@Route(value = "reviews", layout = MainLayout.class)
public class ReviewView extends VerticalLayout {

    private final ReviewService reviewService;
    private final MonitorService monitorService;
    private final Grid<Review> grid = new Grid<>(Review.class, false);

    private final ComboBox<Monitor> monitor = new ComboBox<>("Монитор");
    private final IntegerField rating = new IntegerField("Оценка (1-5)");
    private final TextArea comment = new TextArea("Комментарий");

    private final Button save = new Button("Сохранить");
    private final Button delete = new Button("Удалить");
    private final Button clear = new Button("Очистить");

    private final Binder<Review> binder = new Binder<>(Review.class);
    private Review currentReview;

    public ReviewView(ReviewService reviewService, MonitorService monitorService) {
        this.reviewService = reviewService;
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
        grid.addColumn(r -> r.getMonitor() != null ? r.getMonitor().getModelName() : "").setHeader("Монитор").setSortable(true);
        grid.addColumn(Review::getRating).setHeader("Оценка").setSortable(true);
        grid.addColumn(Review::getComment).setHeader("Комментарий");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));

        grid.asSingleSelect().addValueChangeListener(event -> editReview(event.getValue()));
    }

    private HorizontalLayout getToolbar() {
        TextField filterText = new TextField();
        filterText.setPlaceholder("Поиск по тексту...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList(e.getValue()));

        Button addButton = new Button("Добавить отзыв");
        addButton.addClickListener(click -> {
            grid.deselectAll();
            editReview(new Review());
        });

        return new HorizontalLayout(filterText, addButton);
    }

    private VerticalLayout createFormLayout() {
        monitor.setItems(monitorService.findAllMonitors(""));
        monitor.setItemLabelGenerator(Monitor::getModelName);
        
        rating.setMin(1);
        rating.setMax(5);
        rating.setStepButtonsVisible(true);

        binder.bindInstanceFields(this);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> {
            if (binder.validate().isOk() && currentReview != null) {
                reviewService.save(currentReview);
                updateList("");
                closeEditor();
            }
        });

        delete.addClickListener(event -> {
            if (currentReview != null && currentReview.getId() != null) {
                String itemName = currentReview.getMonitor() != null ? currentReview.getMonitor().getModelName() : "ID " + currentReview.getId();
                CascadeDeleteDialog dialog = new CascadeDeleteDialog("отзыва", itemName, java.util.Collections.emptyMap(), () -> {
                    reviewService.delete(currentReview);
                    updateList("");
                    closeEditor();
                    Notification.show("Отзыв успешно удален");
                });
                dialog.open();
            }
        });

        clear.addClickListener(event -> closeEditor());

        HorizontalLayout buttons = new HorizontalLayout(save, delete, clear);
        VerticalLayout form = new VerticalLayout(monitor, rating, comment, buttons);
        form.setWidth("25em");
        return form;
    }

    private void updateList(String filterText) { grid.setItems(reviewService.findAll(filterText)); }
    private void editReview(Review review) {
        if (review == null) closeEditor();
        else { currentReview = review; binder.setBean(currentReview); }
    }
    private void closeEditor() { binder.setBean(null); currentReview = null; grid.deselectAll(); }
}