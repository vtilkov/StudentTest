package ru;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentTest {

    private Student student;

    @Mock
    private GradeCheckService mockGradeCheckService;

    @BeforeEach
    void setUp() {
        //Используем конструктор с внедрением сервиса для проверки оценок
        student = new Student("Иван Петров", mockGradeCheckService);
    }

    //Тест - оценка в пределах корректности добавляемой оценки (сервис возвращает true)
    @Test
    void testAddValidGradeWhenServiceReturnsTrue() {
        //для оценки 5 возвращаем true
        when(mockGradeCheckService.isValidGrade(5)).thenReturn(true);

        student.addGradeWithService(5);

        //проверим, что оценка добавлена
        assertEquals(1, student.getGrades().size());
        assertEquals(5, student.getGrades().get(0)); //++

        // Проверяем, что метод сервиса был вызван ровно один раз с аргументом 5
        verify(mockGradeCheckService, times(1)).isValidGrade(5);
    }

    //Тест - отклонение оценки в пределах корректности добавляемой оценки (сервис возвращает false)
    @Test
    void testAddInvalidGradeWhenServiceReturnsFalse() {
        //для оценки 6 возвращаем false
        when(mockGradeCheckService.isValidGrade(6)).thenReturn(false);

        //проверим, что исключение выбрасывается
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            student.addGradeWithService(6);
        });

        assertEquals("6 is wrong grade", exception.getMessage());

        //проверим, что список оценок остался пустым
        assertTrue(student.getGrades().isEmpty());

        //проверим, что метод сервиса был вызван ровно один раз с аргументом 6
        verify(mockGradeCheckService, times(1)).isValidGrade(6);
    }

    // Тест - несколько вызовов сервиса с разными оценками
    @Test
    void testMultipleGradeAdditionsWithService() {
        //настроим заглушку для разных оценок
        when(mockGradeCheckService.isValidGrade(5)).thenReturn(true);
        when(mockGradeCheckService.isValidGrade(4)).thenReturn(true);
        when(mockGradeCheckService.isValidGrade(1)).thenReturn(false);

        //добавим корректные оценки
        student.addGradeWithService(5);
        student.addGradeWithService(4);

        //пробуем добавить некорректную оценку (!оценка)
        assertThrows(IllegalArgumentException.class, () -> student.addGradeWithService(1));

        //проверим результат
        assertEquals(2, student.getGrades().size());
        assertTrue(student.getGrades().contains(5));
        assertTrue(student.getGrades().contains(4));

        //проверим вызовы сервиса
        verify(mockGradeCheckService, times(1)).isValidGrade(5);
        verify(mockGradeCheckService, times(1)).isValidGrade(4);
        verify(mockGradeCheckService, times(1)).isValidGrade(1);
        verify(mockGradeCheckService, times(3)).isValidGrade(anyInt());
    }

    // Тест - граничных значений с заглушкой
    @Test
    void testBoundaryValuesWithService() {
        //проверим минимально дрпустимую оценку
        when(mockGradeCheckService.isValidGrade(2)).thenReturn(true);
        student.addGradeWithService(2);

        //проверим максимально дрпустимую оценку
        when(mockGradeCheckService.isValidGrade(5)).thenReturn(true);
        student.addGradeWithService(5);

        //проверим оценку ниже минимума
        when(mockGradeCheckService.isValidGrade(1)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> student.addGradeWithService(1));

        //проверим оценку ниже максимума
        when(mockGradeCheckService.isValidGrade(6)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> student.addGradeWithService(6));

        assertEquals(2, student.getGrades().size());
    }

    // Тест - проверка, что сервис вызывается с правильными параметрами
    @Test
    void testServiceCalledWithCorrectParameters() {
        when(mockGradeCheckService.isValidGrade(anyInt())).thenReturn(true);

        student.addGradeWithService(3);
        student.addGradeWithService(4);

        //проверим, что сервис вызван с конкретными значениями
        verify(mockGradeCheckService).isValidGrade(3);
        verify(mockGradeCheckService).isValidGrade(4);

        //проверим, что не было вызовов с другими значениями
        verify(mockGradeCheckService, never()).isValidGrade(1);
        verify(mockGradeCheckService, never()).isValidGrade(6);
    }
}