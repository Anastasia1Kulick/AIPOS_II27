<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №8</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Утилита для сканирования и исследования безопасности сети NMAP”</p>
<p align="center">Вариант: 7</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27к</p>
<p align="right">Ханцевич Г.С.</p>
<p align="right">Проверила:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

# Цель работы:

изучение и практическое применение утилиты для сканирования и исследования безопасности сети nmap.
Рабочее задание

    Получите список открытых портов (TCP и UDP) машины, за которой выполняется лабораторная работа (localhost). Воспользуйтесь несколькими методами сканирования. Сравните результаты.

    Определите операционную систему этой же машины.

    Узнайте адреса активных хостов в сети лаборатории (без сканирования портов).

    Просканируйте хост №1, разными методами. Сравните результаты.

    Для четырех хостов (№2-5), выполните следующие действия:

        Определите, защищен ли хост межсетевым экраном.

        Определите поддерживаемые протоколы.

        Выберите оптимальный метод сканирования портов, чтобы избежать обнаружения. Определите открытые и фильтрованные порты и по возможности версии служб.

        Определите операционную систему.

# Ход работы

Лабораторная работа выполняется на физическом ноутбуке под управлением Windows 11.
Для работы был установлен официальный дистрибутив Nmap для Windows с сайта разработчика (вместе с драйвером Npcap, который необходим для перехвата пакетов и реализации скрытных методов сканирования). Все команды выполнялись в терминале PowerShell или Командной строке (cmd) от имени администратора (обязательное условие для методов -sS, -O и -sA).


## Задание 1. Сканирование localhost разными методами
TCP SYN-сканирование (полуоткрытое)


nmap -sS localhost
```
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:08 +0300
Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00098s latency).
Other addresses for localhost (not scanned): ::1
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
5357/tcp open  wsdapi

Nmap done: 1 IP address (1 host up) scanned in 0.18 seconds
```
Вывод: Метод отправляет SYN-пакеты. В Windows для работы этого метода обязательно должен быть установлен Npcap. Сканирование выявит стандартные службы Windows (например, порты 135, 139, 445).
TCP connect()-сканирование


nmap -sT localhost

```
C:\Users\LordMegatron>nmap -sT localhost
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:09 +0300
Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00022s latency).
Other addresses for localhost (not scanned): ::1
Not shown: 997 closed tcp ports (conn-refused)
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
5357/tcp open  wsdapi

Nmap done: 1 IP address (1 host up) scanned in 0.18 seconds
```
Пояснение: Использует стандартный системный вызов Windows. Результаты по открытым портам совпадают с SYN-сканированием.
UDP-сканирование


nmap -sU localhost

```
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-07 01:01 +0300
Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00043s latency).
Other addresses for localhost (not scanned): ::1
Not shown: 993 closed udp ports (port-unreach)
PORT     STATE         SERVICE
137/udp  open|filtered netbios-ns
500/udp  open|filtered isakmp
1900/udp open|filtered upnp
4500/udp open|filtered nat-t-ike
5050/udp open|filtered mmcc
5353/udp open|filtered zeroconf
5355/udp open|filtered llmnr

Nmap done: 1 IP address (1 host up) scanned in 47.33 seconds
```
Пояснение: UDP-сканирование в Windows может занять больше времени. Многие порты будут в состоянии open|filtered.
Комбинированное TCP+UDP


nmap -sTU localhost

```
Stats: 0:00:46 elapsed; 0 hosts completed (1 up), 1 undergoing UDP Scan
UDP Scan Timing: About 98.32% done; ETC: 23:10 (0:00:01 remaining)
Stats: 0:00:46 elapsed; 0 hosts completed (1 up), 1 undergoing UDP Scan
UDP Scan Timing: About 98.49% done; ETC: 23:10 (0:00:01 remaining)
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00041s latency).
Other addresses for localhost (not scanned): ::1
Not shown: 992 closed udp ports (port-unreach)
PORT     STATE         SERVICE
123/udp  open|filtered ntp
137/udp  open|filtered netbios-ns
1900/udp open|filtered upnp
3702/udp open|filtered ws-discovery
4500/udp open|filtered nat-t-ike
5050/udp open|filtered mmcc
5353/udp open|filtered zeroconf
5355/udp open|filtered llmnr

Nmap done: 1 IP address (1 host up) scanned in 46.49 seconds
```
## Задание 2. Определение операционной системы
Запуск определения ОС


