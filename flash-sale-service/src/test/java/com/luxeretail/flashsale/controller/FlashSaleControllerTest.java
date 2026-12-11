
package com.luxeretail.flashsale.controller;

import com.luxeretail.flashsale.dto.FlashSaleRequest;
import com.luxeretail.flashsale.dto.FlashSaleResponse;
import com.luxeretail.flashsale.entity.FlashSaleStatus;
import com.luxeretail.flashsale.service.FlashSaleService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlashSaleControllerTest {

    @Mock
    private FlashSaleService flashSaleService;

    @InjectMocks
    private FlashSaleController flashSaleController;

    private final UUID saleId = UUID.randomUUID();

    private FlashSaleResponse createResponse() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        return new FlashSaleResponse(
                saleId,
                1L,
                "Holiday Flash Sale",
                "Special discount",
                new BigDecimal("20.00"),
                100,
                0,
                100,
                start,
                end,
                FlashSaleStatus.SCHEDULED,
                LocalDateTime.now()
        );
    }

    private FlashSaleRequest createRequest() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        return new FlashSaleRequest(
                1L,
                "Holiday Flash Sale",
                "Special discount",
                new BigDecimal("20.00"),
                100,
                start,
                end
        );
    }

    @Test
    void createFlashSaleShouldReturnCreatedSale() {
        FlashSaleRequest request = createRequest();
        FlashSaleResponse response = createResponse();

        when(flashSaleService.createFlashSale(request)).thenReturn(response);

        FlashSaleResponse result =
                flashSaleController.createFlashSale(request);

        assertSame(response, result);
        verify(flashSaleService).createFlashSale(request);
    }

    @Test
    void getAllFlashSalesShouldReturnAllSales() {
        List<FlashSaleResponse> sales = List.of(createResponse());

        when(flashSaleService.getAllFlashSales()).thenReturn(sales);

        List<FlashSaleResponse> result =
                flashSaleController.getAllFlashSales();

        assertEquals(1, result.size());
        assertSame(sales, result);
        verify(flashSaleService).getAllFlashSales();
    }

    @Test
    void getFlashSaleByIdShouldReturnSale() {
        FlashSaleResponse response = createResponse();

        when(flashSaleService.getFlashSaleById(saleId))
                .thenReturn(response);

        FlashSaleResponse result =
                flashSaleController.getFlashSaleById(saleId);

        assertSame(response, result);
        verify(flashSaleService).getFlashSaleById(saleId);
    }

    @Test
    void getActiveFlashSalesShouldReturnActiveSales() {
        List<FlashSaleResponse> sales = List.of(createResponse());

        when(flashSaleService.getActiveFlashSales()).thenReturn(sales);

        List<FlashSaleResponse> result =
                flashSaleController.getActiveFlashSales();

        assertSame(sales, result);
        verify(flashSaleService).getActiveFlashSales();
    }

    @Test
    void reserveFlashSaleUnitShouldReturnUpdatedSale() {
        FlashSaleResponse response = createResponse();

        when(flashSaleService.reserveFlashSaleUnit(saleId))
                .thenReturn(response);

        FlashSaleResponse result =
                flashSaleController.reserveFlashSaleUnit(saleId);

        assertSame(response, result);
        verify(flashSaleService).reserveFlashSaleUnit(saleId);
    }

    @Test
    void cancelFlashSaleShouldReturnCancelledSale() {
        FlashSaleResponse response = createResponse();

        when(flashSaleService.cancelFlashSale(saleId))
                .thenReturn(response);

        FlashSaleResponse result =
                flashSaleController.cancelFlashSale(saleId);

        assertSame(response, result);
        verify(flashSaleService).cancelFlashSale(saleId);
    }
}
