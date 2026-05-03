package chsu.example.sports_medicine.ui;

import chsu.example.sports_medicine.service.MonitorService;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.AxisType;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.PlotOptionsColumn;
import com.vaadin.flow.component.charts.model.XAxis;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import java.util.Map;

@Route(value = "dashboard", layout = MainLayout.class)
public class DashboardView extends VerticalLayout {

    private final MonitorService monitorService;

    public DashboardView(MonitorService monitorService) {
        this.monitorService = monitorService;
        
        setSizeFull();
        setSpacing(true);
        setPadding(true);

        VerticalLayout header = new VerticalLayout();
        header.add(new H1("Аналитический дашборд"));
        header.add(new Paragraph("Ключевая статистика по ассортименту мониторов и их наличию на складе."));
        
        add(header, createKpiSection(), createChartSection());
    }

    private HorizontalLayout createKpiSection() {
        HorizontalLayout kpiLayout = new HorizontalLayout();
        kpiLayout.setWidthFull();
        kpiLayout.setSpacing(true);

        long totalMonitors = monitorService.countMonitors();
        Double avgPrice = monitorService.getAveragePrice();
        Integer totalWarehouse = monitorService.getTotalWarehouseQuantity();

        kpiLayout.add(createKpiCard("Всего моделей в БД", String.valueOf(totalMonitors)));
        kpiLayout.add(createKpiCard("Средняя цена", String.format("%.2f ₽", avgPrice)));
        kpiLayout.add(createKpiCard("Единиц на складе", String.valueOf(totalWarehouse)));

        return kpiLayout;
    }

    private Div createKpiCard(String title, String value) {
        Div card = new Div();
        card.getStyle()
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "8px")
            .set("padding", "16px")
            .set("text-align", "center")
            .set("background-color", "var(--lumo-base-color)")
            .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
            .set("flex", "1"); // Заставляет карточки растягиваться равномерно

        H2 titleElement = new H2(title);
        titleElement.getStyle().set("margin-top", "0").set("font-size", "1.2em").set("color", "var(--lumo-secondary-text-color)");
        
        Span valueElement = new Span(value);
        valueElement.getStyle().set("font-size", "2em").set("font-weight", "bold").set("color", "var(--lumo-primary-color)");

        card.add(titleElement, valueElement);
        return card;
    }

    private Chart createChartSection() {
        Chart chart = new Chart(ChartType.COLUMN);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Распределение мониторов по производителям");

        XAxis xAxis = new XAxis();
        xAxis.setType(AxisType.CATEGORY);
        xAxis.setTitle("Производитель");
        conf.addxAxis(xAxis);

        Map<String, Long> distribution = monitorService.getMonitorsByManufacturer();

        DataSeries series = new DataSeries("Количество моделей");
        distribution.forEach((brand, count) -> {
            series.add(new DataSeriesItem(brand, count));
        });

        conf.addSeries(series);

        PlotOptionsColumn options = new PlotOptionsColumn();
        options.getDataLabels().setEnabled(true);
        series.setPlotOptions(options);

        return chart;
    }
}
