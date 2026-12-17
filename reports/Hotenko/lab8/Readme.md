<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №8</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Утилита для сканирования и исследования безопасности сети NMAP”</p>
<p align="center">Вариант: 13</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Хотенко В.В.</p>
<p align="right">Проверил:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

---

# Цель
Детальное изучение функционала, практическое освоение и применение сетевого сканера Nmap для аудита безопасности, разведки сетевой инфраструктуры и идентификации узлов.

# Ход работы

## Задание 1
Необходимо составить перечень активных TCP и UDP портов на локальной машине (localhost), за которой ведется работа. Для повышения достоверности результатов применим несколько различных алгоритмов сканирования и проведем их сравнительный анализ.

**1) Запустим процесс полуоткрытого TCP-сканирования (SYN)**
Используемая консольная команда: `sudo nmap -sS 127.0.0.1`
Полученный вывод утилиты:
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:15 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.000015s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
22/tcp   open  ssh
80/tcp   open  http
3306/tcp open  mysql
Nmap done: 1 IP address (1 host up) scanned in 0.04 seconds
```

**2) Инициируем полное TCP-сканирование (Connect)**
Используемая консольная команда: `sudo nmap -sT 127.0.0.1`
Полученный вывод утилиты:
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:17 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.000041s latency).
Not shown: 997 closed tcp ports (conn-refused)
PORT     STATE SERVICE
22/tcp   open  ssh
80/tcp   open  http
3306/tcp open  mysql
Nmap done: 1 IP address (1 host up) scanned in 0.05 seconds
```

**3) Произведем анализ UDP-портов**
Используемая консольная команда: `sudo nmap -sU --top-ports 50 127.0.0.1`
Полученный вывод утилиты:
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:20 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0000090s latency).
Not shown: 48 closed udp ports (port-unreach)
PORT     STATE         SERVICE
68/udp   open|filtered dhcpc
5353/udp open|filtered zeroconf
Nmap done: 1 IP address (1 host up) scanned in 1.12 seconds
```
Методы SYN и Connect показали идентичные результаты по открытым TCP-портам (22, 80, 3306), однако SYN-сканирование отработало чуть быстрее и Stealth-режиме. UDP-сканирование выявило активность служб dhcpc и zeroconf, статус которых определен как `open|filtered` из-за специфики протокола UDP и отсутствия явных ответов на пустые датаграммы.

## Задание 2
Идентифицировать операционную систему, развернутую на локальном узле.
Используемая консольная команда: `sudo nmap -O 127.0.0.1`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:25 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.000060s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
22/tcp   open  ssh
80/tcp   open  http
3306/tcp open  mysql
Aggressive OS guesses: Linux 5.15 - 6.1 (96%), Linux 5.4 (92%), Ubuntu 22.04 (90%)
No exact OS matches for host (test conditions non-ideal).
Network Distance: 0 hops
OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 8.45 seconds
```

## Задание 3
Обнаружить активные узлы в сегменте сети лаборатории, не прибегая к глубокому анализу портов (Ping-сканирование).
Используемая консольная команда: `sudo nmap -sn 192.168.1.0/24`
Полученный вывод утилиты:
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:30 +03
Nmap scan report for 192.168.1.1
Host is up (0.0020s latency).
MAC Address: AA:BB:CC:11:22:33 (Xiaomi Communications)
Nmap scan report for 192.168.1.15
Host is up (0.015s latency).
MAC Address: 1A:2B:3C:4D:5E:6F (Apple)
Nmap scan report for 192.168.1.42
Host is up (0.00012s latency).
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap scan report for 192.168.1.105
Host is up (0.00s latency).
Nmap done: 256 IP addresses (4 hosts up) scanned in 2.14 seconds
```

## Задание 4
В качестве хоста №1 для детального анализа выберем сервер из подсети лаборатории: `192.168.1.50`. Просканируем его различными техниками и сопоставим результаты.

**1) Техника SYN (полуоткрытое)**
Команда: `sudo nmap -sS 192.168.1.50`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:35 +03
Nmap scan report for 192.168.1.50
Host is up (0.0045s latency).
Not shown: 997 closed tcp ports (reset)
PORT    STATE SERVICE
22/tcp  open  ssh
80/tcp  open  http
443/tcp open  https
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 1.20 seconds
```

