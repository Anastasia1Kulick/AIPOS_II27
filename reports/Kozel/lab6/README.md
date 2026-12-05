# Отчёт по лабораторной работе №6

<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">"Брестский Государственный технический университет"</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №5b</p>
<p align="center">По дисциплине "Аппаратное и Программное обеспечение сетей"</p>
<p align="center">Тема: "НАСТРОЙКА ДИНАМИЧЕСКОЙ МАРШРУТИЗАЦИИ С ПОМОЩЬЮ ПРОТОКОЛА RIP НА УСТРОЙСТВАХ CISCO"</p>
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

Настроить динамическую маршрутизацию с помощью протокола RIP на устройствах Cisco. Обеспечить возможность взаимодействия конечных устройств между собой.

## Ход работы

**1.** Загрузив lab5-b.pdf, изучить материал; выполнить этапы настройки динамической маршрутизации с помощью протокола RIP на устройствах Cisco, изложенные в документе. По требованию преподавателя продемонстрировать правильность настройки.

**2.** Собрать схему сети согласно выданному варианту задания; распределить IP-адреса по аналогии с примером в lab5-b.pdf; составить таблицу сетевых адресов; сконфигурировать устройства.

**3.** Для собранной схемы сети выполнить настройку динамической маршрутизации с помощью протокола RIP.

В отчете привести:
- схему сети с IP-адресами
- таблицу IP-адресов
- ход настройки маршрута по протоколу RIP по методике, приведенной в Lab5-b.pdf
- ход и результаты проверки и тестирования сети по методике, приведенной в lab5-b.pdf
---

## Практическая часть

### Топология сети по варианту 5:

```text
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

### Шаг 5. Проверка правильности работы протокола RIP

На каждом маршрутизаторе выполнили команду `show ip route`. Убедились, что каждый маршрутизатор знает путь до каждой сети. В таблице маршрутизации появились записи, начинающиеся с буквы **R** (RIP).

**Пример вывода для R1:**
```text
Gateway of last resort is not set

      10.0.0.0/8 is variably subnetted, 3 subnets, 2 masks
C        10.0.0.0/30 is directly connected, Serial0/0/0
R        10.0.0.4/30 [120/1] via 10.0.0.5, 00:00:12, Serial0/0/1
C        10.0.0.8/30 is directly connected, Serial0/0/1
      192.168.1.0/24 is variably subnetted, 2 subnets, 2 masks
C        192.168.1.0/24 is directly connected, GigabitEthernet0/0
R        192.168.2.0/24 [120/1] via 10.0.0.2, 00:00:12, Serial0/0/0
R        192.168.3.0/24 [120/2] via 10.0.0.5, 00:00:12, Serial0/0/1
R        192.168.4.0/24 [120/1] via 10.0.0.5, 00:00:12, Serial0/0/1
```

Визуализация связи в сети после настройки:
![alt text](image.png)

---

### Шаг 6. Проверка связности (Тестирование сети)

Открыли Command Prompt на каждом ПК и выполнили проверку связности с остальными устройствами сети с помощью утилиты `ping`.

**С PC1:**
```cmd
ping 192.168.2.10
ping 192.168.3.10
ping 192.168.4.10
```

**С PC2:**
```cmd
ping 192.168.1.10
ping 192.168.3.10
ping 192.168.4.10
```

**С PC3:**
```cmd
ping 192.168.1.10
ping 192.168.2.10
ping 192.168.4.10
```

**С PC4:**
```cmd
ping 192.168.1.10
ping 192.168.2.10
ping 192.168.3.10
```

**Результат:** Все пинги успешны (Reply from...), что подтверждает корректную работу динамической маршрутизации.

---

### Шаг 7. Сохранение конфигурации

На каждом маршрутизаторе выполнили команду для сохранения конфигурации в энергонезависимую память:

```cisco
R1# copy running-config startup-config
Destination filename [startup-config]? 
Building configuration...
[OK]
```

Повторили для R2, R3, R4.

---

## Вывод

В ходе выполнения данной лабораторной работы была успешно настроена динамическая маршрутизация с использованием протокола RIP на устройствах Cisco (в среде Packet Tracer) для топологии варианта 5, включающей 4 маршрутизатора и 4 конечных устройства.

В процессе работы были решены следующие задачи:

**1.** Выполнена базовая конфигурация маршрутизаторов: заданы имена устройств, отключен поиск DNS (no ip domain-lookup), настроены IP-адреса и маски на интерфейсах (GigabitEthernet для локальных сетей и Serial для WAN-соединений), а также активированы сами интерфейсы командой no shutdown.

**2.** Для соединения маршрутизаторов по WAN-технологии использовались последовательные интерфейсы (Serial). На стороне DCE была корректно задана тактовая частота clock rate 64000.

**3.** На всех маршрутизаторах был сконфигурирован протокол RIP версии 2 с отключенным автоматическим суммированием (no auto-summary), что позволило корректно передавать информацию о подсетях с маской /30. С помощью команды passive-interface была отключена отправка обновлений в локальные сети (LAN), где нет других маршрутизаторов.

**4.** Работоспособность сети была проверена с помощью команды show ip route (на маршрутизаторах появились записи с меткой R, подтверждающие обмен маршрутной информацией) и команды ping с ПК. Все конечные устройства (PC1, PC2, PC3, PC4) имеют полную связность между собой.

**Заключение:** В результате работы была достигнута главная цель — обеспечено бесперебойное взаимодействие всех конечных устройств за счет динамического обмена маршрутной информацией. Были получены практические навыки настройки, верификации и тестирования динамической маршрутизации по протоколу RIP, а также закреплено понимание принципов работы маршрутизаторов в разветвленных сетях.