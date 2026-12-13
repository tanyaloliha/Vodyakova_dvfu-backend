#!/usr/bin/env bash

echo "--- 0. Очистка старых тестовых данных в БД ---"
curl -s -X DELETE http://localhost:8080/enroll/c1/w1 > /dev/null
curl -s -X DELETE http://localhost:8080/enroll/c1/w2 > /dev/null
curl -s -X DELETE http://localhost:8080/enroll/c2/w2 > /dev/null
curl -s -X DELETE http://localhost:8080/clients/c1 > /dev/null
curl -s -X DELETE http://localhost:8080/clients/c2 > /dev/null
curl -s -X DELETE http://localhost:8080/workouts/w1 > /dev/null
curl -s -X DELETE http://localhost:8080/workouts/w2 > /dev/null

echo "--- 1. Создать тренировку ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w1","name":"Yoga","type":"CARDIO","maxCapacity":2,"date":"2027-02-10","coachName":"Elena"}'

echo -e "\n--- 2. Создать обычного клиента ---"
curl -i -X POST http://localhost:8080/clients -H "Content-Type: application/json" -d '{"id":"c1","name":"Ivan","subscriptionType":"STANDARD"}'

echo -e "\n--- 3. Создать премиум клиента ---"
curl -i -X POST http://localhost:8080/clients -H "Content-Type: application/json" -d '{"id":"c2","name":"Petr","subscriptionType":"PREMIUM"}'

echo -e "\n--- 4. Записать клиента на тренировку ---"
curl -i -X POST http://localhost:8080/enroll/c1/w1

echo -e "\n--- 5. Попытка записать того же клиента повторно (ОШИБКА 400) ---"
curl -i -X POST http://localhost:8080/enroll/c1/w1

echo -e "\n--- 6. Создать вторую тренировку (вместимость 1) ---"
curl -i -X POST http://localhost:8080/workouts -H "Content-Type: application/json" -d '{"id":"w2","name":"Boxing","type":"STRENGTH","maxCapacity":1,"date":"2027-02-11","coachName":"Maxim"}'

echo -e "\n--- 7. Записать премиум клиента на вторую тренировку (места закончатся) ---"
curl -i -X POST http://localhost:8080/enroll/c2/w2

echo -e "\n--- 8. Попытка перенести c1 на заполненную w2 (ОШИБКА 400 и откат транзакции) ---"
curl -i -X POST "http://localhost:8080/enroll/c1/transfer?from=w1&to=w2"

echo -e "\n--- 9. Проверка что c1 не потерял запись на w1 после отката ---"
curl -i -X GET http://localhost:8080/clients/c1

echo -e "\n--- 10. Список всех тренировок со списком записанных клиентов (GET /workouts) ---"
curl -i -X GET http://localhost:8080/workouts