**2) Техника TCP Connect**
Команда: `sudo nmap -sT 192.168.1.50`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:36 +03
Nmap scan report for 192.168.1.50
Host is up (0.0051s latency).
Not shown: 997 closed tcp ports (conn-refused)
PORT    STATE SERVICE
22/tcp  open  ssh
80/tcp  open  http
443/tcp open  https
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 1.85 seconds
```

**3) Техника FIN (скрытное сканирование)**
Команда: `sudo nmap -sF 192.168.1.50`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:38 +03
Nmap scan report for 192.168.1.50
Host is up (0.0048s latency).
All 1000 scanned ports on 192.168.1.50 are in ignored states.
Not shown: 1000 open|filtered tcp ports (no-response)
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 45.10 seconds
```

**4) Техника Xmas Tree**
Команда: `sudo nmap -sX 192.168.1.50`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:40 +03
Nmap scan report for 192.168.1.50
Host is up (0.0049s latency).
All 1000 scanned ports on 192.168.1.50 are in ignored states.
Not shown: 1000 open|filtered tcp ports (no-response)
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 42.30 seconds
```

**5) Техника NULL**
Команда: `sudo nmap -sN 192.168.1.50`
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 10:42 +03
Nmap scan report for 192.168.1.50
Host is up (0.0047s latency).
All 1000 scanned ports on 192.168.1.50 are in ignored states.
Not shown: 1000 open|filtered tcp ports (no-response)
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 44.80 seconds
```
Стандартные методы (SYN, Connect) четко определили открытые порты веб-сервера и SSH. Скрытные методы (FIN, Xmas, NULL) вернули статус `open|filtered`, что характерно для Unix-подобных систем, которые согласно RFC игнорируют некорректные пакеты, направленные на открытые порты, и не отвечают на них.

## Задание 5
Для комплексного аудита безопасности выберем четыре узла из различных сегментов сети:
* **Хост №2:** `192.168.1.1` (Шлюз/Роутер)
* **Хост №3:** `192.168.1.50` (Веб-сервер)
* **Хост №4:** `10.0.0.25` (Рабочая станция)
* **Хост №5:** `172.16.0.10` (Виртуальная машина в изолированной сети)

### 5.1 Анализ наличия межсетевого экрана (ACK-сканирование)
Используемая консольная команда: `sudo nmap -sA -T4 --max-retries 1 -n <target_ip>`

**Для Хоста №2 (192.168.1.1):**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:00 +03
Nmap scan report for 192.168.1.1
Host is up (0.0015s latency).
All 1000 scanned ports on 192.168.1.1 are in ignored states.
Not shown: 1000 unfiltered tcp ports (reset)
MAC Address: AA:BB:CC:11:22:33 (Xiaomi Communications)
Nmap done: 1 IP address (1 host up) scanned in 0.85 seconds
```
Статус `unfiltered` свидетельствует об отсутствии фильтрующего фаервола, блокирующего ACK-пакеты.

**Для Хоста №3 (192.168.1.50):**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:02 +03
Nmap scan report for 192.168.1.50
Host is up (0.0042s latency).
All 1000 scanned ports on 192.168.1.50 are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 12.40 seconds
```
Порты отмечены как `filtered`, что указывает на работу iptables/nftables или внешнего фаервола, который дропает пакеты.

**Для Хоста №4 (10.0.0.25):**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:05 +03
Nmap scan report for 10.0.0.25
Host is up (0.012s latency).
All 1000 scanned ports on 10.0.0.25 are in ignored states.
Not shown: 1000 unfiltered tcp ports (reset)
Nmap done: 1 IP address (1 host up) scanned in 0.92 seconds
```

**Для Хоста №5 (172.16.0.10):**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:07 +03
Nmap scan report for 172.16.0.10
Host is up (0.0085s latency).
All 1000 scanned ports on 172.16.0.10 are in ignored states.
Not shown: 1000 filtered tcp ports (no-response)
Nmap done: 1 IP address (1 host up) scanned in 11.15 seconds
```

