package com.example.notes.views;


import com.example.notes.data.entity.EventEntity;
import com.example.notes.service.EventService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.vaadin.stefan.fullcalendar.FullCalendar;
import org.vaadin.stefan.fullcalendar.FullCalendarBuilder;
import org.vaadin.stefan.fullcalendar.Entry;

import java.time.LocalDateTime;
import java.util.List;

@Route(value = "calendar", layout = MainLayout.class)
@PageTitle("Calendar | Vaadin Notes App")
@PermitAll
public class CalendarView extends VerticalLayout {

    private final EventService eventService;
    private final FullCalendar calendar;

    public CalendarView(EventService eventService) {
        this.eventService = eventService;
        this.calendar = FullCalendarBuilder.create().build();

        setSizeFull();
        setPadding(true);
        setSpacing(false);

        // Compact toolbar: title + primary add button
        H2 headerTitle = new H2("Scheduler Calendar");
        headerTitle.getStyle().set("margin", "0");

        Button addEventBtn = new Button("Add Event", new Icon(VaadinIcon.PLUS));
        addEventBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addEventBtn.getStyle().set("margin", "0");
        addEventBtn.addClickListener(e -> {
            Dialog dialog = createEventDialog("", null, null);
            dialog.open();
        });

        HorizontalLayout toolbar = new HorizontalLayout(headerTitle, addEventBtn);
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        toolbar.expand(headerTitle);

        add(toolbar, calendar);
        expand(calendar);

        loadEvents();

        // Click on an event to view details
        calendar.addEntryClickedListener(event -> {
            Entry entry = event.getEntry();
            Dialog dialog = createEventDialog(entry.getTitle(), entry.getStart(), entry.getEnd());
            dialog.open();
        });

        // ...existing code for other listeners if any...
    }

    private void loadEvents() {
        calendar.getEntryProvider().asInMemory().removeAllEntries();
        List<EventEntity> events = eventService.getAllEvents();
        for (EventEntity e : events) {
            Entry entry = new Entry();
            entry.setTitle(e.getTitle());
            entry.setStart(e.getStart());
            entry.setEnd(e.getEnd());
            entry.setAllDay(false);
            calendar.getEntryProvider().asInMemory().addEntry(entry);
        }
    }

    private Dialog createEventDialog(String title, LocalDateTime start, LocalDateTime end) {
        Dialog dialog = new Dialog();
        dialog.setModal(true);
        dialog.setDraggable(true);
        dialog.setResizable(false);

        // Medium-size card container
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(false);
        card.setWidth("400px");
        card.getStyle()
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("box-shadow", "var(--lumo-box-shadow-m)")
                .set("background-color", "var(--lumo-base-color)");

        // Header row with icon and title
        Icon icon = VaadinIcon.CALENDAR_CLOCK.create();
        icon.setColor("var(--lumo-primary-color)");

        Span headerText = new Span("Schedule event");
        headerText.getStyle().set("font-weight", "600");

        HorizontalLayout headerRow = new HorizontalLayout(icon, headerText);
        headerRow.setWidthFull();
        headerRow.setSpacing(true);
        headerRow.setPadding(false);
        headerRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        // Form: compact, medium square box feel
        FormLayout form = new FormLayout();
        form.getStyle().set("margin-top", "0.5rem");
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1)
        );

        TextField titleField = new TextField("Title");
        titleField.setPlaceholder("Team meeting, client call, ...");
        titleField.setWidthFull();
        titleField.setValue(title != null ? title : "");

        DateTimePicker startPicker = new DateTimePicker("Start");
        startPicker.setRequiredIndicatorVisible(true);
        if (start != null) {
            startPicker.setValue(start);
        }

        DateTimePicker endPicker = new DateTimePicker("End");
        endPicker.setRequiredIndicatorVisible(true);
        if (end != null) {
            endPicker.setValue(end);
        }

        form.add(titleField, startPicker, endPicker);

        // Footer buttons aligned right with tight spacing
        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        Button saveBtn = new Button("Save", e -> {
            LocalDateTime startValue = startPicker.getValue();
            LocalDateTime endValue = endPicker.getValue();
            if (startValue == null || endValue == null || endValue.isBefore(startValue)) {
                return;
            }

            EventEntity event = new EventEntity();
            event.setTitle(titleField.getValue());
            event.setStart(startValue);
            event.setEnd(endValue);
            eventService.saveEvent(event);

            Entry entry = new Entry();
            entry.setTitle(event.getTitle());
            entry.setStart(event.getStart());
            entry.setEnd(event.getEnd());
            entry.setAllDay(false);
            calendar.getEntryProvider().asInMemory().addEntry(entry);

            dialog.close();
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout buttons = new HorizontalLayout(cancelBtn, saveBtn);
        buttons.setWidthFull();
        buttons.setSpacing(true);
        buttons.setPadding(false);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        card.add(headerRow, form, buttons);
        dialog.add(card);

        return dialog;
    }

}

