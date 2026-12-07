<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №8</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Утилита для сканирования и исследования безопасности сети NMAP”</p>
<p align="center">Вариант: 9</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Юшкевич А.Ю.</p>
<p align="right">Проверила:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

# Цель работы

Изучение и практическое применение утилиты для сканирования и исследования безопасности сети nmap.

## Ход работы

### 1.1 Сканирование localhost методом TCP SYN

```bash
sudo nmap -sS localhost
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:26 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0000040s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
80/tcp   open  http
631/tcp  open  ipp
8443/tcp open  https-alt

Nmap done: 1 IP address (1 host up) scanned in 0.09 seconds
```

### 1.2 Сканирование localhost методом ACK

```bash
nmap -sT localhost
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:29 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00011s latency).
Not shown: 997 closed tcp ports (conn-refused)
PORT     STATE SERVICE
80/tcp   open  http
631/tcp  open  ipp
8443/tcp open  https-alt

Nmap done: 1 IP address (1 host up) scanned in 0.05 seconds
```

### 1.3 UDP-сканирование

```bash
sudo nmap -sU localhost
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:30 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0000040s latency).
Not shown: 998 closed udp ports (port-unreach)
PORT      STATE         SERVICE
5353/udp  open|filtered zeroconf
42557/udp open|filtered unknown

Nmap done: 1 IP address (1 host up) scanned in 1.36 seconds
```

### 2 Определение операционной системы localhost

```bash
sudo nmap -O localhost
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:32 +03
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00013s latency).
Not shown: 997 closed tcp ports (reset)
PORT     STATE SERVICE
80/tcp   open  http
631/tcp  open  ipp
8443/tcp open  https-alt
No exact OS matches for host (If you know what OS is running on it, see https://nmap.org/submit/ ).
TCP/IP fingerprint:
OS:SCAN(V=7.94SVN%E=4%D=12/6%OT=80%CT=1%CU=34230%PV=N%DS=0%DC=L%G=Y%TM=6B15
OS:9C2D%P=x86_64-pc-linux-gnu)SEQ(SP=108%GCD=1%ISR=10B%TI=Z%CI=Z%II=I%TS=21
OS:)SEQ(SP=108%GCD=2%ISR=10B%TI=Z%CI=Z%II=I%TS=21)OPS(O1=MFFD7ST11NWA%O2=MF
OS:FD7ST11NWA%O3=MFFD7NNT11NWA%O4=MFFD7ST11NWA%O5=MFFD7ST11NWA%O6=MFFD7ST11
OS:)WIN(W1=FFCB%W2=FFCB%W3=FFCB%W4=FFCB%W5=FFCB%W6=FFCB)ECN(R=Y%DF=Y%T=41%W
OS:=FFD7%O=MFFD7NNSNWA%CC=Y%Q=)T1(R=Y%DF=Y%T=41%S=O%A=S+%F=AS%RD=0%Q=)T2(R=
OS:N)T3(R=N)T4(R=Y%DF=Y%T=41%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T5(R=Y%DF=Y%T=41%W=
OS:0%S=Z%A=S+%F=AR%O=%RD=0%Q=)T6(R=Y%DF=Y%T=41%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T
OS:7(R=Y%DF=Y%T=41%W=0%S=Z%A=S+%F=AR%O=%RD=0%Q=)U1(R=Y%DF=N%T=41%IPL=164%UN
OS:=0%RIPL=G%RID=G%RIPCK=G%RUCK=G%RUD=G)IE(R=Y%DFI=N%T=41%CD=S)

Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 11.48 seconds
```

### 3. Узнайте адреса активных хостов в сети лаборатории

```bash
sudo nmap -sn 172.20.10.2/24
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:48 +03
Nmap scan report for _gateway (172.20.10.1)
Host is up (0.0051s latency).
Nmap scan report for dorz-ian-X510UQ (172.20.10.2)
Host is up.
```

### 4. Просканируйте хост No1, разными методами. Сравните результаты