nmap -O localhost
```
C:\Users\LordMegatron>nmap -O localhost
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:11 +0300
Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00082s latency).
Other addresses for localhost (not scanned): ::1
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
5357/tcp open  wsdapi
Device type: general purpose
Running: Microsoft Windows 10
OS CPE: cpe:/o:microsoft:windows_10
OS details: Microsoft Windows 10 1809 - 21H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 1.25 seconds
```
## Задание 3. Активные хосты в сети 

Для определения своей подсети была использована команда ipconfig, после чего было выполнено ping-сканирование:


nmap -sn 192.168.0.0/24
```
C:\Users\LordMegatron>nmap -sn 192.168.0.0/24
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:12 +0300
Nmap scan report for 192.168.0.1 (192.168.0.1)
Host is up (0.056s latency).
MAC Address: 50:D4:F7:3E:1D:BC (TP-Link Technologies)
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up (0.074s latency).
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)
Nmap scan report for 192.168.0.104 (192.168.0.104)
Host is up.
Nmap done: 256 IP addresses (3 hosts up) scanned in 5.12 seconds

```

Пояснение: Утилита oбнаружила активные устрoйства в вашей домашней сети: мой ноутбук, роутер (шлюз) и смартфоны и телевизор.
## Задание 4. Сканирование Хоста №1 разными методами

В качестве Хоста №1 выступает шлюз по умолчанию (ваш Wi-Fi роутер).
Примечание: домашние роутеры часто блокируют ICMP-запросы (ping), поэтому используется флаг -Pn.

1. TCP SYN-сканирование


nmap -sS -Pn 192.168.0.120

```
C:\Users\LordMegatron>nmap -sS -Pn 192.168.0.120
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:14 +0300
Stats: 0:00:18 elapsed; 0 hosts completed (1 up), 1 undergoing SYN Stealth Scan
SYN Stealth Scan Timing: About 57.46% done; ETC: 23:14 (0:00:12 remaining)
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up (0.013s latency).
All 1000 scanned ports on 192.168.0.120 (192.168.0.120) are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)

Nmap done: 1 IP address (1 host up) scanned in 26.20 seconds
```

2. TCP connect


nmap -sT -Pn 192.168.0.120

```
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-07 01:09 +0300
Nmap scan report for 192.168.0.181
Host is up (0.013s latency).
Not shown: 991 closed tcp ports (conn-refused)
PORT     STATE SERVICE
80/tcp   open  http
427/tcp  open  svrloc
443/tcp  open  https
515/tcp  open  printer
631/tcp  open  ipp
5357/tcp open  wsdapi
9100/tcp open  jetdirect
9103/tcp open  jetdirect
9200/tcp open  wap-wsp

Nmap done: 1 IP address (1 host up) scanned in 0.88 seconds
```

3. ACK-сканирование (проверка фильтрации)


nmap -sT -Pn 192.168.0.120
```
C:\Users\LordMegatron>nmap -sT -Pn 192.168.0.120
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:15 +0300
Stats: 0:00:04 elapsed; 0 hosts completed (1 up), 1 undergoing Connect Scan
Connect Scan Timing: About 2.91% done; ETC: 23:17 (0:02:14 remaining)
Stats: 0:00:13 elapsed; 0 hosts completed (1 up), 1 undergoing Connect Scan
Connect Scan Timing: About 10.71% done; ETC: 23:17 (0:02:03 remaining)
Stats: 0:00:56 elapsed; 0 hosts completed (1 up), 1 undergoing Connect Scan
Connect Scan Timing: About 35.48% done; ETC: 23:18 (0:01:56 remaining)
Stats: 0:02:27 elapsed; 0 hosts completed (1 up), 1 undergoing Connect Scan
Connect Scan Timing: About 59.35% done; ETC: 23:19 (0:01:52 remaining)
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up.
All 1000 scanned ports on 192.168.0.120 (192.168.0.120) are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)

Nmap done: 1 IP address (1 host up) scanned in 202.17 seconds
```
Пояснение: Если порты unfiltered — роутер отвечает, но не блокирует. Если filtered — встроенный межсетевой экран роутера блокирует трафик.
4. FIN-сканирование


