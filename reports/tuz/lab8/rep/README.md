<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №8</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Сканирование сети утилитой Nmap”</p>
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

# Лабораторная работа №8

Сканирование выполнено **Nmap 7.993** на **Windows 11** (PowerShell). Скриншоты текущего прогона лежат в `../src/screens/`, по одному файлу на команду. Сканировались только localhost, своя подсеть `192.168.0.0/24` и шлюз этой подсети.

## Цель

Сравнить методы Nmap (connect, SYN, UDP, ACK, FIN/NULL/XMAS, определение версий и ОС) и по состоянию портов понять, где стоит фильтр, а где порт реально открыт.

## 0. Подготовка: версия, интерфейсы, адреса

```text
nmap --version        # screens/00-nmap-version.png
ipconfig              # screens/01-ipconfig.png
```

`nmap --version`: Nmap 7.993, платформа `i686-pc-windows-windows`, сборка с Npcap 1.90, OpenSSL 3.5.9, libssh2, libpcre2.

`ipconfig`:

| Интерфейс | Адрес | Назначение |
|-----------|-------|------------|
| «Беспроводная сеть» (Wi-Fi) | 192.168.0.140/24, шлюз 192.168.0.1 | домашняя сеть |
| Radmin VPN | 26.118.111.176/8, шлюз 26.0.0.1 | VPN |
| vEthernet (Default Switch) | 172.17.64.1/20 | Hyper-V |
| Teredo | 2001:0:14c9:... | IPv6-туннель |
| Ethernet, *9, *10, Bluetooth | среда передачи недоступна | отключены |

Отсюда: localhost — `127.0.0.1`, своя подсеть — `192.168.0.0/24`, «хост №1» для п. 4 — шлюз `192.168.0.1`.

## 1. Открытые порты localhost

```text
nmap -sT -F 127.0.0.1                     # 02-localhost-sT.png
nmap -sS -F 127.0.0.1                     # 03-localhost-sS.png
nmap -sU --top-ports 20 127.0.0.1         # 04-localhost-sU.png
nmap -sA -F 127.0.0.1                     # 05-localhost-sA.png
nmap -sF -F 127.0.0.1                     # 06-localhost-sF.png
nmap -sN -F 127.0.0.1                     # 07-localhost-sN.png
nmap -sX -F 127.0.0.1                     # 08-localhost-sX.png
```

### 1.1 TCP connect (`-sT`) и TCP SYN (`-sS`)

Оба метода дали одинаковый список открытых портов:

```text
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
```

Разница только в пометке остальных 98 портов:

| Метод | Закрытые порты | Как Nmap получил ответ |
|-------|----------------|------------------------|
| `-sT` | `98 closed tcp ports (conn-refused)` | полное TCP-соединение через стек ОС, Windows вернула RST на `connect()` |
| `-sS` | `98 closed tcp ports (reset)` | полуоткрытое соединение: на SYN пришёл RST, на открытые порты — SYN/ACK, после чего Nmap сбросил соединение |

Оба метода видят одни и те же службы Windows: RPC (`135/tcp`) и SMB (`445/tcp`). `-sS` не устанавливает соединение и меньше заметен в журналах служб, `-sT` работает без прав администратора.

### 1.2 UDP (`-sU --top-ports 20`)

```text
PORT      STATE          SERVICE
53/udp    closed         domain
67/udp    closed         dhcp
68/udp    closed         dhcp
69/udp    closed         tftp
123/udp   open|filtered  ntp
135/udp   closed         msrpc
137/udp   open|filtered  netbios-ns
138/udp   closed         netbios-dgm
139/udp   closed         netbios-ssn
161/udp   closed         snmp
162/udp   closed         snmptrap
445/udp   closed         microsoft-ds
500/udp   open|filtered  isakmp
514/udp   closed         syslog
520/udp   closed         route
631/udp   closed         ipp
1434/udp  closed         ms-sql-m
1900/udp  open|filtered  upnp
4500/udp  open|filtered  nat-t-ike
49152/udp closed         unknown
```

`closed` — на пустой UDP-пакет пришёл ICMP «порт недостижим». `open|filtered` — ответа не было: для UDP это значит либо служба слушает порт, но не отвечает на пустую датаграмму, либо пакеты режет фильтр. Среди `open|filtered` — типичные для Windows/домашней сети службы: NetBIOS (137), IPsec IKE/NAT-T (500, 4500), SSDP/UPnP (1900), NTP (123).

### 1.3 ACK (`-sA`)

