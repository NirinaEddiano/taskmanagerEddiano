package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    public Task updateTask(Long id, Task task) {
        Task existing = taskRepository.findById(id).orElseThrow();
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setDate(task.getDate());
        existing.setCompleted(task.isCompleted());
        return taskRepository.save(existing);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

   
    public long getCompletedTasksCount() {
        return taskRepository.findAll().stream().filter(Task::isCompleted).count();
    }

    public long getPendingTasksCount() {
        return taskRepository.findAll().stream().filter(task -> !task.isCompleted()).count();
    }

    
    public List<Task> findTasksBetweenDates(LocalDate start, LocalDate end) {
        return taskRepository.findByDateBetween(start, end);
    }

   
    public byte[] generateTasksPdf() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.add(new Paragraph("Liste des Tâches"));
        for (Task task : getAllTasks()) {
            document.add(new Paragraph(task.getTitle() + " - " + (task.isCompleted() ? "Terminée" : "En cours")));
        }
        document.close();
        return baos.toByteArray();
    }
}