<div align="center">
Министерство образования Республики Беларусь<br>
Учреждение образования «Брестский государственный технический университет»<br>
Кафедра ИИТ
</div>

<br><br><br>

<div align="center">
<h2>Лабораторная работа №6</h2>
По дисциплине «АиПОС»<br>
Тема: «HАСТРОЙКА ДИНАМИЧЕСКОЙ МАРШРУТИЗАЦИИ С ПОМОЩЬЮ ПРОТОКОЛА RIP НА УСТРОЙСТВАХ CISCO»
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

## Настройка роутеров

```
enable
configure terminal

no ip route 10.0.23.0 255.255.255.0 10.0.12.2
no ip route 10.0.34.0 255.255.255.0 10.0.23.3
no ip route 10.0.34.0 255.255.255.0 10.0.13.3
no ip route 10.0.34.0 255.255.255.0 10.0.14.4
no ip route 192.168.1.0 255.255.255.0 10.0.12.2
no ip route 192.168.3.0 255.255.255.0 10.0.23.3
no ip route 192.168.3.0 255.255.255.0 10.0.14.4
no ip route 192.168.4.0 255.255.255.0 10.0.23.3
no ip route 192.168.4.0 255.255.255.0 10.0.13.3
no ip route 192.168.4.0 255.255.255.0 10.0.14.4

router rip
version 2
no auto-summary
network 192.168.2.0
network 10.0.0.0
end


enable
configure terminal

no ip route 10.0.12.0 255.255.255.0 10.0.14.1
no ip route 10.0.13.0 255.255.255.0 10.0.14.1
no ip route 192.168.1.0 255.255.255.0 10.0.14.1
no ip route 192.168.2.0 255.255.255.0 10.0.14.1

router rip
version 2
no auto-summary
network 192.168.3.0
network 10.0.0.0
end


enable
configure terminal

no ip route 10.0.13.0 255.255.255.0 10.0.12.1
no ip route 10.0.14.0 255.255.255.0 10.0.12.1
no ip route 10.0.34.0 255.255.255.0 10.0.23.3
no ip route 192.168.2.0 255.255.255.0 10.0.12.1
no ip route 192.168.3.0 255.255.255.0 10.0.12.1
no ip route 192.168.4.0 255.255.255.0 10.0.23.3

router rip
version 2
no auto-summary
network 192.168.1.0
network 10.0.0.0
end


enable
configure terminal

no ip route 10.0.12.0 255.255.255.0 10.0.23.2
no ip route 10.0.14.0 255.255.255.0 10.0.34.4
no ip route 192.168.1.0 255.255.255.0 10.0.23.2
no ip route 192.168.2.0 255.255.255.0 10.0.23.2
no ip route 192.168.3.0 255.255.255.0 10.0.34.4

router rip
version 2
no auto-summary
network 192.168.4.0
network 10.0.0.0
end

```


## Сохранение конфига

```
Router#copy running-config startup-config
Destination filename [startup-config]?
Building configuration...
[OK]
```

## Тесты

![ping](./ping.png)


