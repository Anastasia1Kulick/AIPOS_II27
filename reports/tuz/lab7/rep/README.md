<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №7</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Маршрут по умолчанию на устройствах Cisco”</p>
<p align="center">Вариант: 11</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Туз Г.С.</p>
<p align="right">Проверил:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

---

# Лабораторная работа №7

## Вариант 11

Цепочка варианта 2, как в лабах 5 и 6. Вместо P4 стоит веб-сервер. Его LAN вынесена в `172.16.11.0/24`: команда `network 11.0.0.0` эту сеть не захватывает, и соседи узнают про сервер только через default.

```text
P1 —— R1 —— R2 —— R3 —— R4 —— Web
              |         |
              P2       P2b
```

R1–R3: обычный RIP, `network 11.0.0.0`, version 2, `no auto-summary`.

Только R4:

```text
interface GigabitEthernet0/0
 ip address 172.16.11.1 255.255.255.0
 no shutdown
ip route 0.0.0.0 0.0.0.0 GigabitEthernet0/0
router rip
 version 2
 no auto-summary
 network 11.0.0.0
 default-information originate
```

`network 11.0.0.0` включает RIP на Serial (`11.11.34.2`) и не включает Gi0/0 (`172.16.11.1`). Серверная сеть наружу не уходит.

На R1 после обновления:

```text
R1#show ip route
Gateway of last resort is 11.11.12.2 to network 0.0.0.0
C    11.11.1.0/24 is directly connected, GigabitEthernet0/0
C    11.11.12.0/24 is directly connected, Serial0/0/0
R    11.11.2.0/24 [120/1] via 11.11.12.2
R    11.11.3.0/24 [120/2] via 11.11.12.2
R    11.11.23.0/24 [120/1] via 11.11.12.2
R    11.11.34.0/24 [120/2] via 11.11.12.2
R*   0.0.0.0/0 [120/3] via 11.11.12.2
```

Метрика 3 — столько роутеров до R4. Строки `172.16.11.0` нет. Звёздочка у `R*` значит, что это и есть gateway of last resort.

С P1:

```text
ping 172.16.11.10
```

Ответы есть. В Web Browser адрес `http://172.16.11.10` открывает страницу сервера: TCP доходит по тому же default route.

## Вывод

Конкретные сети по-прежнему раздаёт RIP. Сеть сервера из объявлений убрана, вместо неё R3 (в практике) и R4 (в варианте 11) отдают `0.0.0.0/0`. На внутренних роутерах это запись `R*` и строка Gateway of last resort. Ping и браузер до сервера проходят, хотя самой серверной сети в их таблицах нет.