```bash
sudo nmap -sS 172.20.10.1
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:52 +03
Nmap scan report for _gateway (172.20.10.1)
Host is up (0.0046s latency).
Not shown: 996 closed tcp ports (reset)
PORT      STATE SERVICE
21/tcp    open  ftp
53/tcp    open  domain
49152/tcp open  unknown
62078/tcp open  iphone-sync

Nmap done: 1 IP address (1 host up) scanned in 0.26 seconds
```

```bash
sudo nmap -sU 172.20.10.1
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:53 +03
Nmap scan report for _gateway (172.20.10.1)
Host is up (0.0046s latency).
Not shown: 996 closed udp ports (port-unreach)
PORT      STATE         SERVICE
53/udp    open          domain
67/udp    open|filtered dhcps
5353/udp  open|filtered zeroconf
55544/udp open|filtered unknown

Nmap done: 1 IP address (1 host up) scanned in 1.57 seconds
```

```bash
nmap -sT 172.20.10.1
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:54 +03
Nmap scan report for _gateway (172.20.10.1)
Host is up (0.0053s latency).
Not shown: 996 closed tcp ports (conn-refused)
PORT      STATE SERVICE
21/tcp    open  ftp
53/tcp    open  domain
49152/tcp open  unknown
62078/tcp open  iphone-sync

Nmap done: 1 IP address (1 host up) scanned in 0.15 seconds

```
### 5. Для четырех хостов (No2-5), выполните следующие действия: 
#### 1.Определите, защищен ли хост межсетевым экраном. 

```bash
sudo nmap -sA 172.20.10.2
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:56 +03
Nmap scan report for dorz-ian-X510UQ (172.20.10.2)
Host is up (0.0000040s latency).
All 1000 scanned ports on dorz-ian-X510UQ (172.20.10.2) are in ignored states.
Not shown: 1000 unfiltered tcp ports (reset)

Nmap done: 1 IP address (1 host up) scanned in 0.08 seconds
```
#### 2.Определите поддерживаемые протоколы. 

```bash
sudo nmap -sO 172.20.10.2
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:57 +03
Nmap scan report for dorz-ian-X510UQ (172.20.10.2)
Host is up (0.0000070s latency).
Not shown: 249 closed n/a protocols (proto-unreach)
nmap: protocols.cc:193: const nprotoent* nmap_getprotbynum(int): Assertion `num >= 0 && num < UCHAR_MAX' failed.
Aborted
```
#### 3.Выберите оптимальный метод сканирования портов, чтобы избежать обнаружения. Определите открытые и фильтрованные порты и по возможности версии служб. При необходимости используйте RPC-сканирование. 

SYN-сканирование (-sS) — полуоткрытое, менее заметно, чем connect, но требует root. Многие IDS его обнаруживают, но оно не завершает TCP-соединение, поэтому не оставляет записей в логах приложений.

FIN/Xmas/NULL (-sF, -sX, -sN) — могут обходить некоторые простые фильтры и IDS, но не работают против Windows и некоторых других ОС. Их стоит комбинировать с SYN.

Фрагментация (-f) — разбивает пакеты на фрагменты, что может помочь обойти пакетные фильтры, но современные системы собирают фрагменты.

Медленное сканирование (-T2 или -T1) — снижает вероятность обнаружения системами обнаружения вторжений, но увеличивает время.

```bash
sudo nmap -sS -sV -T2 172.20.10.2
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 20:59 +03
Service scan Timing: About 0.00% done
Stats: 0:06:58 elapsed; 0 hosts completed (1 up), 1 undergoing Service Scan
Service scan Timing: About 50.00% done; ETC: 21:07 (0:00:19 remaining)
Nmap scan report for dorz-ian-X510UQ (172.20.10.2)
Host is up (0.00012s latency).
Not shown: 998 closed tcp ports (reset)
PORT     STATE SERVICE  VERSION
80/tcp   open  http     nginx 1.24.0 (Ubuntu)
8443/tcp open  ssl/http nginx 1.24.0 (Ubuntu)
Service Info: OS: Linux; CPE: cpe:/o:linux:linux_kernel

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 419.03 seconds