```
router 0 
Router#show ip route
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
* - candidate default, U - per-user static route, o - ODR
P - periodic downloaded static route

Gateway of last resort is not set

10.0.0.0/8 is variably subnetted, 8 subnets, 2 masks
R 10.0.12.0/24 is directly connected, FastEthernet0/1
L 10.0.12.1/32 is directly connected, FastEthernet0/1
R 10.0.13.0/24 is directly connected, FastEthernet1/1
L 10.0.13.1/32 is directly connected, FastEthernet1/1
R 10.0.14.0/24 is directly connected, FastEthernet1/0
L 10.0.14.1/32 is directly connected, FastEthernet1/0
R 10.0.23.0/24 [120/1] via 10.0.12.2, 00:00:22, FastEthernet0/1
R 10.0.34.0/24 [120/2] via 10.0.12.2, 00:00:22, FastEthernet0/1
R 192.168.1.0/24 [120/1] via 10.0.12.2, 00:00:22, FastEthernet0/1
192.168.2.0/24 is variably subnetted, 2 subnets, 2 masks
R 192.168.2.0/24 is directly connected, FastEthernet0/0
L 192.168.2.1/32 is directly connected, FastEthernet0/0
R 192.168.3.0/24 [120/1] via 10.0.14.4, 00:00:02, FastEthernet1/0
R 192.168.4.0/24 [120/2] via 10.0.12.2, 00:00:22, FastEthernet0/1

router 1
Router#enable
Router#show ip route
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
* - candidate default, U - per-user static route, o - ODR
P - periodic downloaded static route

Gateway of last resort is not set

10.0.0.0/8 is variably subnetted, 6 subnets, 2 masks
R 10.0.12.0/24 [120/1] via 10.0.14.1, 00:00:13, FastEthernet0/1
R 10.0.13.0/24 [120/1] via 10.0.14.1, 00:00:13, FastEthernet0/1
R 10.0.14.0/24 is directly connected, FastEthernet0/1
L 10.0.14.4/32 is directly connected, FastEthernet0/1
S 10.0.23.0/24 [1/0] via 10.0.34.3
R 10.0.34.0/24 [120/3] via 10.0.14.1, 00:00:13, FastEthernet0/1
S 192.168.1.0/24 [1/0] via 10.0.34.3
R 192.168.2.0/24 [120/1] via 10.0.14.1, 00:00:13, FastEthernet0/1
192.168.3.0/24 is variably subnetted, 2 subnets, 2 masks
R 192.168.3.0/24 is directly connected, FastEthernet0/0
L 192.168.3.1/32 is directly connected, FastEthernet0/0
S 192.168.4.0/24 [1/0] via 10.0.34.3


router 2
Router#show ip route
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
* - candidate default, U - per-user static route, o - ODR
P - periodic downloaded static route

Gateway of last resort is not set

10.0.0.0/8 is variably subnetted, 7 subnets, 2 masks
R 10.0.12.0/24 is directly connected, FastEthernet0/1
L 10.0.12.2/32 is directly connected, FastEthernet0/1
R 10.0.13.0/24 [120/1] via 10.0.12.1, 00:00:08, FastEthernet0/1
R 10.0.14.0/24 [120/1] via 10.0.12.1, 00:00:08, FastEthernet0/1
R 10.0.23.0/24 is directly connected, FastEthernet1/0
L 10.0.23.2/32 is directly connected, FastEthernet1/0
R 10.0.34.0/24 [120/1] via 10.0.23.3, 00:00:14, FastEthernet1/0
192.168.1.0/24 is variably subnetted, 2 subnets, 2 masks
R 192.168.1.0/24 is directly connected, FastEthernet0/0
L 192.168.1.1/32 is directly connected, FastEthernet0/0
R 192.168.2.0/24 [120/1] via 10.0.12.1, 00:00:08, FastEthernet0/1
R 192.168.3.0/24 [120/2] via 10.0.12.1, 00:00:08, FastEthernet0/1
R 192.168.4.0/24 [120/1] via 10.0.23.3, 00:00:14, FastEthernet1/0

router 3
Router#show ip route
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
N1 - OSPF NSSA external type 1, N2 - OSPF NSSA external type 2
E1 - OSPF external type 1, E2 - OSPF external type 2, E - EGP
i - IS-IS, L1 - IS-IS level-1, L2 - IS-IS level-2, ia - IS-IS inter area
* - candidate default, U - per-user static route, o - ODR
P - periodic downloaded static route

Gateway of last resort is not set

10.0.0.0/8 is variably subnetted, 7 subnets, 2 masks
R 10.0.12.0/24 [120/1] via 10.0.23.2, 00:00:18, FastEthernet0/1
R 10.0.13.0/24 [120/2] via 10.0.23.2, 00:00:18, FastEthernet0/1
R 10.0.14.0/24 [120/2] via 10.0.23.2, 00:00:18, FastEthernet0/1
R 10.0.23.0/24 is directly connected, FastEthernet0/1
L 10.0.23.3/32 is directly connected, FastEthernet0/1
R 10.0.34.0/24 is directly connected, FastEthernet1/1
L 10.0.34.3/32 is directly connected, FastEthernet1/1
R 192.168.1.0/24 [120/1] via 10.0.23.2, 00:00:18, FastEthernet0/1
S 192.168.2.0/24 [1/0] via 10.0.13.1
R 192.168.3.0/24 [120/3] via 10.0.23.2, 00:00:18, FastEthernet0/1
192.168.4.0/24 is variably subnetted, 2 subnets, 2 masks
R 192.168.4.0/24 is directly connected, FastEthernet0/0
L 192.168.4.1/32 is directly connected, FastEthernet0/0
```


 
## Вывод: В ходе лабораторной работы я настроил динамический маршрутизатор.
