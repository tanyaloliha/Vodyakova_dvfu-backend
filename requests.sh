#!/usr/bin/env bash

echo "--- 1. Создать тренировку ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w1","name":"Yoga","type":"CARDIO","maxCapacity":2,"date":"2026-11-15"}'

echo -e "\n--- 2. Создать обычного клиента ---"
curl -i -X POST http://localhost:8080/clients -H "Content-Type: application/json" -d '{"id":"c1","name":"Ivan","subscriptionType":"STANDARD"}'

echo -e "\n--- 3. Создать премиум клиента ---"
curl -i -X POST http://localhost:8080/clients -H "Content-Type: application/json" -d '{"id":"c2","name":"Petr","subscriptionType":"PREMIUM"}'

echo -e "\n--- 4. Записать клиента на тренировку ---"
curl -i -X POST http://localhost:8080/enroll/c1/w1

echo -e "\n--- 5. Попытка записать того же клиента повторно (ОШИБКА 400) ---"
curl -i -X POST http://localhost:8080/enroll/c1/w1

echo -e "\n--- 6. Создать вторую тренировку (вместимость 1) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w2","name":"Boxing","type":"STRENGTH","maxCapacity":1,"date":"2026-11-15"}'

echo -e "\n--- 7. Записать премиум клиента на вторую тренировку (места закончатся) ---"
curl -i -X POST http://localhost:8080/enroll/c2/w2

echo -e "\n--- 8. Создать третьего клиента и попытаться записать на заполненную тренировку (ОШИБКА 400) ---"
curl -i -X POST http://localhost:8080/clients -H "Content-Type: application/json" -d '{"id":"c3","name":"Anna","subscriptionType":"STANDARD"}'
curl -i -X POST http://localhost:8080/enroll/c3/w2

echo -e "\n--- 9. Отменить запись ---"
curl -i -X DELETE http://localhost:8080/enroll/c1/w1

echo -e "\n--- 10. ПРОВЕРКА: Неверный JSON (должен быть 400) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w10", "name": "Broken JSON", "type": "CARDIO"'

echo -e "\n--- 11. ПРОВЕРКА: Неверная вместимость (должен быть 400) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w11","name":"Bad Workout","type":"CARDIO","maxCapacity":-10}'

echo -e "\n--- 12. ПРОВЕРКА: Обновление клиента (PUT) ---"
curl -i -X PUT http://localhost:8080/clients/c1 -H "Content-Type: application/json" -d '{"name":"Ivan Updated","subscriptionType":"PREMIUM"}'

echo -e "\n--- 13. ПРОВЕРКА: Удаление клиента (DELETE) ---"
curl -i -X DELETE http://localhost:8080/clients/c3

echo -e "\n--- 14. ПРОВЕРКА: Передача JSON null (должен быть 400) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d 'null'

echo -e "\n--- 15. ПРОВЕРКА: Подмена currentEnrolled при создании (должен создаться с 0) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w15","name":"Test","type":"CARDIO","maxCapacity":5,"currentEnrolled":-100,"date":"2026-12-01"}'

echo -e "\n--- 16. ПРОВЕРКА: Создание тренировки без даты (должен быть 400) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w16","name":"No Date","type":"CARDIO","maxCapacity":5}'

echo -e "\n--- 17. ПРОВЕРКА: Список всех клиентов GET /clients (должен быть 200) ---"
curl -i -X GET http://localhost:8080/clients
