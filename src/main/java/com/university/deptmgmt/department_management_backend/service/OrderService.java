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

            // Définir les marges (en pouces) - très grandes marges en haut et à gauche
            sheet.setMargin(Sheet.TopMargin, 1.5);      // Marge en haut (1.5 pouces)
            sheet.setMargin(Sheet.LeftMargin, 3.0);     // Très grande marge à gauche (3.0 pouces)
            sheet.setMargin(Sheet.RightMargin, 0.5);    // Marge droite normale
            sheet.setMargin(Sheet.BottomMargin, 0.5);   // Marge bas normale

            // Fonts
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);

            Font titleFont = workbook.createFont();
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setBold(true);

            // Style pour le titre (sans fond bleu)
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Titre
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Liste des Commandes - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));

            // En-têtes
            Row headerRow = sheet.createRow(2); // Ligne 2 pour laisser un espace après le titre
            String[] headers = {"Date", "Statut", "Articles", "Quantités", "Descriptions", "Commentaires"};

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(boldFont);
            headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.MEDIUM);
            headerStyle.setBorderTop(BorderStyle.MEDIUM);
            headerStyle.setBorderLeft(BorderStyle.MEDIUM);
            headerStyle.setBorderRight(BorderStyle.MEDIUM);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            headerRow.setHeightInPoints(25);

            // Largeurs des colonnes
            int[] widths = {4500, 4000, 10000, 4000, 12000, 10000};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i]);
            }

            // Style de base pour toutes les cellules (sans couleur de fond) avec beaucoup plus de padding
            CellStyle baseStyle = workbook.createCellStyle();
            baseStyle.setWrapText(true);
            baseStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            baseStyle.setAlignment(HorizontalAlignment.CENTER);
            baseStyle.setBorderBottom(BorderStyle.THIN);
            baseStyle.setBorderTop(BorderStyle.THIN);
            baseStyle.setBorderLeft(BorderStyle.THIN);
            baseStyle.setBorderRight(BorderStyle.THIN);
            // Ajouter beaucoup plus de padding interne
            baseStyle.setIndention((short) 4);

            // Styles spécifiques pour les colonnes de texte (alignement à gauche) avec beaucoup plus de padding
            CellStyle leftAlignStyle = workbook.createCellStyle();
            leftAlignStyle.cloneStyleFrom(baseStyle);
            leftAlignStyle.setAlignment(HorizontalAlignment.LEFT);
            leftAlignStyle.setIndention((short) 4);

            // Styles UNIQUEMENT pour les cellules de statut
            CellStyle statusEnCours = workbook.createCellStyle();
            statusEnCours.cloneStyleFrom(baseStyle);
            statusEnCours.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            statusEnCours.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle statusLivree = workbook.createCellStyle();
            statusLivree.cloneStyleFrom(baseStyle);
            statusLivree.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            statusLivree.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle statusAnnulee = workbook.createCellStyle();
            statusAnnulee.cloneStyleFrom(baseStyle);
            statusAnnulee.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            statusAnnulee.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Remplissage des données
            int rowIndex = 3; // Commencer à la ligne 3
            for (OrderDTO order : orders) {
                Row row = sheet.createRow(rowIndex++);
                row.setHeightInPoints(80); // Hauteur de ligne plus grande pour plus de padding

                StringBuilder articles = new StringBuilder();
                StringBuilder quantities = new StringBuilder();
                StringBuilder descriptions = new StringBuilder();

                if (order.getItems() != null && !order.getItems().isEmpty()) {
                    for (int i = 0; i < order.getItems().size(); i++) {
                        OrderItemDTO item = order.getItems().get(i);

                        // Utiliser des tirets pour séparer les éléments
                        if (i > 0) {
                            articles.append("\n- ");
                            quantities.append("\n");
                            descriptions.append("\n- ");
                        } else {
                            articles.append("- ");
                            descriptions.append("- ");
                        }

                        articles.append(item.getName());
                        quantities.append(item.getQuantity()); // Pas de tiret pour les quantités
                        descriptions.append(item.getDescription() != null ? item.getDescription() : "");
                    }
                }

                // Déterminer le style pour la colonne statut uniquement
                String status = order.getStatus().toLowerCase();
                CellStyle statusStyle = switch (status) {
                    case "livrée", "livree" -> statusLivree;
                    case "annulée", "annulee" -> statusAnnulee;
                    default -> statusEnCours;
                };

                String[] values = {
                        order.getDate() != null ? order.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "",
                        order.getStatus(),
                        articles.toString(),
                        quantities.toString(),
                        descriptions.toString(),
                        order.getComment() != null ? order.getComment() : ""
                };

                for (int col = 0; col < values.length; col++) {
                    Cell cell = row.createCell(col);
                    cell.setCellValue(values[col]);

                    // Appliquer le style coloré UNIQUEMENT à la colonne Statut (col == 1)
                    if (col == 1) {
                        cell.setCellStyle(statusStyle);
                    } else if (col == 2 || col == 4 || col == 5) {
                        // Articles, Descriptions, Commentaires - alignés à gauche
                        cell.setCellStyle(leftAlignStyle);
                    } else {
                        // Date et Quantités - centrés
                        cell.setCellStyle(baseStyle);
                    }
                }
            }

            // Ajuster automatiquement la hauteur des lignes pour le contenu
            for (int i = 3; i <= rowIndex; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    row.setHeightInPoints(-1); // Auto-ajustement de la hauteur
                }
            }

            // Créer le fichier en sortie
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}