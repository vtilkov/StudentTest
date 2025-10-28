package ru;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)

public class StudentServiceApiTest {
    private static final String BASE_URL = "http://localhost:8080";
    private static Integer createdStudentId;

    // иницализируемся / подготовимся к каждому тесту)) классная аннотация)
    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
        clearDatabase(); // очистка db перед каждым тестом для независимости
    }

    private void clearDatabase() {
        // удаляем всех студентов для чистоты тестов
        Response response = RestAssured.get("/topStudent");
        if (response.getStatusCode() == 200 && response.getBody().asString().trim().length() > 0) {
            // если есть студенты, удаляем их:
            RestAssured.delete("/student/1");
            RestAssured.delete("/student/2");
            RestAssured.delete("/student/3");
        }
    }

    /*get /student/{id} возвращает JSON студента с указанным ID и заполненным именем, если такой есть в базе, код 200.*/
    @Test
    @Order(1) //порядок
    public void testStudent1() {

        // создадим студента
        String studentJson = """
            {
                "id": 1,
                "name": "Иван Иванов",
                "marks": [5, 4, 5]
            }
            """;
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .post("/student")
                .then()
                .statusCode(201);

        // начитать нашего студента
        RestAssured.given()
                .pathParam("id", 1)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(1)) //1
                .body("name", not(emptyOrNullString())) //не пусто
                .body("marks", hasSize(3)); //3
        //System.out.println(studentJson);
    }

    /*get /student/{id} возвращает код 404, если студента с данным ID в базе нет.*/
    @Test
    @Order(2)
    public void testStudent2() {
        RestAssured.given()
                .pathParam("id", 999)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(404);
    }

    /*post /student добавляет студента в базу, если студента с таким ID ранее не было, при этом имя заполнено, код 201.*/
    @Test
    @Order(3)
    public void testStudent3() {

        // создадим студента
        String studentJson = """
            {
                "id": 2,
                "name": "Петр Петров",
                "marks": [3, 4, 5]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        // проверим, что студент добавлен
        RestAssured.given()
                .pathParam("id", 2)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Петр Петров"));
    }

    /*post /student обновляет студента в базе, если студент с таким ID ранее был, при этом имя заполнено, код 201.*/
    @Test
    @Order(4)
    public void testStudent4() {

        // создадим студента
        String initialStudentJson = """
            {
                "id": 3,
                "name": "Сергей Сергеев",
                "marks": [3, 3, 3]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(initialStudentJson)
                .post("/student");

        // обновим студента
        String updatedStudentJson = """
            {
                "id": 3,
                "name": "Сергей Обновленный",
                "marks": [5, 5, 5]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(updatedStudentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        //начитать студента после обновления
        RestAssured.given()
                .pathParam("id", 3)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Сергей Обновленный"))
                .body("marks", equalTo(new Integer[]{5, 5, 5}));
    }

    /*post /student добавляет студента в базу, если ID null, то возвращается назначенный ID, код 201.*/
    @Test
    @Order(5)
    public void testStudent5() {
        String studentJson = """
            {
                "id": null,
                "name": "Анонимный Студент",
                "marks": [4, 5, 4]
            }
            """;

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(201)
                .extract()
                .response();

        // проверим что вернулся id
        if (response.getBody().asString().trim().length() > 0) {
            Integer generatedId = response.jsonPath().getInt("id");
            assertNotNull(generatedId);
            createdStudentId = generatedId;

            // проверим что стедент доступен по сгенерированному id
            RestAssured.given()
                    .pathParam("id", generatedId)
                    .when()
                    .get("/student/{id}")
                    .then()
                    .statusCode(200)
                    .body("name", equalTo("Анонимный Студент"));
        }
    }

    /*post /student возвращает код 400, если имя не заполнено.*/
    @Test
    @Order(6)
    public void testStudent6() {
        String invalidStudentJson = """
            {
                "id": 4,
                "name": "",
                "marks": [5, 4]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(invalidStudentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(400);
    }

    /*post /student возвращает код 400, если имя не заполнено.*/
    @Test
    @Order(7)
    public void testStudent7() {
        String invalidStudentJson = """
            {
                "id": 5,
                "name": null,
                "marks": [5, 4]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(invalidStudentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(400);
    }

    /*delete /student/{id} удаляет студента с указанным ID из базы, код 200.*/
    @Test
    @Order(8)
    public void testStudent8() {
        // создадим студента
        String studentJson = """
            {
                "id": 6,
                "name": "Удаляем Студента",
                "marks": [3, 4]
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .post("/student");

        // delete студент
        RestAssured.given()
                .pathParam("id", 6)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

        // проверим, что сдуент удален
        RestAssured.given()
                .pathParam("id", 6)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(404);
    }

    /*delete /student/{id} возвращает код 404, если студента с таким ID в базе нет.*/
    @Test
    @Order(9)
    public void testStudent9() {
        RestAssured.given()
                .pathParam("id", 999)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(404);
    }

    /*get /topStudent код 200 и пустое тело, если ни у кого из студентов в базе нет оценок.*/
    @Test
    @Order(10)
    public void testStudent10() {
        RestAssured.given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body(emptyString());
    }

    /*get /topStudent код 200 и пустое тело, если ни у кого из студентов в базе нет оценок.*/
    @Test
    @Order(11)
    public void testStudent11() {
        // студенты без оценок
        String student1Json = """
            {
                "id": 7,
                "name": "Студент Без Оценок 1",
                "marks": []
            }
            """;

        String student2Json = """
            {
                "id": 8,
                "name": "Студент Без Оценок 2",
                "marks": []
            }
            """;

        RestAssured.given().contentType(ContentType.JSON).body(student1Json).post("/student");
        RestAssured.given().contentType(ContentType.JSON).body(student2Json).post("/student");

        RestAssured.given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body(emptyString());
    }

    /*get /topStudent код 200 и один студент, если у него максимальная средняя оценка, либо же среди всех студентов с максимальной средней у него их больше всего.*/
    @Test
    @Order(12)
    public void testStudent12() {
        // студенты с разными средними оценками
        String student1Json = """
            {
                "id": 9,
                "name": "Студент со средним 3",
                "marks": [3, 3, 3]
            }
            """;

        String student2Json = """
            {
                "id": 10,
                "name": "Студент со средним 4.5",
                "marks": [5, 4]
            }
            """;

        RestAssured.given().contentType(ContentType.JSON).body(student1Json).post("/student");
        RestAssured.given().contentType(ContentType.JSON).body(student2Json).post("/student");

        RestAssured.given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body("id", equalTo(10))
                .body("name", equalTo("Студент со средним 4.5"));
    }

    /*get /topStudent код 200 и один студент, если у него максимальная средняя оценка, либо же среди всех студентов с максимальной средней у него их больше всего.*/
    @Test
    @Order(13)
    public void testStudent13() {
        // создадим студентов с одинаковой средней / но разным количеством оценок
        String student1Json = """
            {
                "id": 11,
                "name": "Студент с 2 оценками",
                "marks": [5, 5]  // среднее 5.0
            }
            """;

        String student2Json = """
            {
                "id": 12,
                "name": "Студент с 3 оценками",
                "marks": [5, 5, 5]  //среднее 5.0 / но больше оценок
            }
            """;

        RestAssured.given().contentType(ContentType.JSON).body(student1Json).post("/student");
        RestAssured.given().contentType(ContentType.JSON).body(student2Json).post("/student");

        RestAssured.given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body("id", equalTo(12))
                .body("name", equalTo("Студент с 3 оценками"));
    }

    /*get /topStudent код 200 и несколько студентов, если у них всех эта оценка максимальная и при этом они равны по количеству оценок.*/
    @Test
    @Order(14)
    public void tesStudent14() {
        // создаем студентов с одинаковой средней / и одинаковым количеством оценок
        String student1Json = """
            {
                "id": 13,
                "name": "Студент 1",
                "marks": [5, 5, 4]  // среднее ~4.67
            }
            """;

        String student2Json = """
            {
                "id": 14,
                "name": "Студент 2", 
                "marks": [5, 4, 5]  // среднее ~4.67, те же 3 оценки
            }
            """;

        String student3Json = """
            {
                "id": 15,
                "name": "Студент 3",
                "marks": [4, 4, 4]  // среднее 4.0
            }
            """;

        RestAssured.given().contentType(ContentType.JSON).body(student1Json).post("/student");
        RestAssured.given().contentType(ContentType.JSON).body(student2Json).post("/student");
        RestAssured.given().contentType(ContentType.JSON).body(student3Json).post("/student");

        Response response = RestAssured.given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .extract()
                .response();

        //проверим,что вернулся массив студентов
        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("Студент 1") || responseBody.contains("Студент 2"));
    }

    /*Дополнительный балл за обеспечение независимости тестов между собой.*/
    //граничные случаи
    @Test
    @Order(15)
    public void testStudent15() {
        String studentJson = """
            {
                "id": 16,
                "name": "Студент с пустыми оценками",
                "marks": []
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        RestAssured.given()
                .pathParam("id", 16)
                .when()
                .get("/student/{id}")
                .then()
                .statusCode(200)
                .body("marks", empty()); //проверим, что студент создан с пустым массивом оценок
    }

    @Test
    @Order(16)
    public void testStudent16() {
        String studentJson = """
            {
                "id": 17,
                "name": "Студент с null оценками",
                "marks": null
            }
            """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(studentJson)
                .when()
                .post("/student")
                .then()
                .statusCode(201);
    }
}