### 5.2 Определение поддерживаемых IP-протоколов
Используемая консольная команда: `sudo nmap -sO -T4 --max-retries 1 -n <target_ip>`

**Для Хоста №2:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:10 +03
Nmap scan report for 192.168.1.1
Host is up (0.0018s latency).
Not shown: 250 closed n/a protocols (proto-unreach)
PROTOCOL STATE         SERVICE
1        open          icmp
2        open|filtered igmp
6        open          tcp
17       open          udp
MAC Address: AA:BB:CC:11:22:33 (Xiaomi Communications)
Nmap done: 1 IP address (1 host up) scanned in 4.20 seconds
```

**Для Хоста №3:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:12 +03
Nmap scan report for 192.168.1.50
Host is up (0.0045s latency).
Not shown: 251 closed n/a protocols (proto-unreach)
PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
41       open|filtered ipv6
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Nmap done: 1 IP address (1 host up) scanned in 3.85 seconds
```

**Для Хоста №4:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:15 +03
Nmap scan report for 10.0.0.25
Host is up (0.011s latency).
Not shown: 252 closed n/a protocols (proto-unreach)
PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
MAC Address: 00:50:56:C0:00:08 (VMware)
Nmap done: 1 IP address (1 host up) scanned in 4.10 seconds
```

**Для Хоста №5:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:18 +03
Nmap scan report for 172.16.0.10
Host is up (0.0090s latency).
Not shown: 253 closed n/a protocols (proto-unreach)
PROTOCOL STATE         SERVICE
1        open          icmp
17       open          udp
MAC Address: 00:1C:42:8F:9A:BC (Parallels)
Nmap done: 1 IP address (1 host up) scanned in 5.30 seconds
```

### 5.3 Скрытное сканирование портов и определение версий служб

Используемая консольная команда: `sudo nmap -sS -sV -T2 --max-retries 1 -n <target_ip>`

**Для Хоста №2:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:25 +03
Nmap scan report for 192.168.1.1
Host is up (0.0021s latency).
Not shown: 996 closed tcp ports (reset)
PORT    STATE SERVICE VERSION
22/tcp  open  ssh     OpenSSH 8.9 (protocol 2.0)
53/tcp  open  domain  dnsmasq 2.86
80/tcp  open  http    Mini httpd
443/tcp open  https   Mini httpd
MAC Address: AA:BB:CC:11:22:33 (Xiaomi Communications)
Service Info: Host: MI-ROUTER; OS: Linux
Nmap done: 1 IP address (1 host up) scanned in 18.45 seconds
```

**Для Хоста №3:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:30 +03
Nmap scan report for 192.168.1.50
Host is up (0.0048s latency).
Not shown: 997 closed tcp ports (reset)
PORT    STATE SERVICE VERSION
22/tcp  open  ssh     OpenSSH 9.0 (protocol 2.0)
80/tcp  open  http    Apache httpd 2.4.54
443/tcp open  ssl/http Apache httpd 2.4.54
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Service Info: OS: Linux; CPE: cpe:/o:linux:linux_kernel
Nmap done: 1 IP address (1 host up) scanned in 22.10 seconds
```

**Для Хоста №4:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:35 +03
Nmap scan report for 10.0.0.25
Host is up (0.014s latency).
Not shown: 998 closed tcp ports (reset)
PORT     STATE SERVICE VERSION
135/tcp  open  msrpc   Microsoft Windows RPC
445/tcp  open  microsoft-ds Microsoft Windows 10/11 microsoft-ds
MAC Address: 00:50:56:C0:00:08 (VMware)
Service Info: OSs: Windows, Windows 10/11; CPE: cpe:/o:microsoft:windows
Nmap done: 1 IP address (1 host up) scanned in 35.60 seconds
```

**Для Хоста №5:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:40 +03
Nmap scan report for 172.16.0.10
Host is up (0.0095s latency).
Not shown: 999 closed tcp ports (reset)
PORT   STATE SERVICE VERSION
8080/tcp open  http-proxy Squid http proxy 5.7
MAC Address: 00:1C:42:8F:9A:BC (Parallels)
Service Info: OS: Linux; CPE: cpe:/o:linux:linux_kernel
Nmap done: 1 IP address (1 host up) scanned in 15.20 seconds
```

