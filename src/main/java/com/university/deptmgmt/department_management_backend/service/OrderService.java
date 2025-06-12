package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.OrderDTO;
import com.university.deptmgmt.department_management_backend.dto.OrderItemDTO;
import com.university.deptmgmt.department_management_backend.exception.OrderNotFoundException;
import com.university.deptmgmt.department_management_backend.model.*;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import com.university.deptmgmt.department_management_backend.repository.OrderRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ActivityRepository activityRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, ActivityRepository activityRepository) {
        this.orderRepository = orderRepository;
        this.activityRepository = activityRepository;
    }

    private OrderDTO mapToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setDate(order.getDate());
        dto.setStatus(order.getStatus());
        dto.setComment(order.getComments());

        List<OrderItemDTO> itemsDTO = order.getItems().stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    itemDTO.setId(item.getId());
                    itemDTO.setName(item.getMaterialName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setDescription(item.getDescription());
                    return itemDTO;
                }).collect(Collectors.toList());

        dto.setItems(itemsDTO);
        return dto;
    }

    private Order mapToEntity(OrderDTO dto) {
        Order order = new Order();
        order.setId(dto.getId());
        order.setDate(dto.getDate());
        order.setStatus(dto.getStatus());
        order.setComments(dto.getComment());

        List<OrderItem> items = new ArrayList<>();
        if (dto.getItems() != null) {
            for (OrderItemDTO itemDTO : dto.getItems()) {
                OrderItem item = new OrderItem();
                item.setId(itemDTO.getId());
                item.setMaterialName(itemDTO.getName());
                item.setQuantity(itemDTO.getQuantity());
                item.setDescription(itemDTO.getDescription());
                item.setOrder(order);
                items.add(item);
            }
        }
        order.setItems(items);

        return order;
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return mapToDTO(order);
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO, User currentUser) {
        Order order = mapToEntity(orderDTO);
        order.setDate(LocalDate.now());
        Order savedOrder = orderRepository.save(order);

        activity newActivity = new activity();
        newActivity.setDescription("Nouvelle commande créée : #" + savedOrder.getId());
        newActivity.setTime(LocalDateTime.now());
        newActivity.setUser(currentUser);
        newActivity.setDepartment(currentUser.getDepartement());
        activityRepository.save(newActivity);

        return mapToDTO(savedOrder);
    }

    @Transactional
    public boolean deleteOrder(Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isPresent()) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public void modifyOrder(Long id, OrderDTO updateDTO) {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (updateDTO.getStatus() != null) {
            existingOrder.setStatus(updateDTO.getStatus());
        }

        if (updateDTO.getItems() != null) {
            List<OrderItem> newItems = new ArrayList<>();
            for (OrderItemDTO itemDTO : updateDTO.getItems()) {
                OrderItem item = new OrderItem();
                item.setMaterialName(itemDTO.getName());
                item.setQuantity(itemDTO.getQuantity());
                item.setDescription(itemDTO.getDescription());
                item.setOrder(existingOrder);
                newItems.add(item);
            }
            existingOrder.getItems().clear();
            existingOrder.getItems().addAll(newItems);
        }

        if (updateDTO.getComment() != null) {
            existingOrder.setComments(updateDTO.getComment());
        }

        orderRepository.save(existingOrder);
    }

    @Transactional
    public OrderDTO addItem(Long orderId, OrderItemDTO itemDTO) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderItem newItem = new OrderItem();
        newItem.setMaterialName(itemDTO.getName());
        newItem.setQuantity(itemDTO.getQuantity());
        newItem.setDescription(itemDTO.getDescription());
        newItem.setOrder(order);

        order.getItems().add(newItem);
        Order updatedOrder = orderRepository.save(order);

        return mapToDTO(updatedOrder);
    }

    public long getOrderCount() {
        return orderRepository.count();
    }
    public byte[] exportOrdersToExcel(List<OrderDTO> orders) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Commandes");

            // Marges physiques du document
            sheet.setMargin(Sheet.LeftMargin, 72.0);
            sheet.setMargin(Sheet.RightMargin, 36.0);
            sheet.setMargin(Sheet.TopMargin, 72.0);
            sheet.setMargin(Sheet.BottomMargin, 36.0);

            // Style du titre
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Style d’en-tête
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Style des cellules de données
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setWrapText(true);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Lignes vides au début
            sheet.createRow(0);
            sheet.createRow(1);

            // Titre fusionné
            Row titleRow = sheet.createRow(2);
            Cell titleCell = titleRow.createCell(1); // Décalé à droite
            titleCell.setCellValue("Liste des Commandes - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 1, 6)); // fusionné de B3 à G3

            sheet.createRow(3); // espace

            // En-tête
            Row headerRow = sheet.createRow(4);
            String[] columns = {"Date", "Statut", "Articles", "Quantités", "Descriptions", "Commentaires"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i + 1); // Décalage à droite (B à G)
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Lignes de données
            int rowNum = 5;
            for (OrderDTO order : orders) {
                Row row = sheet.createRow(rowNum++);
                row.setHeightInPoints(80); // hauteur suffisante pour wrapText

                Cell dateCell = row.createCell(1);
                dateCell.setCellValue(order.getDate().toString());
                dateCell.setCellStyle(dataStyle);

                Cell statusCell = row.createCell(2);
                statusCell.setCellValue(order.getStatus());
                statusCell.setCellStyle(dataStyle);

                StringBuilder articles = new StringBuilder();
                StringBuilder quantities = new StringBuilder();
                StringBuilder descriptions = new StringBuilder();

                if (order.getItems() != null) {
                    for (OrderItemDTO item : order.getItems()) {
                        if (articles.length() > 0) articles.append("\n");
                        articles.append(item.getName());

                        if (quantities.length() > 0) quantities.append("\n");
                        quantities.append(item.getQuantity());

                        if (descriptions.length() > 0) descriptions.append("\n");
                        descriptions.append(item.getDescription() != null ? item.getDescription() : "");
                    }
                }

                Cell articlesCell = row.createCell(3);
                articlesCell.setCellValue(articles.toString());
                articlesCell.setCellStyle(dataStyle);

                Cell quantitiesCell = row.createCell(4);
                quantitiesCell.setCellValue(quantities.toString());
                quantitiesCell.setCellStyle(dataStyle);

                Cell descriptionsCell = row.createCell(5);
                descriptionsCell.setCellValue(descriptions.toString());
                descriptionsCell.setCellStyle(dataStyle);

                Cell commentsCell = row.createCell(6);
                commentsCell.setCellValue(order.getComment() != null ? order.getComment() : "");
                commentsCell.setCellStyle(dataStyle);
            }

            // Largeur des colonnes (espacement et lisibilité)
            sheet.setColumnWidth(0, 256 * 2); // marge gauche (A)
            for (int i = 1; i <= 6; i++) {
                sheet.setColumnWidth(i, 256 * 30); // colonnes B à G
            }
            sheet.setColumnWidth(7, 256 * 2); // marge droite (H)

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

}