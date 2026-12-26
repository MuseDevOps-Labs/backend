package com.pharma.inventory.service;

import com.pharma.inventory.model.InventoryItem;
import com.pharma.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository repository;

    @InjectMocks
    private InventoryService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<InventoryItem> expected = List.of(new InventoryItem());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsEntity() {
        InventoryItem expected = new InventoryItem();
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        assertSame(expected, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenEntityDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.findById(99L));

        assertEquals("Inventory item not found with id: 99", exception.getMessage());
    }

    @Test
    void createSavesEntity() {
        InventoryItem entity = new InventoryItem();
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity, service.create(entity));
        verify(repository).save(entity);
    }

    @Test
    void updateChangesExpectedFields() {
        InventoryItem existing = new InventoryItem();
        InventoryItem updated = new InventoryItem();


        updated.setItemName("Updated item");
        updated.setItemType(InventoryItem.ItemType.RAW_MATERIAL);
        updated.setQuantity(25);
        updated.setUnitOfMeasure("kg");
        updated.setStatus(InventoryItem.Status.INACTIVE);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        InventoryItem result = service.update(1L, updated);

        assertEquals("Updated item", result.getItemName());
        assertEquals(InventoryItem.ItemType.RAW_MATERIAL, result.getItemType());
        assertEquals(25, result.getQuantity());
        assertEquals("kg", result.getUnitOfMeasure());
        assertEquals(InventoryItem.Status.INACTIVE, result.getStatus());
        verify(repository).save(existing);

    }

    @Test
    void deleteRemovesEntityById() {
        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void findActiveReturnsRepositoryResults() {
        List<InventoryItem> expected = List.of(new InventoryItem());
        when(repository.findAllActive()).thenReturn(expected);

        assertEquals(expected, service.findActive());
        verify(repository).findAllActive();
    }
}