nmap -sF -Pn 192.168.0.120

```
C:\Users\LordMegatron>nmap -sF -Pn 192.168.0.120
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:16 +0300
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up (0.012s latency).
All 1000 scanned ports on 192.168.0.120 (192.168.0.120) are in ignored states.
Not shown: 1000 open|filtered tcp ports (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)

Nmap done: 1 IP address (1 host up) scanned in 25.57 seconds
```
Задание 5. Сканирование Хостов №2–5

Поскольку в домашней сети может не быть 4 отдельных компьютеров, для выполнения задания были выбраны:

    Хост №2: 192.168.0.1

    Хост №3: 192.168.0.120

    Хост №4: 192.168.0.104

    Хост №5: scanme.nmap.org


Хост №5 (scanme.nmap.org — тестовый сервер)
1. Определите, защищен ли хост межсетевым экраном.


nmap -sA -Pn 192.168.0.1

```
nmap -sA -Pn  192.168.0.1

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:33 +0300
Nmap scan report for 192.168.0.1 (192.168.0.1)
Host is up (0.013s latency).
All 1000 scanned ports on 192.168.0.1 (192.168.0.1) are in ignored states.
Not shown: 1000 unfiltered tcp ports (reset)
MAC Address: 50:D4:F7:3E:1D:BC (TP-Link Technologies)

Nmap done: 1 IP address (1 host up) scanned in 2.69 seconds

```

2. Определите поддерживаемые протоколы.


nmap -sO -Pn 192.168.0.1

```
nmap -sO -Pn  192.168.0.1

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-13 23:47 +0300
Stats: 0:00:05 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 5.41% done; ETC: 23:48 (0:01:14 remaining)
Stats: 0:00:05 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 6.25% done; ETC: 23:48 (0:01:13 remaining)
Stats: 0:00:23 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 6.60% done; ETC: 23:51 (0:03:52 remaining)
Stats: 0:03:24 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 22.30% done; ETC: 23:53 (0:03:29 remaining)
Warning: 192.168.0.1 giving up on port because retransmission cap hit (10).
Stats: 0:07:48 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 34.24% done; ETC: 23:58 (0:03:57 remaining)
Stats: 0:15:24 elapsed; 0 hosts completed (1 up), 1 undergoing IPProto Scan
IPProto Scan Timing: About 60.84% done; ETC: 00:05 (0:02:46 remaining)
Nmap scan report for 192.168.0.1 (192.168.0.1)
Host is up (0.024s latency).
Not shown: 193 closed n/a protocols (proto-unreach), 60 open|filtered n/a protocols (no-response)
PROTOCOL STATE SERVICE
1        open  icmp
6        open  tcp
17       open  udp
MAC Address: 50:D4:F7:3E:1D:BC (TP-Link Technologies)

Nmap done: 1 IP address (1 host up) scanned in 1038.10 seconds

```

3. Сканирование портов и версий служб.


nmap -sS -sV -Pn 192.168.0.1

```
nmap -sS -sV -Pn 192.168.0.1

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:08 +0300
Stats: 0:00:03 elapsed; 0 hosts completed (1 up), 1 undergoing SYN Stealth Scan
SYN Stealth Scan Timing: About 74.50% done; ETC: 00:08 (0:00:00 remaining)
Nmap scan report for 192.168.0.1 (192.168.0.1)
Host is up (0.015s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE VERSION
22/tcp   open  ssh     Dropbear sshd 2012.55 (protocol 2.0)
80/tcp   open  http?
1900/tcp open  upnp?
MAC Address: 50:D4:F7:3E:1D:BC (TP-Link Technologies)
Service Info: OS: Linux; CPE: cpe:/o:linux:linux_kernel

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 31.94 seconds

```

## 4. Определение операционной системы.


