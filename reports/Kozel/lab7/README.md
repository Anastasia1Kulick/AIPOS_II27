# Отчёт по лабораторной работе №6а

<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">"Брестский Государственный технический университет"</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №7</p>
<p align="center">По дисциплине "Аппаратное и Программное обеспечение сетей"</p>
<p align="center">Тема: "НАСТРОЙКА МАРШРУТИЗАЦИИ ПО УМОЛЧАНИЮ НА УСТРОЙСТВАХ CISCO"</p>
<p align="center">Вариант: 5</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Козел Авенир Владимирович</p>
<p align="right">Проверил:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

---

## Цель

Настроить на устройстве R3 маршрут по умолчанию и распространить его по всей сети. С помощью команд show и утилиты ping удостовериться, что возможность взаимодействия конечных устройств обеспечена.

## Ход работы

**1.** Загрузив lab6-a.pdf, изучить материал; выполнить этапы настройки маршрутизации по умолчанию на устройствах Cisco, изложенные в документе. По требованию преподавателя продемонстрировать правильность настройки.

**2.** Собрать схему сети согласно выданному варианту задания; распределить IP-адреса по аналогии с сетью в lab6-a.pdf; составить таблицу сетевых адресов; сконфигурировать устройства.

**3.** Для собранной схемы сети выполнить настройку маршрута по умолчанию.

В отчете привести:
- схему сети с IP-адресами
- таблицу IP-адресов
- ход настройки маршрута по умолчанию по методике, приведенной в Lab6-a.pdf
- ход и результаты проверки и тестирования сети по методике, приведенной в lab6-a.pdf
---

## Практическая часть

### Топология сети по варианту 5:

```
PC1 --- R1 --- R2 --- PC2
         |
         R4 --- R3 --- PC3
         |
        PC4
```

Соединения:
- PC1 ↔ R1 (GigabitEthernet0/0)
- R1 ↔ R2 (Serial0/0/0)
- R2 ↔ PC2 (GigabitEthernet0/0)
- R1 ↔ R4 (Serial0/0/1)
- R4 ↔ PC4 (GigabitEthernet0/0)
- R4 ↔ R3 (Serial0/0/1)
- R3 ↔ PC3 (GigabitEthernet0/0)

### Таблица сетевых адресов

Для локальных сетей ПК используем сети /24 (маска 255.255.255.0), для соединений между маршрутизаторами — /30 (маска 255.255.255.252), чтобы не тратить адреса зря.

| Устройство | Интерфейс | IP-адрес | Маска подсети | Шлюз по умолчанию |
|------------|-----------|----------|---------------|-------------------|
| PC1 | N/A | 192.168.1.10 | 255.255.255.0 | 192.168.1.1 |
| R1 | GigabitEthernet0/0 (к PC1) | 192.168.1.1 | 255.255.255.0 | N/A |
| R1 | Serial0/0/0 (к R2) | 10.0.0.1 | 255.255.255.252 | N/A |
| R1 | Serial0/0/1 (к R4) | 10.0.0.5 | 255.255.255.252 | N/A |
| PC2 | N/A | 192.168.2.10 | 255.255.255.0 | 192.168.2.1 |
| R2 | GigabitEthernet0/0 (к PC2) | 192.168.2.1 | 255.255.255.0 | N/A |
| R2 | Serial0/0/0 (к R1) | 10.0.0.2 | 255.255.255.252 | N/A |
| PC3 | N/A | 192.168.3.10 | 255.255.255.0 | 192.168.3.1 |
| R3 | GigabitEthernet0/0 (к PC3) | 192.168.3.1 | 255.255.255.0 | N/A |
| R3 | Serial0/0/0 (к R4) | 10.0.0.10 | 255.255.255.252 | N/A |
| PC4 | N/A | 192.168.4.10 | 255.255.255.0 | 192.168.4.1 |
| R4 | GigabitEthernet0/0 (к PC4) | 192.168.4.1 | 255.255.255.0 | N/A |
| R4 | Serial0/0/0 (к R1) | 10.0.0.6 | 255.255.255.252 | N/A |
| R4 | Serial0/0/1 (к R3) | 10.0.0.9 | 255.255.255.252 | N/A |

---

### Шаг 1. Начальная конфигурация маршрутизаторов

#### Конфигурация R1:

```cisco
Router> enable
Router# configure terminal
Router(config)# no ip domain-lookup
Router(config)# hostname R1

R1(config)# interface GigabitEthernet0/0
R1(config-if)# ip address 192.168.1.1 255.255.255.0
R1(config-if)# no shutdown
R1(config-if)# exit

R1(config)# interface Serial0/0/0
R1(config-if)# ip address 10.0.0.1 255.255.255.252
R1(config-if)# clock rate 64000
R1(config-if)# no shutdown
R1(config-if)# exit

R1(config)# interface Serial0/0/1
R1(config-if)# ip address 10.0.0.5 255.255.255.252
R1(config-if)# clock rate 64000
R1(config-if)# no shutdown
R1(config-if)# exit

R1(config)# exit
R1#
```

