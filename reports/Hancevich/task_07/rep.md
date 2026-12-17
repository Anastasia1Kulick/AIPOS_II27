<div align="center">
Министерство образования Республики Беларусь<br>
Учреждение образования «Брестский государственный технический университет»<br>
Кафедра ИИТ
</div>

<br><br><br>

<div align="center">
<h2>Лабораторная работа №7</h2>
По дисциплине «АиПОС»<br>
Тема: «HAСТРОЙКА МАРШРУТИЗАЦИИ ПО УМОЛЧАНИЮ НА УСТРОЙСТВАХ CISCO»
</div>

<br><br><br><br><br>

<div align="right">
<h3>Выполнил:</h3>
Студент 3 курса<br>
Группы ИИ-27/24<br>
Ханцевич Г.С.<br>
<br>
<h3>Проверил:</h3>
Кулик А.Д.
</div>

<br><br><br>

<div align="center">
Брест 2026
</div>



### Вариант 12

### Цель работы: 
Изучить статический маршрутизатор.


## Ход работы 
   
## Таблица

|Устройство|IP-адрес|Маска подсети|
|----------|--------|-------------|
|PC0|192.168.2.10|255.255.255.0|
|PC1|192.168.3.10|255.255.255.0|
|PC2|192.168.4.10|255.255.255.0|
|PC3|192.168.1.10|255.255.255.0|
|R0|192.168.2.1|255.255.255.0|
|R1|192.168.3.1|255.255.255.0|
|R2|192.168.1.1|255.255.255.0|
|R3|192.168.4.1|255.255.255.0|


## Топология совпадает с лабораторной 5.

## Настройка маршрута по умолчанию 

```
Router>enable 
Router#configure terminal 
Enter configuration commands, one per line.  End with CNTL/Z.
Router(config)#ip route 0.0.0.0 0.0.0.0 FastEthernet 0/0 
%Default route without gateway, if not a point-to-point interface, may impact performance
Router(config)#end 
Router#
%SYS-5-CONFIG_I: Configured from console by console

Router#show ip route 
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
       D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
       N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
       E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
       i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
       * - candidate default, U - per-user static route, o - ODR
       P - periodic downloaded static route

Gateway of last resort is 0.0.0.0 to network 0.0.0.0

     10.0.0.0/8 is variably subnetted, 7 subnets, 2 masks
R       10.0.12.0/24 [120/1] via 10.0.23.2, 00:00:10, FastEthernet0/1
R       10.0.13.0/24 [120/2] via 10.0.23.2, 00:00:10, FastEthernet0/1
R       10.0.14.0/24 [120/2] via 10.0.23.2, 00:00:10, FastEthernet0/1
R       10.0.23.0/24 is directly connected, FastEthernet0/1
L       10.0.23.3/32 is directly connected, FastEthernet0/1
R       10.0.34.0/24 is directly connected, FastEthernet1/1
L       10.0.34.3/32 is directly connected, FastEthernet1/1
R    192.168.1.0/24 [120/1] via 10.0.23.2, 00:00:10, FastEthernet0/1
S    192.168.2.0/24 [1/0] via 10.0.13.1
R    192.168.3.0/24 [120/3] via 10.0.23.2, 00:00:10, FastEthernet0/1
     192.168.4.0/24 is variably subnetted, 2 subnets, 2 masks
R       192.168.4.0/24 is directly connected, FastEthernet0/0
L       192.168.4.1/32 is directly connected, FastEthernet0/0
S*   0.0.0.0/0 is directly connected, FastEthernet0/0

```


## Распространение маршрута по умолчанию с помощью RIP 

```
Router#configure terminal 
Enter configuration commands, one per line.  End with CNTL/Z.
Router(config)#router rip 
Router(config-router)#default-information originate 

```


## Результат распространения на роутере 0
```
Router>enable 
Router#show ip route 
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
       D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
       N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
       E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
       i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
       * - candidate default, U - per-user static route, o - ODR
       P - periodic downloaded static route

Gateway of last resort is 10.0.12.2 to network 0.0.0.0

     10.0.0.0/8 is variably subnetted, 8 subnets, 2 masks
C       10.0.12.0/24 is directly connected, FastEthernet0/1
L       10.0.12.1/32 is directly connected, FastEthernet0/1
C       10.0.13.0/24 is directly connected, FastEthernet1/1
L       10.0.13.1/32 is directly connected, FastEthernet1/1
C       10.0.14.0/24 is directly connected, FastEthernet1/0
L       10.0.14.1/32 is directly connected, FastEthernet1/0
R       10.0.23.0/24 [120/1] via 10.0.12.2, 00:00:03, FastEthernet0/1
R       10.0.34.0/24 [120/2] via 10.0.12.2, 00:00:03, FastEthernet0/1
R    192.168.1.0/24 [120/1] via 10.0.12.2, 00:00:03, FastEthernet0/1
     192.168.2.0/24 is variably subnetted, 2 subnets, 2 masks
C       192.168.2.0/24 is directly connected, FastEthernet0/0
L       192.168.2.1/32 is directly connected, FastEthernet0/0
R    192.168.3.0/24 [120/1] via 10.0.14.4, 00:00:01, FastEthernet1/0
R    192.168.4.0/24 [120/2] via 10.0.12.2, 00:00:03, FastEthernet0/1
R*   0.0.0.0/0 [120/2] via 10.0.12.2, 00:00:03, FastEthernet0/1
```

## Сохранение конфига

```
Router#copy running-config startup-config
Destination filename [startup-config]?
Building configuration...
[OK]
```


 
## Вывод: В ходе лабораторной работы я настроил маршрут по умолчанию.
