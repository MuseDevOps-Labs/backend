package com.pharma.drugcatalog.service;

import com.pharma.drugcatalog.model.Drug;
import com.pharma.drugcatalog.repository.DrugRepository;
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
class DrugServiceTest {

    @Mock
    private DrugRepository repository;

    @InjectMocks
    private DrugService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Drug> expected = List.of(new Drug());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsEntity() {
        Drug expected = new Drug();
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        assertSame(expected, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenEntityDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.findById(99L));

        assertEquals("Drug not found with id: 99", exception.getMessage());
    }

    @Test
    void createSavesEntity() {
        Drug entity = new Drug();
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity, service.create(entity));
        verify(repository).save(entity);
    }

    @Test
    void updateChangesExpectedFields() {
        Drug existing = new Drug();
        Drug updated = new Drug();


        updated.setStatus(Drug.Status.INACTIVE);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Drug result = service.update(1L, updated);

        assertEquals(Drug.Status.INACTIVE, result.getStatus());
        verify(repository).save(existing);

    }

    @Test
    void deleteRemovesEntityById() {
        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void findActiveReturnsRepositoryResults() {
        List<Drug> expected = List.of(new Drug());
        when(repository.findAllActive()).thenReturn(expected);

        assertEquals(expected, service.findActive());
        verify(repository).findAllActive();
    }
}
