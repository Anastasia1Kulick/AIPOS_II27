# Лабораторная работа №8
**По дисциплине:** «АиПОС»
**Тема:** «HAСТРОЙКА МАРШРУТИЗАЦИИ ПО УМОЛЧАНИЮ НА УСТРОЙСТВАХ CISCO»

**Выполнил:**  
Студент 3 курса  
Группы ИИ-27/24  
Федотов Д.  
**Проверил:**  
Кулик А.Д.

**Брест 2026**

---


## 1. Сканирование localhost

### 1.1. Сканирование localhost методом TCP SYN

**Команда:** `nmap -sS localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:32 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.000031s latency).
    Other addresses for localhost (not scanned): ::1
    Not shown: 997 closed tcp ports (reset)
    PORT     STATE SERVICE
    135/tcp  open  msrpc
    445/tcp  open  microsoft-ds
    9080/tcp open  glrpc

    Nmap done: 1 IP address (1 host up) scanned in 0.19 seconds

---

### 1.2. Сканирование localhost методом TCP Connect

**Команда:** `nmap -sT localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:33 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.000071s latency).
    Other addresses for localhost (not scanned): ::1
    Not shown: 997 closed tcp ports (conn-refused)
    PORT     STATE SERVICE
    135/tcp  open  msrpc
    445/tcp  open  microsoft-ds
    9080/tcp open  glrpc

    Nmap done: 1 IP address (1 host up) scanned in 0.16 seconds

---

### 1.3. Сканирование localhost методом UDP

**Команда:** `nmap -sU --top-ports 100 localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:34 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.00014s latency).
    Other addresses for localhost (not scanned): ::1
    Not shown: 95 closed udp ports (port-unreach)
    PORT     STATE         SERVICE
    123/udp  open|filtered ntp
    137/udp  open|filtered netbios-ns
    1900/udp open|filtered upnp
    4500/udp open|filtered nat-t-ike
    5353/udp open|filtered zeroconf

    Nmap done: 1 IP address (1 host up) scanned in 1.44 seconds

---

### 1.4. Сканирование localhost методом ACK

**Команда:** `nmap -sA localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:35 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.0000060s latency).
    Other addresses for localhost (not scanned): ::1
    All 1000 scanned ports on localhost (127.0.0.1) are in ignored states.
    Not shown: 1000 unfiltered tcp ports (reset)

    Nmap done: 1 IP address (1 host up) scanned in 0.15 seconds

---

### 1.5. Сканирование localhost методом FIN

**Команда:** `nmap -sF localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:36 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.0000060s latency).
    Other addresses for localhost (not scanned): ::1
    All 1000 scanned ports on localhost (127.0.0.1) are in ignored states.
    Not shown: 1000 closed tcp ports (reset)

    Nmap done: 1 IP address (1 host up) scanned in 0.15 seconds

---

### 1.6. Сканирование localhost методом NULL

**Команда:** `nmap -sN localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:37 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.000012s latency).
    Other addresses for localhost (not scanned): ::1
    All 1000 scanned ports on localhost (127.0.0.1) are in ignored states.
    Not shown: 1000 closed tcp ports (reset)

    Nmap done: 1 IP address (1 host up) scanned in 0.14 seconds

**Пояснение:** NULL-сканирование отправляет пакет без флагов. Результат идентичен FIN-сканированию — все порты закрыты. Это дополнительно подтверждает, что на машине установлена Windows.

---

### 1.7. Сканирование localhost методом Xmas Tree