#### Конфигурация R2:

```cisco
Router> enable
Router# configure terminal
Router(config)# no ip domain-lookup
Router(config)# hostname R2

R2(config)# interface GigabitEthernet0/0
R2(config-if)# ip address 192.168.2.1 255.255.255.0
R2(config-if)# no shutdown
R2(config-if)# exit

R2(config)# interface Serial0/0/0
R2(config-if)# ip address 10.0.0.2 255.255.255.252
R2(config-if)# no shutdown
R2(config-if)# exit

R2(config)# exit
R2#
```

#### Конфигурация R3:

```cisco
Router> enable
Router# configure terminal
Router(config)# no ip domain-lookup
Router(config)# hostname R3

R3(config)# interface GigabitEthernet0/0
R3(config-if)# ip address 192.168.3.1 255.255.255.0
R3(config-if)# no shutdown
R3(config-if)# exit

R3(config)# interface Serial0/0/0
R3(config-if)# ip address 10.0.0.10 255.255.255.252
R3(config-if)# no shutdown
R3(config-if)# exit

R3(config)# exit
R3#
```

#### Конфигурация R4:

```cisco
Router> enable
Router# configure terminal
Router(config)# no ip domain-lookup
Router(config)# hostname R4

R4(config)# interface GigabitEthernet0/0
R4(config-if)# ip address 192.168.4.1 255.255.255.0
R4(config-if)# no shutdown
R4(config-if)# exit

R4(config)# interface Serial0/0/0
R4(config-if)# ip address 10.0.0.6 255.255.255.252
R4(config-if)# no shutdown
R4(config-if)# exit

R4(config)# interface Serial0/0/1
R4(config-if)# ip address 10.0.0.9 255.255.255.252
R4(config-if)# clock rate 64000
R4(config-if)# no shutdown
R4(config-if)# exit

R4(config)# exit
R4#
```

---

### Шаг 2. Проверка начальной конфигурации

На каждом маршрутизаторе выполнили команды:

```cisco
R1# show ip interface brief
R1# show ip route
```

Убедились, что все интерфейсы находятся в состоянии **up/up** и в таблице маршрутизации присутствуют только сети с меткой **C** (connected).

---

### Шаг 3. Настройка конечных устройств (ПК)

Для каждого ПК настроили IP-адрес, маску подсети и шлюз по умолчанию:

**PC1:**
- IP Address: 192.168.1.10
- Subnet Mask: 255.255.255.0
- Default Gateway: 192.168.1.1

**PC2:**
- IP Address: 192.168.2.10
- Subnet Mask: 255.255.255.0
- Default Gateway: 192.168.2.1

**PC3:**
- IP Address: 192.168.3.10
- Subnet Mask: 255.255.255.0
- Default Gateway: 192.168.3.1

**PC4:**
- IP Address: 192.168.4.10
- Subnet Mask: 255.255.255.0
- Default Gateway: 192.168.4.1

---

### Шаг 4. Настройка протокола RIP

#### Настройка R1:

```cisco
R1# configure terminal
R1(config)# router rip
R1(config-router)# version 2
R1(config-router)# no auto-summary
R1(config-router)# network 192.168.1.0
R1(config-router)# network 10.0.0.0
R1(config-router)# passive-interface GigabitEthernet0/0
R1(config-router)# exit
R1(config)# exit
```

#### Настройка R2:

```cisco
R2# configure terminal
R2(config)# router rip
R2(config-router)# version 2
R2(config-router)# no auto-summary
R2(config-router)# network 192.168.2.0
R2(config-router)# network 10.0.0.0
R2(config-router)# passive-interface GigabitEthernet0/0
R2(config-router)# exit
R2(config)# exit
```

#### Настройка R3:

```cisco
R3# configure terminal
R3(config)# router rip
R3(config-router)# version 2
R3(config-router)# no auto-summary
R3(config-router)# network 192.168.3.0
R3(config-router)# network 10.0.0.0
R3(config-router)# passive-interface GigabitEthernet0/0
R3(config-router)# exit
R3(config)# exit
```

#### Настройка R4:

```cisco
R4# configure terminal
R4(config)# router rip
R4(config-router)# version 2
R4(config-router)# no auto-summary
R4(config-router)# network 192.168.4.0
R4(config-router)# network 10.0.0.0
R4(config-router)# passive-interface GigabitEthernet0/0
R4(config-router)# exit
R4(config)# exit
```

---

### Шаг 5. Проверка работы RIP

На каждом маршрутизаторе выполнили:

```cisco
R1# show ip route
R2# show ip route
R3# show ip route
R4# show ip route
```

Убедились, что все маршрутизаторы видят все сети с меткой **R** (RIP).