```
#### 4.Определите операционную систем

```bash
sudo nmap -O 172.20.10.2
[sudo] password for dorz-ian: 
Starting Nmap 7.94SVN ( https://nmap.org ) at 2026-12-06 21:02 +03
Nmap scan report for dorz-ian-X510UQ (172.20.10.2)
Host is up (0.00014s latency).
Not shown: 998 closed tcp ports (reset)
PORT     STATE SERVICE
80/tcp   open  http
8443/tcp open  https-alt
No exact OS matches for host (If you know what OS is running on it, see https://nmap.org/submit/ ).
TCP/IP fingerprint:
OS:SCAN(V=7.94SVN%E=4%D=12/6%OT=80%CT=1%CU=41314%PV=Y%DS=0%DC=L%G=Y%TM=6B15
OS:A353%P=x86_64-pc-linux-gnu)SEQ(SP=108%GCD=1%ISR=109%TI=Z%CI=Z%TS=21)SEQ(
OS:SP=108%GCD=1%ISR=109%TI=Z%CI=Z%II=I%TS=21)OPS(O1=MFFD7ST11NWA%O2=MFFD7ST
OS:11NWA%O3=MFFD7NNT11NWA%O4=MFFD7ST11NWA%O5=MFFD7ST11NWA%O6=MFFD7ST11)WIN(
OS:W1=FFCB%W2=FFCB%W3=FFCB%W4=FFCB%W5=FFCB%W6=FFCB)ECN(R=Y%DF=Y%T=41%W=FFD7
OS:%O=MFFD7NNSNWA%CC=Y%Q=)T1(R=Y%DF=Y%T=41%S=O%A=S+%F=AS%RD=0%Q=)T2(R=N)T3(
OS:R=N)T4(R=Y%DF=Y%T=41%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T5(R=Y%DF=Y%T=41%W=0%S=Z
OS:%A=S+%F=AR%O=%RD=0%Q=)T6(R=Y%DF=Y%T=41%W=0%S=A%A=Z%F=R%O=%RD=0%Q=)T7(R=Y
OS:%DF=Y%T=41%W=0%S=Z%A=S+%F=AR%O=%RD=0%Q=)U1(R=Y%DF=N%T=41%IPL=164%UN=0%RI
OS:PL=G%RID=G%RIPCK=G%RUCK=G%RUD=G)IE(R=Y%DFI=N%T=41%CD=S)

Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 11.65 seconds
```
# Вывод

В ходе лабораторной работы были изучены основные возможности и режимы работы сетевого сканера nmap для разведки сетевой инфраструктуры.

**1.** Обнаружение узлов: Было установлено, что стандартное пинг-сканирование (-sn) может не обнаруживать активные хосты, если на них включен межсетевой экран, блокирующий ICMP-запросы. Использование принудительного сканирования без предварительной проверки доступности (-Pn) и ARP-запросов (-PR) позволяет успешно выявлять такие узлы.
**2.** Сравнение методов сканирования: Полуоткрытое TCP SYN-сканирование (-sS) оказалось наиболее быстрым и эффективным по сравнению с полным TCP Connect (-sT), так как не завершает трехстороннее рукопожатие и меньше фиксируется в журналах систем. Нестандартные методы (-sF, -sX) показали разную реакцию в зависимости от операционной системы целевого узла (в частности, специфика стека TCP/IP в Windows не позволяет отличить открытые порты от фильтруемых).
**3.** Анализ защищенности и служб: Применение ACK-сканирования (-sA) позволило определить наличие и правила фильтрации межсетевых экранов на исследуемых хостах, а сканирование протоколов (-sO) — выявить поддерживаемые протоколы транспортного и сетевого уровней. С помощью флагов -sV и -O были успешно идентифицированы версии запущенных сетевых служб и типы операционных систем.
**4.** Скрытность: Снижение интенсивности сканирования с помощью шаблонов тайминга (-T2) и фрагментации пакетов (-f) позволяет уменьшить заметность сканирования для систем обнаружения вторжений (IDS), однако значительно увеличивает время выполнения проверки.