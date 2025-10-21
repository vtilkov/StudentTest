package ru;

import lombok.*;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpEntity;

import java.util.ArrayList;
import java.util.List;

@ToString
@EqualsAndHashCode
public class Student {

    @Getter
    @Setter
    private String name;
    private List<Integer> grades = new ArrayList<>();

    private GradeCheckService gradeCheckService; //сервис для проверки оценок

    public Student(String name) {
        this.name = name;
        this.gradeCheckService = new MockGradeCheckService(); //заглушка по умолчанию
    }

    //Конструктор с возможностью для внедрения заглушки для тестирования
    public Student(String name, GradeCheckService gradeCheckService) {
        this.name = name;
        this.gradeCheckService = gradeCheckService;
    }

    /*
    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }*/

    /*
    public List<Integer> getGrades() {
        return grades;
    }*/

    // Исправленный метод
    public List<Integer> getGrades() {
        return new ArrayList<>(grades); //возвращаем копию списка
    }

    /*
    public void addGrade(int grade) {
        if (grade < 2 || grade > 5) {
            throw new IllegalArgumentException(grade + " is wrong grade");
        }
        grades.add(grade);
    }*/

    @SneakyThrows
    public void addGrade(int grade) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet request = new HttpGet("http://localhost:5352/checkGrade?grade="+grade);
        CloseableHttpResponse httpResponse = httpClient.execute(request);
        HttpEntity entity = httpResponse.getEntity();
        if(!Boolean.parseBoolean(EntityUtils.toString(entity))){
            throw new IllegalArgumentException(grade + " is wrong grade");
        }
        grades.add(grade);
    }

    // Собственно наша заглушка которая возврощает true или false имитируя поход на какой то там ресурс (не важно)
    // (альтернативная реализация с использованием внедренного сервиса (без http))
    public void addGradeWithService(int grade) {
        //используем внедренный сервис для проверки (сервис для проверки оценок)
        if (!gradeCheckService.isValidGrade(grade)) {
            throw new IllegalArgumentException(grade + " is wrong grade");
        }
        grades.add(grade);
    }

    @SneakyThrows
    public int raiting() {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet request = new HttpGet("http://localhost:5352/educ?sum="+grades.stream().mapToInt(x->x).sum());
        CloseableHttpResponse httpResponse = httpClient.execute(request);
        HttpEntity entity = httpResponse.getEntity();
        return Integer.parseInt(EntityUtils.toString(entity));
    }

    /*
    //геттер и сеттер для сервиса (mock)
    public GradeCheckService getGradeCheckService() {
        return gradeCheckService;
    }

    public void setGradeCheckService(GradeCheckService gradeCheckService) {
        this.gradeCheckService = gradeCheckService;
    }/*

    /*
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 13 * hash + Objects.hashCode(this.name);
        hash = 13 * hash + Objects.hashCode(this.grades);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Student other = (Student) obj;
        if (!Objects.equals(this.name, other.name)) {
            return false;
        }
        return Objects.equals(this.grades, other.grades);
    }*/

    @Override
    public String toString() {
        return "Student{" + "name=" + name + ", grades=" + grades + '}';
    }
}