---

### Шаг 6. Конфигурация маршрута по умолчанию

#### 6.1. Настройка статического маршрута по умолчанию на R3:

```cisco
R3# configure terminal
R3(config)# ip route 0.0.0.0 0.0.0.0 GigabitEthernet0/0
R3(config)# exit
R3#
```

#### 6.2. Проверка маршрута по умолчанию:

```cisco
R3# show ip route
```

**Ожидаемый результат:**
```
Gateway of last resort is 0.0.0.0 to network 0.0.0.0

S*    0.0.0.0/0 is directly connected, GigabitEthernet0/0
```

---

### Шаг 7. Распространение информации о маршруте по умолчанию по сети

#### 7.1. Настройка R3 для распространения маршрута по умолчанию:

```cisco
R3# configure terminal
R3(config)# router rip
R3(config-router)# default-information originate
R3(config-router)# exit
R3(config)# exit
R3#
```

#### 7.2. Проверка на R1, R2 и R4:

После ожидания 30-60 секунд проверили таблицу маршрутизации:

```cisco
R1# show ip route
R2# show ip route
R4# show ip route
```

**Ожидаемый результат на R1:**
```
Gateway of last resort is 10.0.0.10 to network 0.0.0.0

R*    0.0.0.0/0 [120/1] via 10.0.0.10, 00:00:15, Serial0/0/0
```

Маршрут по умолчанию появился на R1, R2 и R4 с меткой **R\***.

---

### Шаг 8. Проверка правильности конфигурации

#### 8.1. Проверка связности с PC1:

Открыли Command Prompt на PC1 и выполнили:

```cmd
ping 192.168.2.10
ping 192.168.3.10
ping 192.168.4.10
```

**Результат:** Все пинги успешны (Reply from...).

#### 8.2. Проверка связности с PC2:

```cmd
ping 192.168.1.10
ping 192.168.3.10
ping 192.168.4.10
```

**Результат:** Все пинги успешны.

#### 8.3. Проверка связности с PC3:

```cmd
ping 192.168.1.10
ping 192.168.2.10
ping 192.168.4.10
```

**Результат:** Все пинги успешны.

#### 8.4. Проверка связности с PC4:

```cmd
ping 192.168.1.10
ping 192.168.2.10
ping 192.168.3.10
```

**Результат:** Все пинги успешны.

#### 8.5. Проверка через Web Browser:

Открыли PC1 → Desktop → Web Browser, ввели адрес `http://192.168.3.10` (IP-адрес PC3, который выступает в роли веб-сервера).

**Результат:** Страница загрузилась, конфигурация произведена правильно.

---

### Шаг 9. Сохранение конфигурации

На каждом маршрутизаторе выполнили:

```cisco
R1# copy running-config startup-config
Destination filename [startup-config]? 
Building configuration...
[OK]
```

Повторили для R2, R3, R4.

![alt text](image.png)

---

## Вывод

В ходе выполнения данной лабораторной работы была успешно настроена маршрутизация по умолчанию на устройствах Cisco (в среде Packet Tracer) для топологии варианта 5, включающей 4 маршрутизатора и 4 конечных устройства.

В процессе работы были решены следующие задачи:

**1.** Выполнена базовая конфигурация маршрутизаторов: заданы имена устройств, отключен поиск DNS (no ip domain-lookup), настроены IP-адреса и маски на интерфейсах (GigabitEthernet для локальных сетей и Serial для WAN-соединений), а также активированы сами интерфейсы командой no shutdown.

**2.** Для соединения маршрутизаторов по WAN-технологии использовались последовательные интерфейсы (Serial). На стороне DCE была корректно задана тактовая частота clock rate 64000.

**3.** На всех маршрутизаторах был сконфигурирован протокол RIP версии 2 с отключенным автоматическим суммированием (no auto-summary), что позволило корректно передавать информацию о подсетях с маской /30. С помощью команды passive-interface была отключена отправка обновлений в локальные сети (LAN).

**4.** На маршрутизаторе R3 настроен статический маршрут по умолчанию (ip route 0.0.0.0 0.0.0.0 GigabitEthernet0/0), который был распространён по всей сети с помощью команды default-information originate в режиме конфигурации RIP.

**5.** Работоспособность сети была проверена с помощью команд show ip route (на маршрутизаторах появились записи с метками R и R*) и команды ping с ПК. Все конечные устройства (PC1, PC2, PC3, PC4) имеют полную связность между собой.

**Заключение:** В результате работы была достигнута главная цель — настроен маршрут по умолчанию на R3 и распространён по всей сети через протокол RIP. Обеспечено бесперебойное взаимодействие всех конечных устройств. Были получены практические навыки настройки статических маршрутов по умолчанию, их распространения через динамические протоколы маршрутизации, а также закреплено понимание принципов работы маршрутизаторов в сетях с несколькими путями передачи данных.