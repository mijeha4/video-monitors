package chsu.example.sports_medicine.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.theme.lumo.LumoUtility;

@PageTitle("Система управления видеомониторами")
public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
        addClassName("video-monitors-app");
    }

    private void createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getElement().setAttribute("aria-label", "Меню");

        com.vaadin.flow.component.html.H1 title = new com.vaadin.flow.component.html.H1("Система управления видеомониторами");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        Header header = new Header(toggle, title);
        header.addClassNames(
            "bg-base", "border-b", "border-contrast-10",
            "box-border", "flex", "h-xl", "items-center", "w-full", "px-m", "gap-m"
        );

        addToNavbar(header);
    }

    private void createDrawer() {
        SideNav sideNav = new SideNav();

        sideNav.addItem(
            new SideNavItem("Мониторы", MainView.class, VaadinIcon.DESKTOP.create()),
            new SideNavItem("Производители", ManufacturerView.class, VaadinIcon.FACTORY.create()),
            new SideNavItem("Матрицы", MatrixTypeView.class, VaadinIcon.GRID_BIG.create()),
            new SideNavItem("Склад", WarehouseView.class, VaadinIcon.ARCHIVE.create()),
            new SideNavItem("Отзывы", ReviewView.class, VaadinIcon.COMMENT.create()),
            new SideNavItem("Дэшборд", DashboardView.class, VaadinIcon.DASHBOARD.create())
        );

        var drawerContent = new com.vaadin.flow.component.orderedlayout.VerticalLayout(sideNav);
        drawerContent.addClassNames(
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Gap.MEDIUM,
            "flex", "flex-col", "h-full"
        );

        addToDrawer(drawerContent);
    }
}