```text
All 100 scanned ports on localhost (127.0.0.1) are in ignored states.
Not shown: 100 unfiltered tcp ports (reset)
```

В Nmap 7.993 вывод для `-sA` изменился по сравнению со старыми версиями: Nmap пишет, что все 100 портов в «ignored states» (он не ищет открытые порты), и отдельно указывает их состояние — `100 unfiltered tcp ports (reset)`. Это означает, что на ACK-пакеты стек ответил RST по всем 100 портам: хост отвечает и никакой пакетный фильтр TCP-пробы не блокирует. Метод по определению не показывает открытые порты, а проверяет наличие фильтра.

### 1.4 FIN (`-sF`), NULL (`-sN`) и XMAS (`-sX`)

Все три сканирования выдали одно и то же:

```text
All 100 scanned ports on localhost (127.0.0.1) are in ignored states.
Not shown: 100 closed tcp ports (reset)
```

`-sF` посылает FIN, `-sN` — пакет без флагов, `-sX` — FIN|PSH|URG. По RFC 793 открытый порт должен такие пакеты игнорировать, а закрытый — отвечать RST. На практике стек Windows отвечает RST даже на «неправильные» флаги, поэтому все 100 портов попали в `closed`, а открытые `135` и `445` не найдены вообще. Для Windows эти методы бесполезны для поиска портов, но сам факт такой реакции — признак ОС Windows (на Linux-хосте открытые порты попали бы в `open|filtered`).

### Сравнение методов

- `-sT` и `-sS` не противоречат друг другу: одни и те же `135/tcp` и `445/tcp`; различается только причина пометки закрытых портов (`conn-refused` против `reset`).
- `-sA` подтверждает отсутствие фильтра: все 100 портов `unfiltered`, но открытых портов он не показывает.
- `-sF`, `-sN`, `-sX` на Windows не находят открытые порты — все порты `closed` из-за RST от стека Windows.
- `-sU` показывает `open|filtered` для 5 портов (123, 137, 500, 1900, 4500) — это неоднозначный результат UDP-сканирования.

## 2. Операционная система своей машины

```text
nmap -O -F 127.0.0.1        # 09-localhost-O.png
nmap -sV -F 127.0.0.1       # 10-localhost-sV.png
```

`nmap -O -F 127.0.0.1`:

```text
Not shown: 98 closed tcp ports (reset)
PORT     STATE SERVICE
135/tcp  open  msrpc
445/tcp  open  microsoft-ds
Device type: general purpose
Running: Microsoft Windows 11
OS CPE: cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 11 24H2 - 25H2
Network Distance: 0 hops
```

`nmap -sV -F 127.0.0.1`:

```text
Not shown: 98 closed tcp ports (reset)
PORT     STATE SERVICE       VERSION
135/tcp  open  msrpc         Microsoft Windows RPC
445/tcp  open  microsoft-ds?
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows
```

Пояснение: `-O` сравнивает отпечаток TCP/IP-стека с базой Nmap и даёт семейство и диапазон версий — `Microsoft Windows 11 24H2 - 25H2` (`Network Distance: 0 hops`, то есть это сама сканируемая машина). `-sV` определяет службы по их ответам: `135/tcp` — Microsoft Windows RPC, `445/tcp` — SMB (`microsoft-ds?` — версия не подтверждена), и подтверждает ОС семейства Windows. Вместе методы дают согласованный результат; открытые порты 135 и 445 — стандартные службы Windows.

## 3. Активные хосты в сети (без сканирования портов)

```text
nmap -sn 192.168.0.0/24      # 11-discovery.png
```

```text
Nmap scan report for 192.168.0.1
Host is up (0.015s latency).
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Nmap scan report for 192.168.0.177
Host is up (0.073s latency).
MAC Address: A8:8F:D9:DB:11:51 (Apple)
Nmap scan report for 192.168.0.140
Host is up.
Nmap done: 256 IP addresses (3 hosts up) scanned in 2.76 seconds
```

`-sn` выполняет только обнаружение хостов (ICMP echo, TCP ACK/SYN на 80/443, а в локальном сегменте — ARP), порты не сканируются. Поэтому для локальной сети видны MAC-адреса и производители.

Найдено 3 активных адреса из 256:

| Адрес | MAC | Производитель / что это |
|-------|-----|--------------------------|
| 192.168.0.1 | A8:E9:78:11:F9:90 | Huawei Device — шлюз (роутер) |
| 192.168.0.177 | A8:8F:D9:DB:11:51 | Apple — второе устройство в сети |
| 192.168.0.140 | — | собственный ПК (Wi-Fi, из `ipconfig`) |

