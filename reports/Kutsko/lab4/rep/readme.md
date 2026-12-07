<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №4</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “изучение пакета CISCO PACKETTRACER. начальная конфигурация маршрутизатора CISCO”</p>
<p align="center">Вариант: 11</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Куцко Р.Р..</p>
<p align="right">Проверила:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>



# Ход работы


В рабочей области Packet Tracer были добавлены два коммутатора Switch-PT (Switch0, Switch1) и четыре персональных компьютера (PC0–PC3). Устройства соединены кабелями типа Copper Straight-Through / Copper Cross-Over согласно схеме.

![alt text](topologya.png)


Настройка выполнялась через вкладку Desktop → IP Configuration


Вывод команды ipconfig с одного ПК(первого):

![alt text](PC0_config.png)

С компьютера PC3 была выполнена проверка связи с PC0 командой ping 192.168.1.2

![alt text](ping.png)

## Работа с CLI коммутатора

![alt text](CLI.png)

## Задание для самостоятельной работы

Топология по рисунку 1.7 (Вариант 11).

![alt text](secondTopology.png)


Проверка работоспособности сети с использованием ping:

![alt text](ping2.png)

Была собрана топология с двумя маршрутизаторами (Router0 и Router1), двумя коммутаторами и двумя ПК (PC7, PC8) для демонстрации маршрутизации.

![alt text](Router0.png)

Настройка маршрутизатора Router1 через интерфейс командной строки (CLI):

![alt text](Router1.png)

Проверка связи между PC7 и PC8 (разные подсети) с помощью команды ping:

![alt text](ping3.png)

# Вывод

В ходе лабораторной работы были изучены основные возможности эмулятора Cisco Packet Tracer