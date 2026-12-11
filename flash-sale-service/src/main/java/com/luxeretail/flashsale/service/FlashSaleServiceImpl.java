
package com.luxeretail.flashsale.service;

import com.luxeretail.flashsale.dto.FlashSaleRequest;
import com.luxeretail.flashsale.dto.FlashSaleResponse;
import com.luxeretail.flashsale.entity.FlashSale;
import com.luxeretail.flashsale.entity.FlashSaleStatus;
import com.luxeretail.flashsale.exception.FlashSaleNotFoundException;
import com.luxeretail.flashsale.exception.FlashSaleOperationException;
import com.luxeretail.flashsale.repository.FlashSaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FlashSaleServiceImpl implements FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;

    public FlashSaleServiceImpl(FlashSaleRepository flashSaleRepository) {
        this.flashSaleRepository = flashSaleRepository;
    }

    @Override
    public FlashSaleResponse createFlashSale(FlashSaleRequest request) {

        LocalDateTime now = LocalDateTime.now();

        if (!request.startTime().isBefore(request.endTime())) {
            throw new FlashSaleOperationException(
                    "Sale start time must be before end time"
            );
        }

        if (!request.endTime().isAfter(now)) {
            throw new FlashSaleOperationException(
                    "Sale end time must be in the future"
            );
        }

        FlashSale flashSale = new FlashSale();

        flashSale.setProductId(request.productId());
        flashSale.setSaleName(request.saleName());
        flashSale.setDescription(request.description());
        flashSale.setDiscountPercentage(request.discountPercentage());
        flashSale.setTotalQuantity(request.totalQuantity());
        flashSale.setSoldQuantity(0);
        flashSale.setStartTime(request.startTime());
        flashSale.setEndTime(request.endTime());
        flashSale.setStatus(FlashSaleStatus.SCHEDULED);

        FlashSale savedSale = flashSaleRepository.save(flashSale);

        updateSaleStatuses();

        return mapToResponse(savedSale);
    }

    @Override
    public List<FlashSaleResponse> getAllFlashSales() {

        updateSaleStatuses();

        return flashSaleRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public FlashSaleResponse getFlashSaleById(UUID id) {

        updateSaleStatuses();

        FlashSale flashSale = findSale(id);

        return mapToResponse(flashSale);
    }

    @Override
    public List<FlashSaleResponse> getActiveFlashSales() {

        updateSaleStatuses();

        return flashSaleRepository.findByStatus(FlashSaleStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public FlashSaleResponse reserveFlashSaleUnit(UUID id) {

        updateSaleStatuses();

        LocalDateTime now = LocalDateTime.now();

        int updated = flashSaleRepository.reserveOneUnit(
                id,
                FlashSaleStatus.ACTIVE,
                now
        );

        if (updated == 0) {

            FlashSale sale = findSale(id);

            if (sale.getStatus() != FlashSaleStatus.ACTIVE) {
                throw new FlashSaleOperationException(
                        "This flash sale is not currently active"
                );
            }

            if (sale.getSoldQuantity() >= sale.getTotalQuantity()) {
                throw new FlashSaleOperationException(
                        "Flash sale quantity is sold out"
                );
            }

            throw new FlashSaleOperationException(
                    "Flash sale reservation is not available"
            );
        }

        return mapToResponse(findSale(id));
    }

    @Override
    public FlashSaleResponse cancelFlashSale(UUID id) {

        FlashSale sale = findSale(id);

        if (sale.getStatus() == FlashSaleStatus.COMPLETED
                || sale.getStatus() == FlashSaleStatus.CANCELLED) {
            throw new FlashSaleOperationException(
                    "This flash sale cannot be cancelled"
            );
        }

        sale.setStatus(FlashSaleStatus.CANCELLED);

        FlashSale updatedSale = flashSaleRepository.save(sale);

        return mapToResponse(updatedSale);
    }

    private void updateSaleStatuses() {

        LocalDateTime now = LocalDateTime.now();

        flashSaleRepository.activateScheduledSales(
                FlashSaleStatus.SCHEDULED,
                FlashSaleStatus.ACTIVE,
                now
        );

        flashSaleRepository.completeExpiredSales(
                FlashSaleStatus.SCHEDULED,
                FlashSaleStatus.ACTIVE,
                FlashSaleStatus.COMPLETED,
                now
        );
    }

    private FlashSale findSale(UUID id) {

        return flashSaleRepository.findById(id)
                .orElseThrow(() -> new FlashSaleNotFoundException(
                        "Flash sale not found: " + id
                ));
    }

    private FlashSaleResponse mapToResponse(FlashSale sale) {

        int remainingQuantity =
                sale.getTotalQuantity() - sale.getSoldQuantity();

        return new FlashSaleResponse(
                sale.getId(),
                sale.getProductId(),
                sale.getSaleName(),
                sale.getDescription(),
                sale.getDiscountPercentage(),
                sale.getTotalQuantity(),
                sale.getSoldQuantity(),
                remainingQuantity,
                sale.getStartTime(),
                sale.getEndTime(),
                sale.getStatus(),
                sale.getCreatedAt()
        );
    }
}