## 4. Хост №1 — шлюз 192.168.0.1 разными методами

```text
nmap -sT -F 192.168.0.1                   # 12-gw-sT.png
nmap -sS -F 192.168.0.1                   # 13-gw-sS.png
nmap -sA -F 192.168.0.1                   # 14-gw-sA.png
nmap -sF -F 192.168.0.1                   # 15-gw-sF.png
nmap -sU --top-ports 20 192.168.0.1       # 16-gw-sU.png
nmap -sV -p 22,53,80,443 192.168.0.1      # 17-gw-sV.png
nmap -O -F 192.168.0.1                    # 18-gw-O.png
```

### 4.1 TCP connect (`-sT`) и SYN (`-sS`)

```text
PORT     STATE SERVICE
53/tcp   open  domain
80/tcp   open  http
443/tcp  open  https
```

- `-sT`: остальные `97 closed tcp ports (conn-refused)`;
- `-sS`: остальные `97 closed tcp ports (reset)`, MAC `A8:E9:78:11:F9:90 (Huawei Device)`.

Оба метода находят три открытых порта: DNS (53), HTTP (80) и HTTPS (443). Закрытые порты не отфильтрованы — хост на них отвечает (`conn-refused` / `reset`), то есть на пути к шлюзу нет фильтра, который молча отбрасывал бы SYN. Как и на localhost, `-sS` не завершает соединение и предпочтительнее для скрытности; `-sT` проще и не требует привилегий.

### 4.2 ACK (`-sA`)

```text
All 100 scanned ports on 192.168.0.1 are in ignored states.
Not shown: 100 unfiltered tcp ports (reset)
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
```

Как и на localhost, все 100 портов ответили RST на ACK-пакет → все `unfiltered`. Шлюз не скрывает порты межсетевым экраном на уровне TCP: он отвечает на пробы, а не дропает их. Открытые порты ACK-скан не показывает — для этого нужны `-sS`/`-sT`.

### 4.3 FIN (`-sF`)

```text
Not shown: 97 closed tcp ports (reset)
PORT     STATE         SERVICE
53/tcp   open|filtered domain
80/tcp   open|filtered http
443/tcp  open|filtered https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
```

На закрытые порты Linux-хост ответил RST (`closed`), а на открытые порты 53, 80, 443 не ответил ничего, поэтому они попали в `open|filtered`. Это ожидаемое поведение для не-Windows хоста по RFC 793 и косвенно подтверждает, что шлюз работает не на Windows. Результат `open|filtered` сам по себе не доказывает, что порт открыт, поэтому его надо сверять с `-sS`/`-sV`.

### 4.4 UDP (`-sU --top-ports 20`)

```text
Warning: 192.168.0.1 giving up on port because retransmission cap hit (1).

PORT      STATE          SERVICE
53/udp    open           domain
67/udp    open|filtered  dhcp
68/udp    open|filtered  dhcp
69/udp    open|filtered  tftp
123/udp   open|filtered  ntp
135/udp   open|filtered  msrpc
137/udp   closed         netbios-ns
138/udp   open|filtered  netbios-dgm
139/udp   closed         netbios-ssn
161/udp   open|filtered  snmp
162/udp   open|filtered  snmptrap
445/udp   closed         microsoft-ds
500/udp   closed         isakmp
514/udp   open|filtered  syslog
520/udp   open|filtered  route
631/udp   closed         ipp
1434/udp  open|filtered  ms-sql-m
1900/udp  open|filtered  upnp
4500/udp  open|filtered  nat-t-ike
49152/udp open|filtered  unknown
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
```

- `53/udp open` — DNS-сервер шлюза ответил на пробу, поэтому порт точно открыт;
- `closed` (137, 139, 445, 500, 631) — пришёл ICMP «порт недостижим»;
- остальные — `open|filtered`: ответа нет, что для UDP неоднозначно. DHCP (67/68), NTP (123), SNMP (161), UPnP (1900), NAT-T (4500) для роутера выглядят логично, но доопределять их нужно `-sV` или ручной проверкой.

Предупреждение `giving up on port because retransmission cap hit (1)` означает, что Nmap перестал повторять запросы к порту после исчерпания лимита ретрансляций; состояние такого порта остаётся неопределённым.

### 4.5 Определение версий (`-sV`)