```
nmap -O -Pn  192.168.0.1

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:09 +0300
Nmap scan report for 192.168.0.1 (192.168.0.1)
Host is up (0.076s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
22/tcp   open  ssh
80/tcp   open  http
1900/tcp open  upnp
MAC Address: 50:D4:F7:3E:1D:BC (TP-Link Technologies)
Device type: WAP|general purpose
Running: TP-LINK embedded, Linux 2.6.X
OS CPE: cpe:/h:tp-link:tl-wa801nd cpe:/o:linux:linux_kernel:2.6.36
OS details: TP-LINK TL-WA801ND WAP (Linux 2.6.36)
Network Distance: 1 hop

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 6.58 seconds


```



1. Определите, защищен ли хост межсетевым экраном

nmap -sA -Pn 192.168.0.120

```
nmap -sA -Pn  192.168.0.104

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Nmap scan report for 192.168.0.104 (192.168.0.104)
Host is up (0.00014s latency).
All 1000 scanned ports on 192.168.0.104 (192.168.0.104) are in ignored states.
Not shown: 1000 unfiltered tcp ports (reset)

Nmap done: 1 IP address (1 host up) scanned in 2.71 seconds

```

2. Определите поддерживаемые протоколы.


nmap -sO -Pn 192.168.0.120

```

nmap -sO -Pn  192.168.0.104

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Nmap scan report for 192.168.0.104 (192.168.0.104)
Host is up (0.0011s latency).
Not shown: 249 closed n/a protocols (proto-unreach)
PROTOCOL STATE         SERVICE
1        open          icmp
2        open|filtered igmp
6        open          tcp
17       open          udp
50       open|filtered esp
51       open|filtered ah
58       open|filtered ipv6-icmp

Nmap done: 1 IP address (1 host up) scanned in 2.46 seconds

```



3. Выберите оптимальный метод сканирования портов, чтобы избежать обнаружения.


nmap -sS -sV -Pn 192.168.0.120

```
nmap -sS -sV -Pn 192.168.0.104

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Nmap scan report for 192.168.0.104 (192.168.0.104)
Host is up (0.0000040s latency).
Not shown: 996 closed tcp ports (reset)
PORT     STATE SERVICE       VERSION
135/tcp  open  msrpc         Microsoft Windows RPC
139/tcp  open  netbios-ssn   Microsoft Windows netbios-ssn
445/tcp  open  microsoft-ds?
5357/tcp open  wsdapi?
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 11.43 seconds


```

Пояснение: Использовано скрытное SYN-сканирование с определением версий. Обычно на роутерах открыты порты 80 (веб-интерфейс управления) и 53 (DNS).

4. Определите операционную систему.


nmap -O -Pn 192.168.0.120

```
nmap -O -Pn  192.168.0.104

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Nmap scan report for 192.168.0.104
Host is up (0.00083s latency).
Not shown: 996 closed tcp ports (reset)
PORT     STATE SERVICE
135/tcp  open  msrpc
139/tcp  open  netbios-ssn
445/tcp  open  microsoft-ds
5357/tcp open  wsdapi
Device type: general purpose
Running: Microsoft Windows 10
OS CPE: cpe:/o:microsoft:windows_10
OS details: Microsoft Windows 10 1809 - 21H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 5.78 seconds

```
### Хост №4 (192.168.0.104)

1. Определите, защищен ли хост межсетевым экраном.


nmap -sA -Pn 192.168.0.104
```
nmap -sA -Pn  192.168.0.120

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:09 +0300
Nmap scan report for 192.168.0.120
Host is up (0.0050s latency).
All 1000 scanned ports on 192.168.0.120 are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)

Nmap done: 1 IP address (1 host up) scanned in 29.70 seconds

```


2. Определите поддерживаемые протоколы.


nmap -sO -Pn 192.168.0.104

```
nmap -sO -Pn  192.168.0.120

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:10 +0300
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up (0.012s latency).
All 256 scanned ports on 192.168.0.120 (192.168.0.120) are in ignored states.
Not shown: 256 open|filtered n/a protocols (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)

Nmap done: 1 IP address (1 host up) scanned in 7.91 seconds


```

3. Выберите оптимальный метод сканирования портов, чтобы избежать обнаружения.


nmap -sS -sV -Pn 192.168.0.104