**Команда:** `nmap -sX localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:38 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.0000060s latency).
    Other addresses for localhost (not scanned): ::1
    All 1000 scanned ports on localhost (127.0.0.1) are in ignored states.
    Not shown: 1000 closed tcp ports (reset)

    Nmap done: 1 IP address (1 host up) scanned in 0.15 seconds

---

### Сравнение методов сканирования localhost

| Метод | Открытые порты | Закрытые | Примечание |
|-------|----------------|----------|------------|
| TCP SYN | 135, 445, 9080 | 997 | Полуоткрытое, требует прав администратора |
| TCP Connect | 135, 445, 9080 | 997 | Полное соединение, не требует прав |
| UDP (top-100) | 123, 137, 1900, 4500, 5353 (open\|filtered) | 95 | Медленное, статус неоднозначен |
| ACK | — | 1000 unfiltered | Проверяет firewall, не открытые порты |
| FIN | 0 | 1000 | Не работает с Windows |
| NULL | 0 | 1000 | Не работает с Windows |
| Xmas Tree | 0 | 1000 | Не работает с Windows |

---

## 2. Определение операционной системы localhost

**Команда:** `nmap -O localhost`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:39 +0300
    Warning: Hostname localhost resolves to 2 IPs. Using 127.0.0.1.
    Nmap scan report for localhost (127.0.0.1)
    Host is up (0.00025s latency).
    Other addresses for localhost (not scanned): ::1
    Not shown: 997 closed tcp ports (reset)
    PORT     STATE SERVICE
    135/tcp  open  msrpc
    445/tcp  open  microsoft-ds
    9080/tcp open  glrpc
    No exact OS matches for host (If you know what OS is running on it, see https://nmap.org/submit/ ).
    TCP/IP fingerprint:
    OS:SCAN(V=7.993%E=4%D=12/1%OT=135%CT=1%CU=42504%PV=Y%DS=0%DC=L%G=Y%TM=6B0EC
    OS:E13%P=i686-pc-windows-windows)SEQ(SP=100%GCD=1%ISR=10E%TI=I%CI=I%TS=A)SE
    OS:Q(SP=102%GCD=1%ISR=10A%CI=I%TS=A)SEQ(SP=105%GCD=1%ISR=10B%CI=I%II=I%TS=A
    OS:)SEQ(SP=106%GCD=1%ISR=108%TI=I%CI=I%TS=A)SEQ(SP=107%GCD=1%ISR=10A%CI=I%T
    OS:S=A)OPS(O1=MFFD7NW8ST11%O2=MFFD7NW8ST11%O3=MFFD7NW8NNT11%O4=MFFD7NW8ST11
    OS:%O5=MFFD7NW8ST11%O6=MFFD7ST11)WIN(W1=FFFF%W2=FFFF%W3=FFFF%W4=FFFF%W5=FFF
    OS:F%W6=FFFF)ECN(R=Y%DF=Y%T=41%W=FFFF%O=MFFD7NW8NNS%CC=N%Q=)T1(R=Y%DF=Y%T=4
    OS:1%S=O%A=S+%F=AS%RD=0%Q=)T2(R=Y%DF=Y%T=41%W=0%S=Z%A=S%F=AR%O=%RD=0%Q=)T3(
    OS:R=Y%DF=Y%T=41%W=0%S=Z%A=O%F=AR%O=%RD=0%Q=)T4(R=Y%DF=Y%T=41%W=0%S=A%A=O%F
    OS:=R%O=%RD=0%Q=)T5(R=Y%DF=Y%T=41%W=0%S=Z%A=S+%F=AR%O=%RD=0%Q=)T6(R=Y%DF=Y%
    OS:T=41%W=0%S=A%A=O%F=R%O=%RD=0%Q=)T7(R=Y%DF=Y%T=41%W=0%S=Z%A=S+%F=AR%O=%RD
    OS:=0%Q=)U1(R=Y%DF=N%T=41%IPL=164%UN=0%RIPL=G%RID=G%RIPCK=G%RUCK=G%RUD=G)IE
    OS:(R=N)IE(R=Y%DFI=N%T=41%CD=Z)

    Network Distance: 0 hops

    OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 11.90 seconds

---

## 3. Активные хосты в сети лаборатории

**Команда:** `nmap -sn 192.168.1.0/24`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:40 +0300
    Nmap scan report for RTK_GW.bbrouter (192.168.1.1)
    Host is up (0.0040s latency).
    MAC Address: 3C:46:45:52:FC:EC (Shanghai Infinity Wireless Technologies)
    Nmap scan report for 192.168.1.8
    Host is up (0.079s latency).
    MAC Address: D2:A1:5D:2C:48:AA (Unknown)
    Nmap scan report for 192.168.1.7
    Host is up.
    Nmap done: 256 IP addresses (3 hosts up) scanned in 80.77 seconds

---

## 4. Сканирование хоста №1 (192.168.1.8) разными методами

### 4.1. Сканирование хоста №1 методом TCP SYN

**Команда:** `nmap -sS -Pn 192.168.1.8`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:44 +0300
    Nmap done: 1 IP address (0 hosts up) scanned in 1.52 seconds

**Пояснение:** Хост не ответил на SYN-пакеты. Вероятно, устройство блокирует ICMP и SYN-пробы. Добавлен флаг `-Pn` для пропуска проверки доступности.

---

### 4.2. Сканирование хоста №1 методом TCP Connect

**Команда:** `nmap -sT -Pn 192.168.1.8`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:46 +0300
    Nmap scan report for 192.168.1.8
    Host is up (0.0068s latency).
    Not shown: 998 closed tcp ports (conn-refused)
    PORT      STATE SERVICE
    49152/tcp open  unknown
    62078/tcp open  iphone-sync

    Nmap done: 1 IP address (1 host up) scanned in 6.74 seconds

---

### 4.3. Сканирование хоста №1 методом ACK

**Команда:** `nmap -sA -Pn 192.168.1.8`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:50 +0300
    Nmap scan report for 192.168.1.8
    Host is up (0.0068s latency).
    All 1000 scanned ports on 192.168.1.8 are in ignored states.
    Not shown: 1000 unfiltered tcp ports (reset)
    MAC Address: D2:A1:5D:2C:48:AA (Unknown)

    Nmap done: 1 IP address (1 host up) scanned in 6.67 seconds

---

### 4.4. Сканирование хоста №1 методом FIN

**Команда:** `nmap -sF -Pn 192.168.1.8`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:50 +0300
    Nmap scan report for 192.168.1.8
    Host is up (0.0041s latency).
    Not shown: 998 closed tcp ports (reset)
    PORT      STATE         SERVICE
    49152/tcp open|filtered unknown
    62078/tcp open|filtered iphone-sync
    MAC Address: D2:A1:5D:2C:48:AA (Unknown)

    Nmap done: 1 IP address (1 host up) scanned in 52.65 seconds

---

### 4.5. Определение версий служб на хосте №1

**Команда:** `nmap -sV -Pn 192.168.1.8`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:51 +0300
    Nmap scan report for 192.168.1.8
    Host is up (0.0077s latency).
    Not shown: 998 closed tcp ports (reset)
    PORT      STATE SERVICE    VERSION
    49152/tcp open  tcpwrapped
    62078/tcp open  tcpwrapped
    MAC Address: D2:A1:5D:2C:48:AA (Unknown)

    Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 10.47 seconds

---

### Сравнение методов сканирования хоста №1

| Метод | Результат | Примечание |
|-------|-----------|------------|
| TCP SYN | Хост не отвечает | Блокирует SYN-пакеты |
| TCP Connect | 2 открытых порта (49152, 62078) | Прошёл успешно |
| ACK | 1000 unfiltered | Firewall отсутствует |
| FIN | 2 open\|filtered | Невозможно точно определить |
| Version Detection | tcpwrapped | Службы сразу закрывают соединение |

---

## 5. Хосты №2–№5

### 5.1. Хост №2: Роутер 192.168.1.1 (RTK_GW)

#### 5.1.1. Проверка межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -Pn 192.168.1.1`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:53 +0300
    Nmap scan report for RTK_GW.bbrouter (192.168.1.1)
    Host is up (0.0034s latency).
    Not shown: 995 unfiltered tcp ports (reset)
    PORT    STATE    SERVICE
    21/tcp  filtered ftp
    22/tcp  filtered ssh
    23/tcp  filtered telnet
    80/tcp  filtered http
    443/tcp filtered https
    MAC Address: 3C:46:45:52:FC:EC (Shanghai Infinity Wireless Technologies)

    Nmap done: 1 IP address (1 host up) scanned in 1.80 seconds