```text
PORT     STATE  SERVICE    VERSION
22/tcp   closed ssh
53/tcp   open   tcpwrapped
80/tcp   open   http       Huawei router http admin
443/tcp  open   ssl/http   Huawei router http admin
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Service Info: Device: router
```

`22/tcp` закрыт, `53/tcp` открыт, но сервис не раскрывается (`tcpwrapped` — соединение принимается, но Nmap не получил баннера). На 80 и 443 Nmap определил веб-интерфейс `Huawei router http admin`, на 443 — HTTPS-вариант того же интерфейса. MAC-адрес и OUI производителя подтверждают: это Huawei. Вместе с `Service Info: Device: router` устройство определяется как роутер Huawei.

### 4.6 Определение ОС (`-O`)

```text
Not shown: 97 closed tcp ports (reset)
PORT     STATE SERVICE
53/tcp   open  domain
80/tcp   open  http
443/tcp  open  https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Device type: switch
Running: Netgear embedded, Linux 3.X
OS CPE: cpe:/o:linux:linux_kernel:3.18.24
OS details: Netgear GS108Tv3, GS110Tv3, or GS308T switch (Linux 3.18.24)
Network Distance: 1 hop
```

`-O` отнёс устройство к коммутаторам Netgear с встроенным Linux 3.18.24 и типом `switch`. Это противоречит данным `-sV` (`Huawei router http admin`, `Device: router`) и MAC-адресу Huawei. Объяснение: `-O` сравнивает поведение TCP/IP-стека с базой отпечатков; у встроенных устройств небольшой набор открытых портов (53, 80, 443), и отпечаток стека может совпасть с чужой записью. Более надёжны здесь прямые признаки: MAC OUI `Huawei Device` и HTTP-идентификация `Huawei router http admin`. Поэтому реальное устройство — роутер Huawei, а вердикт `-O` следует считать неточным (`Network Distance: 1 hop` только подтверждает, что шлюз в одном переходе от сканера).

### Сравнение методов на шлюзе

- `-sT` и `-sS` совпали: открыты 53, 80, 443; закрытые порты отвечают `conn-refused`/`reset`, а не молчат — фильтрации на пути нет.
- `-sA` подтвердил отсутствие TCP-фильтра: все 100 портов `unfiltered`.
- `-sF` на Linux-хосте дал `open|filtered` для открытых портов и `closed` для закрытых — в отличие от Windows, где FIN-сканирование показывает всё `closed`.
- `-sU` нашёл открытый DNS `53/udp`; большая часть топа UDP осталась `open|filtered` из-за отсутствия ответа.
- `-sV` дал самую полезную прикладную информацию: веб-интерфейс Huawei на 80/443 и `tcpwrapped` на 53.
- `-O` ошибся с вендором (Netgear вместо Huawei) — на встроенных устройствах его надо проверять другими признаками.

## 5. Хосты №2–5

В домашней сети найдено только три активных адреса (п. 3): шлюз `192.168.0.1`, ПК `192.168.0.140` и устройство `192.168.0.177` (Apple). Полноценно выполнить п. 5 для четырёх хостов №2–5 в этой сети невозможно — не хватает адресов. Хост №2 (`192.168.0.177`) и, при необходимости, сеть лаборатории будут добавлены во второй части скриншотов.

## Вывод

Nmap 7.993 на Windows 11 корректно отработал по localhost и домашней сети `192.168.0.0/24`. На localhost открыты `135/tcp` (RPC) и `445/tcp` (SMB); `-sT` и `-sS` дают одинаковый результат, ACK показывает отсутствие фильтра, а FIN/NULL/XMAS на Windows бесполезны — стек отвечает RST на все 100 портов. ОС своей машины определена как `Microsoft Windows 11 24H2 - 25H2` (`cpe:/o:microsoft:windows_11`), `-sV` это подтверждает. В сети активны три хоста: шлюз Huawei, устройство Apple и свой ПК. У шлюза открыты `53/tcp` (DNS), `80/tcp` и `443/tcp` (веб-интерфейс Huawei), `53/udp` (DNS); TCP-фильтра нет (ACK — все `unfiltered`), `-sV` видит роутер Huawei, а `-O` ошибочно указывает коммутатор Netgear/Linux. Сравнение методов показало: для TCP лучше всего подходят `-sS`/`-sT`, для скрытной проверки открытых портов на Linux — `-sF` (но с неоднозначностью `open|filtered`), ACK — только для проверки фильтра, UDP всегда даёт много `open|filtered`, а `-sV` и `-O` дают наиболее полную картину, если перепроверять их выводы.