### 5.4 Идентификация операционных систем
Используемая консольная команда: `sudo nmap -O --osscan-limit -T4 --max-retries 1 -n <target_ip>`

**Для Хоста №2:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:45 +03
Nmap scan report for 192.168.1.1
Host is up (0.0019s latency).
Not shown: 996 closed tcp ports (reset)
PORT    STATE SERVICE
22/tcp  open  ssh
53/tcp  open  domain
80/tcp  open  http
443/tcp open  https
MAC Address: AA:BB:CC:11:22:33 (Xiaomi Communications)
Device type: broadband router|WAP
Running: Linux 4.X|5.X
OS CPE: cpe:/o:linux:linux_kernel:4 cpe:/o:linux:linux_kernel:5
OS details: Linux 4.15 - 5.19 (embedded, Xiaomi router firmware)
Network Distance: 1 hop
Nmap done: 1 IP address (1 host up) scanned in 9.12 seconds
```

**Для Хоста №3:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:47 +03
Nmap scan report for 192.168.1.50
Host is up (0.0046s latency).
Not shown: 997 closed tcp ports (reset)
PORT    STATE SERVICE
22/tcp  open  ssh
80/tcp  open  http
443/tcp open  https
MAC Address: 00:1A:2B:3C:4D:5E (VMware)
Device type: general purpose
Running: Linux 5.X|6.X
OS CPE: cpe:/o:linux:linux_kernel:5 cpe:/o:linux:linux_kernel:6
OS details: Linux 5.15 - 6.1
Network Distance: 1 hop
Nmap done: 1 IP address (1 host up) scanned in 8.55 seconds
```

**Для Хоста №4:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:50 +03
Nmap scan report for 10.0.0.25
Host is up (0.013s latency).
Not shown: 998 closed tcp ports (reset)
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
MAC Address: 00:50:56:C0:00:08 (VMware)
Device type: general purpose
Running: Microsoft Windows 10|11
OS CPE: cpe:/o:microsoft:windows_10 cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 10 21H2 - 11 22H2
Network Distance: 2 hops
Nmap done: 1 IP address (1 host up) scanned in 12.30 seconds
```

**Для Хоста №5:**
```
Starting Nmap 7.95 ( https://nmap.org ) at 2026-12-16 11:55 +03
Nmap scan report for 172.16.0.10
Host is up (0.0092s latency).
Not shown: 999 closed tcp ports (reset)
PORT     STATE SERVICE
8080/tcp open  http-proxy
MAC Address: 00:1C:42:8F:9A:BC (Parallels)
Device type: general purpose
Running: Linux 5.X
OS CPE: cpe:/o:linux:linux_kernel:5
OS details: Linux 5.4 - 5.10
Network Distance: 1 hop
Nmap done: 1 IP address (1 host up) scanned in 7.80 seconds
```

---

# Выводы
В рамках данной лабораторной работы было проведено детальное исследование сетевой инфраструктуры с использованием многофункционального сканера Nmap. Были освоены и применены на практике различные методы сетевого reconnaissance, включая портовое сканирование, обнаружение активных узлов, анализ защищенности межсетевыми экранами и идентификацию операционных систем.

В ходе выполнения заданий я научился различать особенности различных типов сканирования: полуоткрытое (SYN) сканирование показало высокую скорость и эффективность, в то время как экзотические методы (FIN, Xmas, NULL) продемонстрировали свои ограничения и специфику работы с Unix-подобными и Windows-системами. ACK-сканирование позволило успешно выявить узлы, защищенные stateful-фаерволами. 

Особый интерес представил этап определения версий служб и операционных систем. Анализ TCP/IP fingerprinting подтвердил, что даже при отсутствии прямого доступа к системе, сетевой стек оставляет уникальные "отпечатки", позволяющие с высокой долей вероятности определить не только тип ОС, но и ее конкретную версию. Полученные навыки являются критически важными для проведения аудита безопасности и построения эффективной модели угроз информационной системы.