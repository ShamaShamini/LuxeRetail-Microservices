
package com.luxeretail.flashsale.service;

import com.luxeretail.flashsale.dto.FlashSaleRequest;
import com.luxeretail.flashsale.dto.FlashSaleResponse;
import com.luxeretail.flashsale.entity.FlashSale;
import com.luxeretail.flashsale.entity.FlashSaleStatus;
import com.luxeretail.flashsale.exception.FlashSaleNotFoundException;
import com.luxeretail.flashsale.exception.FlashSaleOperationException;
import com.luxeretail.flashsale.repository.FlashSaleRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlashSaleServiceImplTest {

    @Mock
    private FlashSaleRepository flashSaleRepository;

    @InjectMocks
    private FlashSaleServiceImpl flashSaleService;

    private final UUID saleId = UUID.randomUUID();

    private FlashSale createSale(
            FlashSaleStatus status,
            int soldQuantity,
            int totalQuantity
    ) {
        FlashSale sale = new FlashSale();
        sale.setId(saleId);
        sale.setProductId(1L);
        sale.setSaleName("Flash Sale");
        sale.setDescription("Test flash sale");
        sale.setDiscountPercentage(new BigDecimal("20.00"));
        sale.setTotalQuantity(totalQuantity);
        sale.setSoldQuantity(soldQuantity);
        sale.setStartTime(LocalDateTime.now().minusMinutes(5));
        sale.setEndTime(LocalDateTime.now().plusHours(1));
        sale.setStatus(status);
        return sale;
    }

    private FlashSaleRequest validRequest() {
        LocalDateTime now = LocalDateTime.now();

        return new FlashSaleRequest(
                1L,
                "Weekend Flash Sale",
                "Special discount",
                new BigDecimal("20.00"),
                100,
                now.plusMinutes(10),
                now.plusHours(2)
        );
    }

    @Test
    void createFlashSaleShouldCreateSaleSuccessfully() {
        FlashSale savedSale = new FlashSale();
        savedSale.setId(saleId);

        when(flashSaleRepository.save(any(FlashSale.class)))
                .thenAnswer(invocation -> {
                    FlashSale sale = invocation.getArgument(0);
                    sale.setId(saleId);
                    return sale;
                });

        FlashSaleResponse response =
                flashSaleService.createFlashSale(validRequest());

        assertNotNull(response);
        assertEquals(saleId, response.id());
        assertEquals(1L, response.productId());
        assertEquals("Weekend Flash Sale", response.saleName());
        assertEquals(new BigDecimal("20.00"), response.discountPercentage());
        assertEquals(100, response.totalQuantity());
        assertEquals(0, response.soldQuantity());
        assertEquals(100, response.remainingQuantity());
        assertEquals(FlashSaleStatus.SCHEDULED, response.status());

        verify(flashSaleRepository).save(any(FlashSale.class));
        verify(flashSaleRepository).activateScheduledSales(
                any(), any(), any()
        );
        verify(flashSaleRepository).completeExpiredSales(
                any(), any(), any(), any()
        );
    }

    @Test
    void createFlashSaleShouldRejectStartTimeAfterEndTime() {
        LocalDateTime now = LocalDateTime.now();

        FlashSaleRequest request = new FlashSaleRequest(
                1L,
                "Invalid Sale",
                "Invalid time range",
                new BigDecimal("20.00"),
                100,
                now.plusHours(2),
                now.plusHours(1)
        );

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.createFlashSale(request)
        );

        verify(flashSaleRepository, never()).save(any());
    }

    @Test
    void createFlashSaleShouldRejectEqualStartAndEndTimes() {
        LocalDateTime time = LocalDateTime.now().plusHours(1);

        FlashSaleRequest request = new FlashSaleRequest(
                1L,
                "Invalid Sale",
                "Equal times",
                new BigDecimal("20.00"),
                100,
                time,
                time
        );

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.createFlashSale(request)
        );

        verify(flashSaleRepository, never()).save(any());
    }

    @Test
    void createFlashSaleShouldRejectEndTimeInThePast() {
        LocalDateTime now = LocalDateTime.now();

        FlashSaleRequest request = new FlashSaleRequest(
                1L,
                "Expired Sale",
                "Past end time",
                new BigDecimal("20.00"),
                100,
                now.minusHours(2),
                now.minusHours(1)
        );

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.createFlashSale(request)
        );

        verify(flashSaleRepository, never()).save(any());
    }

    @Test
    void getAllFlashSalesShouldReturnAllSales() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 10, 100
        );

        when(flashSaleRepository.findAll())
                .thenReturn(List.of(sale));

        List<FlashSaleResponse> responses =
                flashSaleService.getAllFlashSales();

        assertEquals(1, responses.size());
        assertEquals(saleId, responses.get(0).id());
        assertEquals(90, responses.get(0).remainingQuantity());

        verify(flashSaleRepository).findAll();
    }

    @Test
    void getAllFlashSalesShouldReturnEmptyListWhenNoSalesExist() {
        when(flashSaleRepository.findAll()).thenReturn(List.of());

        List<FlashSaleResponse> responses =
                flashSaleService.getAllFlashSales();

        assertTrue(responses.isEmpty());
    }

    @Test
    void getFlashSaleByIdShouldReturnSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 5, 50
        );

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        FlashSaleResponse response =
                flashSaleService.getFlashSaleById(saleId);

        assertEquals(saleId, response.id());
        assertEquals(45, response.remainingQuantity());
        assertEquals(FlashSaleStatus.ACTIVE, response.status());
    }

    @Test
    void getFlashSaleByIdShouldThrowWhenSaleDoesNotExist() {
        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.empty());

        assertThrows(
                FlashSaleNotFoundException.class,
                () -> flashSaleService.getFlashSaleById(saleId)
        );
    }

    @Test
    void getActiveFlashSalesShouldReturnActiveSales() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 10, 100
        );

        when(flashSaleRepository.findByStatus(FlashSaleStatus.ACTIVE))
                .thenReturn(List.of(sale));

        List<FlashSaleResponse> responses =
                flashSaleService.getActiveFlashSales();

        assertEquals(1, responses.size());
        assertEquals(FlashSaleStatus.ACTIVE, responses.get(0).status());

        verify(flashSaleRepository)
                .findByStatus(FlashSaleStatus.ACTIVE);
    }

    @Test
    void getActiveFlashSalesShouldReturnEmptyList() {
        when(flashSaleRepository.findByStatus(FlashSaleStatus.ACTIVE))
                .thenReturn(List.of());

        List<FlashSaleResponse> responses =
                flashSaleService.getActiveFlashSales();

        assertTrue(responses.isEmpty());
    }

    @Test
    void reserveFlashSaleUnitShouldReserveSuccessfully() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 11, 100
        );

        when(flashSaleRepository.reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        )).thenReturn(1);

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        FlashSaleResponse response =
                flashSaleService.reserveFlashSaleUnit(saleId);

        assertNotNull(response);
        assertEquals(saleId, response.id());
        assertEquals(89, response.remainingQuantity());

        verify(flashSaleRepository).reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        );
    }

    @Test
    void reserveFlashSaleUnitShouldRejectInactiveSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.SCHEDULED, 0, 100
        );

        when(flashSaleRepository.reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        )).thenReturn(0);

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.reserveFlashSaleUnit(saleId)
        );
    }

    @Test
    void reserveFlashSaleUnitShouldRejectSoldOutSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 100, 100
        );

        when(flashSaleRepository.reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        )).thenReturn(0);

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.reserveFlashSaleUnit(saleId)
        );
    }

    @Test
    void reserveFlashSaleUnitShouldRejectUnavailableReservation() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 10, 100
        );

        when(flashSaleRepository.reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        )).thenReturn(0);

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.reserveFlashSaleUnit(saleId)
        );
    }

    @Test
    void reserveFlashSaleUnitShouldThrowWhenSaleDoesNotExist() {
        when(flashSaleRepository.reserveOneUnit(
                eq(saleId), eq(FlashSaleStatus.ACTIVE), any()
        )).thenReturn(0);

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.empty());

        assertThrows(
                FlashSaleNotFoundException.class,
                () -> flashSaleService.reserveFlashSaleUnit(saleId)
        );
    }

    @Test
    void cancelFlashSaleShouldCancelScheduledSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.SCHEDULED, 0, 100
        );

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        when(flashSaleRepository.save(sale)).thenReturn(sale);

        FlashSaleResponse response =
                flashSaleService.cancelFlashSale(saleId);

        assertEquals(FlashSaleStatus.CANCELLED, response.status());
        verify(flashSaleRepository).save(sale);
    }

    @Test
    void cancelFlashSaleShouldCancelActiveSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.ACTIVE, 5, 100
        );

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        when(flashSaleRepository.save(sale)).thenReturn(sale);

        FlashSaleResponse response =
                flashSaleService.cancelFlashSale(saleId);

        assertEquals(FlashSaleStatus.CANCELLED, response.status());
    }

    @Test
    void cancelFlashSaleShouldRejectCompletedSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.COMPLETED, 100, 100
        );

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.cancelFlashSale(saleId)
        );

        verify(flashSaleRepository, never()).save(any());
    }

    @Test
    void cancelFlashSaleShouldRejectAlreadyCancelledSale() {
        FlashSale sale = createSale(
                FlashSaleStatus.CANCELLED, 0, 100
        );

        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.of(sale));

        assertThrows(
                FlashSaleOperationException.class,
                () -> flashSaleService.cancelFlashSale(saleId)
        );

        verify(flashSaleRepository, never()).save(any());
    }

    @Test
    void cancelFlashSaleShouldThrowWhenSaleDoesNotExist() {
        when(flashSaleRepository.findById(saleId))
                .thenReturn(Optional.empty());

        assertThrows(
                FlashSaleNotFoundException.class,
                () -> flashSaleService.cancelFlashSale(saleId)
        );

        verify(flashSaleRepository, never()).save(any());
    }
}
