package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.OrderCommentDTO;
import com.university.deptmgmt.department_management_backend.dto.OrderDTO;
import com.university.deptmgmt.department_management_backend.dto.OrderItemDTO;
import com.university.deptmgmt.department_management_backend.exception.OrderNotFoundException;
import com.university.deptmgmt.department_management_backend.model.Order;
import com.university.deptmgmt.department_management_backend.model.OrderComment;
import com.university.deptmgmt.department_management_backend.model.OrderItem;
import com.university.deptmgmt.department_management_backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Map Order entity to OrderDTO with OrderCommentDTO mapping
    private OrderDTO mapToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setDate(order.getDate());
        dto.setStatus(order.getStatus());

        List<OrderCommentDTO> commentsDTO = order.getComments().stream()
                .map(this::mapCommentToDTO)
                .collect(Collectors.toList());
        dto.setComments(commentsDTO);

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

    // Map OrderDTO to Order entity (now including comments)
    private Order mapToEntity(OrderDTO dto) {
        Order order = new Order();
        order.setId(dto.getId());
        order.setDate(dto.getDate());
        order.setStatus(dto.getStatus());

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

        // Map comments from DTO to entity
        List<OrderComment> comments = new ArrayList<>();
        if (dto.getComments() != null) {
            for (OrderCommentDTO commentDTO : dto.getComments()) {
                OrderComment comment = new OrderComment();
                comment.setText(commentDTO.getText());
                comment.setCreatedAt(commentDTO.getCreatedAt());
                comments.add(comment);
            }
        }
        order.setComments(comments);

        return order;
    }

    // Map OrderComment entity to DTO
    private OrderCommentDTO mapCommentToDTO(OrderComment comment) {
        return new OrderCommentDTO(comment.getText(), comment.getCreatedAt());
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
        // Initialize comments to avoid lazy loading issues
        order.getComments().size();
        return mapToDTO(order);
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        Order order = mapToEntity(orderDTO);
        order.setDate(LocalDate.now());
        Order savedOrder = orderRepository.save(order);
        return mapToDTO(savedOrder);
    }

    @Transactional
    public OrderDTO addComment(Long orderId, String commentText) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.getComments().add(new OrderComment(commentText, LocalDateTime.now()));
        Order updatedOrder = orderRepository.save(order);
        return mapToDTO(updatedOrder);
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

        orderRepository.save(existingOrder);
    }

    // New method: add a single item to an existing order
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
}