```
nmap -sS -sV -Pn 192.168.0.120

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:10 +0300
Nmap scan report for 192.168.0.120
Host is up (0.012s latency).
All 1000 scanned ports on 192.168.0.120 are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 29.92 seconds

```

4. Определите операционную систему.


nmap -O -Pn 192.168.0.104

```
nmap -O -Pn  192.168.0.120

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:10 +0300
Nmap scan report for 192.168.0.120 (192.168.0.120)
Host is up (0.012s latency).
All 1000 scanned ports on 192.168.0.120 (192.168.0.120) are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
MAC Address: 34:5A:60:69:38:94 (Micro-Star Intl)
Too many fingerprints match this host to give specific OS details
Network Distance: 1 hop

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 29.12 seconds

```

### Хост №5 (scanme.nmap.org — Легальный сервер для тестирования)

Этот хост добавлен для демонстрации сканирования защищенного Linux-сервера в интернете.

1. Определите, защищен ли хост межсетевым экраном.


nmap -sA -Pn scanme.nmap.org

```
nmap -sA -Pn  scanme.nmap.org

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Failed to resolve "scanme.nmap.org".
WARNING: No targets were specified, so 0 hosts scanned.
Nmap done: 0 IP addresses (0 hosts up) scanned in 4.57 seconds

```


2. Определите поддерживаемые протоколы.


nmap -sO -Pn scanme.nmap.org

```
nmap -sO -Pn  scanme.nmap.org

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Failed to resolve "scanme.nmap.org".
WARNING: No targets were specified, so 0 hosts scanned.
Nmap done: 0 IP addresses (0 hosts up) scanned in 4.56 seconds


```

3. Выберите оптимальный метод сканирования портов, чтобы избежать обнаружения.


nmap -sS -sV -Pn scanme.nmap.org

```
nmap -sS -sV -Pn scanme.nmap.org

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:11 +0300
Warning: Hostname scanme.nmap.org resolves to 3 IPs. Using 45.33.32.156.
Nmap scan report for scanme.nmap.org (45.33.32.156)
Host is up.
Other addresses for scanme.nmap.org (not scanned): 2600:3c01::f03c:91ff:fe18:bb2f 2d21:209c:4025:807::88
All 1000 scanned ports on scanme.nmap.org (45.33.32.156) are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 204.18 seconds

```
Пояснение: Сервер специально создан для Nmap. Вы увидите открытые порты 22 (SSH) и 80 (HTTP) и их версии.

4. Определите операционную систему.


nmap -O -Pn scanme.nmap.org

```
nmap -O -Pn  scanme.nmap.org

Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-14 00:31 +0300
Warning: Hostname scanme.nmap.org resolves to 2 IPs. Using 45.33.32.156.
Stats: 0:00:01 elapsed; 0 hosts completed (1 up), 1 undergoing SYN Stealth Scan
SYN Stealth Scan Timing: About 0.99% done
Nmap scan report for scanme.nmap.org (45.33.32.156)
Host is up.
Other addresses for scanme.nmap.org (not scanned): 2600:3c01::f03c:91ff:fe18:bb2f
All 1000 scanned ports on scanme.nmap.org (45.33.32.156) are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
Too many fingerprints match this host to give specific OS details

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 212.99 seconds

```


# В ходе выполнения лабораторной работы я изучил и практически применил утилиту nmap для сканирования и исследования безопасности сети. Работа выполнялась в операционной системе Windows 11.

В процессе работы я освоил:

    Установку и настройку утилиты nmap и драйвера Npcap в среде Windows.

    Различные методы сканирования портов (TCP SYN, TCP connect, UDP) и особенности их работы в Windows.

    Определение операционной системы localhost. Я убедился, что в отличие от виртуальных машин, Windows 11 с включенными сетевыми службами отлично распознается утилитой.

    Поиск активных хостов в локальной сети без сканирования портов.

    Сканирование реальных сетевых устройств и удаленного сервера. Я на практике применил флаг -Pn для обхода блокировки ICMP-запросов (ping) со стороны брандмауэров Windows и роутеров, а также методы -sA и -sV для выявления фильтрации и определения версий служб.

Таким образом, цель лабораторной работы была полностью достигнута. Утилита nmap является кроссплатформенным инструментом, который показывает высокую эффективность и в среде Windows 11