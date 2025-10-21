package ru;

public interface GradeCheckService {
    boolean isValidGrade(int grade);    //интерфейс для сервиса проверки оценок
}

//Заглушка сервиса проверки оценок
class MockGradeCheckService implements GradeCheckService {
    @Override
    public boolean isValidGrade(int grade) {
        return grade >= 2 && grade <= 5;    //проверяем оценки от 2 до 5
    }
}