---

#### 5.1.2. Поддерживаемые IP-протоколы

**Команда:** `nmap -sO -Pn 192.168.1.1`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:54 +0300
    Warning: 192.168.1.1 giving up on port because retransmission cap hit (10).
    Nmap scan report for RTK_GW.bbrouter (192.168.1.1)
    Host is up (0.0021s latency).
    Not shown: 246 closed n/a protocols (proto-unreach)
    PROTOCOL STATE         SERVICE
    1        open          icmp
    2        open|filtered igmp
    4        open|filtered ipv4
    6        open|filtered tcp
    17       open          udp
    39       open|filtered tp++
    41       open|filtered ipv6
    47       open|filtered gre
    136      open|filtered udplite
    255      open|filtered unknown
    MAC Address: 3C:46:45:52:FC:EC (Shanghai Infinity Wireless Technologies)

    Nmap done: 1 IP address (1 host up) scanned in 332.49 seconds

---

#### 5.1.3. Тихое сканирование портов + версии служб

**Команда:** `nmap -sS -sV -Pn 192.168.1.1`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 16:59 +0300
    Nmap scan report for RTK_GW.bbrouter (192.168.1.1)
    Host is up (0.0061s latency).
    Not shown: 994 closed tcp ports (reset)
    PORT    STATE    SERVICE VERSION
    21/tcp  filtered ftp
    22/tcp  filtered ssh
    23/tcp  filtered telnet
    53/tcp  open     domain  dnsmasq 2.45
    80/tcp  filtered http
    443/tcp filtered https
    MAC Address: 3C:46:45:52:FC:EC (Shanghai Infinity Wireless Technologies)

    Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 8.21 seconds

