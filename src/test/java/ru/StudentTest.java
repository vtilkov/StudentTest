package ru;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

class StudentTest {

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("Иван Петров");
    }

    // Тест на инкапсуляцию (нельзя изменить оценки через getter)
    @Test
    void testEncapsulationWhenModifyingReturnedGrades() {

        student.addGrade(5);
        student.addGrade(4);

        //List<Integer> grades = List.of(4, 5);
        List<Integer> grades = student.getGrades();

        //попытка изменить список должна вызвать исключение
        assertThrows(UnsupportedOperationException.class, () -> {
            grades.add(3); // Не должно сработать
        });

        //проверим, что оригинальный список не изменился
        assertEquals(2, student.getGrades().size());

        /*Assertions.assertThrows(UnsupportedOperationException.class, () -> { stud.addGrade(grades.get(0));});*/
    }

    // Тест на инкапсуляцию (изменения в полученном списке не повлияют на оригинал)
    @Test
    void testEncapsulationWithGradesCopy() {
        //List<Integer> grades = List.of(4, 5);
        student.addGrade(5);
        student.addGrade(4);

        List<Integer> gradesCopy = student.getGrades();
        gradesCopy.add(3); // ИЗМЕНИМ копию

        //оригинальный список не должен измениться
        assertEquals(2, student.getGrades().size());
        assertEquals(3, gradesCopy.size()); //копия изменилась
    }

    // Тест конструктора
    @Test
    void testConstructor() {
        assertEquals("Иван Петров", student.getName());
        assertTrue(student.getGrades().isEmpty());
    }

    // Тест setName и getName
    @Test
    void testSetAndGetName() {
        student.setName("Мария Сидорова");
        assertEquals("Мария Сидорова", student.getName());
    }

    // Тест добавления корректных оценок
    @Test
    void testAddValidGrade() {
        student.addGrade(2);
        student.addGrade(3);
        student.addGrade(4);
        student.addGrade(5);

        //List<Integer> grades = List.of(2,3,4,5);
        List<Integer> grades = student.getGrades();
        assertEquals(4, grades.size());
        assertTrue(grades.contains(2));
        assertTrue(grades.contains(3));
        assertTrue(grades.contains(4));
        assertTrue(grades.contains(5));
    }

    // Тест добавления некорректных оценок
    @Test
    void testAddInvalidGrade() {
        // Оценка меньше 2 (grade < 2)
        assertThrows(IllegalArgumentException.class, () -> {
            student.addGrade(1);
        });

        // Оценка больше 5 (grade > 5)
        assertThrows(IllegalArgumentException.class, () -> {
            student.addGrade(6);
        });

        // Оценка 0
        assertThrows(IllegalArgumentException.class, () -> {
            student.addGrade(0);
        });

        // Проверяем, что список остался пустым
        assertTrue(student.getGrades().isEmpty());
    }

    // Тест метода equals
    @Test
    void testEquals() {
        Student student1 = new Student("Иван");
        student1.addGrade(5);

        Student student2 = new Student("Иван");
        student2.addGrade(5);

        Student student3 = new Student("Петр");
        student3.addGrade(5);

        Student student4 = new Student("Иван");
        student4.addGrade(4);

        // Рефлексивность ((=) рефлексивно самому себе (a=a))
        assertEquals(student1, student1);

        // Симметричность (отношения одного элемента к другому следует и обратное отношение)
        assertEquals(student1, student2);
        assertEquals(student2, student1);

        // Разные имена
        assertNotEquals(student1, student3);

        // Разные оценки
        assertNotEquals(student1, student4);

        // Сравнение с null
        assertNotEquals(student1, null);

        // Сравнение с объектом другого класса
        assertNotEquals(student1, "не студент");
    }

    // Тест метода hashCode
    @Test
    void testHashCode() {
        Student student1 = new Student("Иван");
        student1.addGrade(5);

        Student student2 = new Student("Иван");
        student2.addGrade(5);

        //равные объекты должны иметь равные хэш-коды (Expected 419737406 == Actual 419737406)
        assertEquals(student1.hashCode(), student2.hashCode());
    }

    // Тест метода toString
    @Test
    void testToString() {
        Student student = new Student("Тест");
        student.addGrade(5);
        student.addGrade(4);

        String result = student.toString();
        assertTrue(result.contains("Тест"));
        assertTrue(result.contains("grades="));
        assertTrue(result.contains("5"));
        assertTrue(result.contains("4"));
    }

    // Тест на неизменяемость списка оценок при использовании unmodifiableList
    @Test
    void testUnmodifiableListBehavior() {
        student.addGrade(5);
        student.addGrade(4);

        List<Integer> unmodifiableGrades = student.getGrades();

        // Все операции модификации должны бросать исключение
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableGrades.add(3));
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableGrades.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableGrades.set(0, 3));
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableGrades.clear());
    }
}