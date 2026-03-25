package com.example.notes.views;


import com.example.notes.data.entity.EventEntity;
import com.example.notes.service.EventService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import org.vaadin.stefan.fullcalendar.FullCalendar;
import org.vaadin.stefan.fullcalendar.FullCalendarBuilder;
import org.vaadin.stefan.fullcalendar.Entry;



import java.time.LocalDateTime;
import java.util.List;

@Route("calendar")
public class CalendarView extends VerticalLayout {

    private final EventService eventService;
    private final FullCalendar calendar;

    public CalendarView(EventService eventService) {
        this.eventService = eventService;
        this.calendar = FullCalendarBuilder.create().build();

        setSizeFull();
        add(calendar);

        loadEvents();

        // Click on an event to view details
        calendar.addEntryClickedListener(event -> {
            Entry entry = event.getEntry();
            Dialog dialog = createEventDialog(entry.getTitle(), entry.getStart(), entry.getEnd());
            dialog.open();
        });

        // Button to add new event
        Button addEventBtn = new Button("Add Event", e -> {
            Dialog dialog = createEventDialog("", null, null);
            dialog.open();
        });
        add(addEventBtn);
    }

    private void loadEvents() {
        List<EventEntity> events = eventService.getAllEvents();
        calendar.getEntryProvider().asInMemory().removeAllEntries();
        for (EventEntity e : events) {
            Entry entry = new Entry();
            entry.setTitle(e.getTitle());
            entry.setStart(e.getStart());
            entry.setEnd(e.getEnd());
            calendar.getEntryProvider().asInMemory().addEntry(entry);
        }
    }

    private Dialog createEventDialog(String title, LocalDateTime start, LocalDateTime end) {
        Dialog dialog = new Dialog();
        FormLayout form = new FormLayout();

        TextField titleField = new TextField("Title");
        titleField.setValue(title != null ? title : "");

        TextField startField = new TextField("Start (yyyy-MM-ddTHH:mm)");
        startField.setValue(start != null ? start.toString() : "");

        TextField endField = new TextField("End (yyyy-MM-ddTHH:mm)");
        endField.setValue(end != null ? end.toString() : "");

        Button saveBtn = new Button("Save", e -> {
            EventEntity event = new EventEntity();
            event.setTitle(titleField.getValue());
            event.setStart(LocalDateTime.parse(startField.getValue()));
            event.setEnd(LocalDateTime.parse(endField.getValue()));
            eventService.saveEvent(event);
            dialog.close();
            loadEvents();
        });

        form.add(titleField, startField, endField, saveBtn);
        dialog.add(form);
        return dialog;
    }
}