---

#### 5.1.4. Определение ОС роутера

**Команда:** `nmap -O -Pn 192.168.1.1`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:00 +0300
    Nmap scan report for RTK_GW.bbrouter (192.168.1.1)
    Host is up (0.0020s latency).
    Not shown: 994 closed tcp ports (reset)
    PORT    STATE    SERVICE
    21/tcp  filtered ftp
    22/tcp  filtered ssh
    23/tcp  filtered telnet
    53/tcp  open     domain
    80/tcp  filtered http
    443/tcp filtered https
    MAC Address: 3C:46:45:52:FC:EC (Shanghai Infinity Wireless Technologies)
    No exact OS matches for host (If you know what OS is running on it, see https://nmap.org/submit/ ).
    TCP/IP fingerprint:
    OS:SCAN(V=7.993%E=4%D=12/1%OT=53%CT=1%CU=30456%PV=Y%DS=1%DC=D%G=Y%M=3C4645%
    OS:TM=6B0ED307%P=i686-pc-windows-windows)SEQ()SEQ(CI=I)SEQ(CI=I%TS=A)SEQ(TI
    OS:=Z%TS=A)ECN(R=N)T1(R=N)T1(R=Y%DF=Y%T=40%S=O%A=S+%F=AS%RD=0%Q=)T2(R=N)T3(
    OS:R=N)T4(R=Y%DF=Y%T=40%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T5(R=Y%DF=Y%T=40%W=0%S=Z
    OS:%A=S+%F=AR%O=%RD=0%Q=)T6(R=Y%DF=Y%T=40%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T7(R=Y
    OS:%DF=Y%T=40%W=0%S=Z%A=S+%F=AR%O=%RD=0%Q=)U1(R=Y%DF=N%T=40%IPL=164%UN=0%RI
    OS:PL=G%RID=G%RIPCK=G%RUCK=G%RUD=G)IE(R=N)

    Network Distance: 1 hop

    OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 18.97 seconds

---

### 5.2. Хост №3: 192.168.1.7 (Windows-машина)

#### 5.2.1. Проверка межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -Pn 192.168.1.7`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:02 +0300
    Nmap scan report for 192.168.1.7
    Host is up (0.00039s latency).
    All 1000 scanned ports on 192.168.1.7 are in ignored states.
    Not shown: 1000 unfiltered tcp ports (reset)

    Nmap done: 1 IP address (1 host up) scanned in 4.74 seconds

---

#### 5.2.2. Поддерживаемые IP-протоколы

**Команда:** `nmap -sO -Pn 192.168.1.7`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:02 +0300
    Nmap scan report for 192.168.1.7
    Host is up (0.00010s latency).
    Not shown: 249 closed n/a protocols (proto-unreach)
    PROTOCOL STATE         SERVICE
    1        open          icmp
    2        open|filtered igmp
    6        open          tcp
    17       open          udp
    50       open|filtered esp
    51       open|filtered ah
    58       open|filtered ipv6-icmp

    Nmap done: 1 IP address (1 host up) scanned in 7.03 seconds

---

#### 5.2.3. Тихое сканирование портов + версии служб

**Команда:** `nmap -sS -sV -Pn 192.168.1.7`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:03 +0300
    Nmap scan report for 192.168.1.7
    Host is up (0.00079s latency).
    Not shown: 997 closed tcp ports (reset)
    PORT    STATE SERVICE       VERSION
    135/tcp open  msrpc         Microsoft Windows RPC
    139/tcp open  netbios-ssn   Microsoft Windows netbios-ssn
    445/tcp open  microsoft-ds?
    Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

    Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 10.92 seconds

---

#### 5.2.4. Определение ОС

**Команда:** `nmap -O -Pn 192.168.1.7`

**Результат:**

    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:03 +0300
    Nmap scan report for 192.168.1.7
    Host is up (0.00029s latency).
    Not shown: 997 closed tcp ports (reset)
    PORT    STATE SERVICE
    135/tcp open  msrpc
    139/tcp open  netbios-ssn
    445/tcp open  microsoft-ds
    No exact OS matches for host (If you know what OS is running on it, see https://nmap.org/submit/ ).
    TCP/IP fingerprint:
    OS:SCAN(V=7.993%E=4%D=12/1%OT=135%CT=1%CU=30038%PV=Y%DS=0%DC=L%G=Y%TM=6B0ED
    OS:3BC%P=i686-pc-windows-windows)SEQ(SP=100%GCD=1%ISR=10D%TI=I%CI=I%TS=A)SE
    OS:Q(SP=104%GCD=1%ISR=108%TI=I%CI=I%II=I%SS=S%TS=A)SEQ(SP=105%GCD=1%ISR=10B
    OS:%TI=I%CI=I%TS=A)SEQ(SP=108%GCD=1%ISR=109%TI=I%CI=I%TS=A)SEQ(SP=FD%GCD=1%
    OS:ISR=10C%TI=I%CI=I%TS=A)OPS(O1=MFFD7NW8ST11%O2=MFFD7NW8ST11%O3=MFFD7NW8NN
    OS:T11%O4=MFFD7NW8ST11%O5=MFFD7NW8ST11%O6=MFFD7ST11)WIN(W1=FFFF%W2=FFFF%W3=
    OS:FFFF%W4=FFFF%W5=FFFF%W6=FFFF)ECN(R=Y%DF=Y%T=41%W=FFFF%O=MFFD7NW8NNS%CC=N
    OS:%Q=)T1(R=Y%DF=Y%T=41%S=O%A=S+%F=AS%RD=0%Q=)T2(R=Y%DF=Y%T=41%W=0%S=Z%A=S%
    OS:F=AR%O=%RD=0%Q=)T3(R=Y%DF=Y%T=41%W=0%S=Z%A=O%F=AR%O=%RD=0%Q=)T4(R=Y%DF=Y
    OS:%T=41%W=0%S=A%A=O%F=R%O=%RD=0%Q=)T5(R=Y%DF=Y%T=41%W=0%S=Z%A=S+%F=AR%O=%R
    OS:D=0%Q=)T6(R=Y%DF=Y%T=41%W=0%S=A%A=O%F=R%O=%RD=0%Q=)T7(R=Y%DF=Y%T=41%W=0%
    OS:S=Z%A=S+%F=AR%O=%RD=0%Q=)U1(R=Y%DF=N%T=41%IPL=164%UN=0%RIPL=G%RID=G%RIPC
    OS:K=G%RUCK=G%RUD=G)IE(R=N)IE(R=Y%DFI=N%T=41%CD=Z)

    Network Distance: 0 hops

    OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 16.36 seconds

---

### 5.3. RPC-сканирование (дополнительно)

**Команда:** `nmap -sR -Pn 192.168.1.7`

**Результат:**

    WARNING: -sR is now an alias for -sV and activates version detection as well as RPC scan.
    Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-01 17:08 +0300
    Nmap scan report for 192.168.1.7
    Host is up (0.00051s latency).
    Not shown: 997 closed tcp ports (reset)
    PORT    STATE SERVICE       VERSION
    135/tcp open  msrpc         Microsoft Windows RPC
    139/tcp open  netbios-ssn   Microsoft Windows netbios-ssn
    445/tcp open  microsoft-ds?
    Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

    Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
    Nmap done: 1 IP address (1 host up) scanned in 11.35 seconds

---

### 5.4. Хосты №4 и №5

В сети лаборатории (192.168.1.0/24) обнаружено только 3 активных устройства. Хосты №4 и №5 отсутствуют. Это типично для домашней сети с небольшим количеством подключённых устройств.

---

## Вывод

В ходе лабораторной работы изучена утилита Nmap версии 7.993 и её возможности для сканирования сетей и исследования безопасности.
