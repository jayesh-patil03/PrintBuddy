package com.printbuddy.backend.service;

import com.printbuddy.backend.dto.CreatePrintShopRequest;
import com.printbuddy.backend.dto.UpdatePrintShopRequest;
import com.printbuddy.backend.dto.PrintShopResponse;
import com.printbuddy.backend.entity.PrintShop;
import com.printbuddy.backend.entity.User;
import com.printbuddy.backend.enums.Role;
import com.printbuddy.backend.repository.PrintShopRepository;
import com.printbuddy.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PrintShopService {

    private final PrintShopRepository printShopRepository;
    private final UserRepository userRepository;

    public PrintShopService(
            PrintShopRepository printShopRepository,
            UserRepository userRepository
    ) {
        this.printShopRepository = printShopRepository;
        this.userRepository = userRepository;
    }

    // Create a new printing shop
    @Transactional
    public PrintShopResponse createShop(
            Long userId,
            CreatePrintShopRequest request
    ) {

        User owner = getShopkeeper(userId);

        if (printShopRepository.existsByOwnerId(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already own a printing shop"
            );
        }

        PrintShop shop = new PrintShop();

        shop.setOwner(owner);
        shop.setShopName(request.shopName().trim());
        shop.setAddress(request.address().trim());
        shop.setPhoneNumber(request.phoneNumber().trim());
        shop.setBlackWhitePrice(request.blackWhitePrice());
        shop.setColorPrice(request.colorPrice());
        shop.setActive(true);

        PrintShop savedShop = printShopRepository.save(shop);

        return mapToResponse(savedShop);
    }

    // Retrieve the authenticated shopkeeper's shop
    @Transactional(readOnly = true)
    public PrintShopResponse getMyShop(Long userId) {

        getShopkeeper(userId);

        PrintShop shop = printShopRepository
                .findByOwnerId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Printing shop not found"
                ));

        return mapToResponse(shop);
    }

    // Update the authenticated shopkeeper's shop
    @Transactional
    public PrintShopResponse updateMyShop(
            Long userId,
            UpdatePrintShopRequest request
    ) {

        getShopkeeper(userId);

        PrintShop shop = printShopRepository
                .findByOwnerId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Printing shop not found"
                ));

        shop.setShopName(request.shopName().trim());
        shop.setAddress(request.address().trim());
        shop.setPhoneNumber(request.phoneNumber().trim());
        shop.setBlackWhitePrice(request.blackWhitePrice());
        shop.setColorPrice(request.colorPrice());
        shop.setActive(request.active());

        PrintShop updatedShop = printShopRepository.save(shop);

        return mapToResponse(updatedShop);
    }

    // Retrieve all available printing shops
    @Transactional(readOnly = true)
    public List<PrintShopResponse> getActiveShops() {

        return printShopRepository.findAllByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve a specific available printing shop
    @Transactional(readOnly = true)
    public PrintShopResponse getActiveShopById(Long shopId) {

        PrintShop shop = printShopRepository.findById(shopId)
                .filter(PrintShop::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Printing shop not available"
                ));

        return mapToResponse(shop);
    }

    // Verify authenticated user and role
    private User getShopkeeper(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User account not found"
                ));

        if (user.getRole() != Role.SHOPKEEPER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only shopkeepers can perform this operation"
            );
        }

        return user;
    }

    // Convert entity into response DTO
    private PrintShopResponse mapToResponse(PrintShop shop) {

        return new PrintShopResponse(
                shop.getId(),
                shop.getShopName(),
                shop.getAddress(),
                shop.getPhoneNumber(),
                shop.getBlackWhitePrice(),
                shop.getColorPrice(),
                shop.isActive(),
                shop.getCreatedAt()
        );
    }
}