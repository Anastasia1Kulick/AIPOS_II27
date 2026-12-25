# ЛАБОРАТОРНАЯ РАБОТА №8

## Утилита для сканирования и исследования безопасности сети NMAP

**Вариант:** 9

**Цель работы:** изучение и практическое применение утилиты для сканирования и исследования безопасности сети nmap.

---

## Сведения о стенде и обозначения

| Параметр | Значение |
|---|---|
| Инструмент | Nmap 7.993 (`Platform: i686-pc-windows-windows`) |
| ОС сканирующей машины | Microsoft Windows 11 24H2–25H2 |
| Рабочая станция | `192.168.0.140/24`, шлюз `192.168.0.1` (Huawei Device, MAC `A8:E9:78:11:F9:90`) |
| Дополнительные интерфейсы | Hyper-V vEthernet (Default Switch) — `172.17.64.1/20`; Radmin VPN — `26.118.111.176/8`, шлюз `26.0.0.1` |
| Исследуемая сеть | `192.168.0.0/24` (Wi-Fi) |

Все результаты ниже получены при реальном выполнении команд в терминале Windows; вывод Nmap скопирован в отчёт без изменений (удалены только служебные приглашения командной строки). В методичке используется устаревшее обозначение `-P0`; в Nmap 7.993 эта опция называется `-Pn` и означает отказ от предварительного ping-опроса. Для UDP-сканирования и сканирования фильтруемых узлов применялись ограничения времени (`--host-timeout`, `--max-retries`), чтобы сканирование завершалось за разумное время.

Состояния портов в Nmap:

- `open` — порт принимает соединения (служба прослушивает порт);
- `closed` — порт закрыт, но хост отвечает (например, пакетом RST) и средства защиты не мешают определить состояние;
- `filtered` — пакеты блокируются межсетевым экраном/фильтром или хост не отвечает, состояние определить нельзя;
- `unfiltered` — порт доступен для пакетов (в ACK-сканировании означает, что пришёл RST); при этом неизвестно, открыт порт или закрыт;
- `open|filtered` — нельзя отличить открытый порт от фильтруемого (нет ответа на запрос).

---

## 1. Сканирование localhost (127.0.0.1) разными методами

### 1.1 TCP SYN-сканирование (`-sS`)

**Команда:** `nmap -sS -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00052s latency).
Not shown: 1021 closed tcp ports (reset)
PORT    STATE    SERVICE
135/tcp open     msrpc
137/tcp filtered netbios-ns
445/tcp open     microsoft-ds

Nmap done: 1 IP address (1 host up) scanned in 1.82 seconds
```

**Пояснение.** Полуоткрытое сканирование: Nmap отправляет SYN-пакет и не устанавливает полное TCP-соединение. Получены открытые порты `135/tcp` (msrpc, Microsoft Windows RPC) и `445/tcp` (microsoft-ds, SMB), порт `137/tcp` (netbios-ns) — `filtered` (не отвечает, блокируется фильтрацией Windows), остальные 1021 порт — `closed` (на SYN пришёл RST). Метод требует прав на формирование сырых пакетов, но является одним из самых точных и менее заметных, чем полное соединение.

### 1.2 TCP connect-сканирование (`-sT`)

**Команда:** `nmap -sT -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00091s latency).
Not shown: 1021 closed tcp ports (conn-refused)
PORT    STATE    SERVICE
135/tcp open     msrpc
137/tcp filtered netbios-ns
445/tcp open     microsoft-ds

Nmap done: 1 IP address (1 host up) scanned in 0.69 seconds
```

**Пояснение.** Используется системный вызов `connect()`, полное TCP-соединение устанавливается и сразу закрывается. Результат совпадает с SYN-сканированием: `135/tcp open`, `137/tcp filtered`, `445/tcp open`, остальные порты `closed` (в выводе — `conn-refused`, то есть отказ в соединении). Метод не требует привилегий, но легко фиксируется журналами целевого хоста.

### 1.3 FIN-, Xmas Tree- и NULL-сканирование (`-sF`, `-sX`, `-sN`)

**Команда:** `nmap -sF -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0013s latency).
Not shown: 1023 closed tcp ports (reset)
PORT    STATE         SERVICE
137/tcp open|filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.81 seconds
```

**Команда:** `nmap -sX -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00088s latency).
Not shown: 1023 closed tcp ports (reset)
PORT    STATE         SERVICE
137/tcp open|filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.81 seconds
```

**Команда:** `nmap -sN -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00029s latency).
Not shown: 1023 closed tcp ports (reset)
PORT    STATE         SERVICE
137/tcp open|filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.80 seconds
```

**Пояснение.** По RFC 793 открытый порт должен игнорировать пакеты FIN, FIN|PSH|URG (Xmas) и пакет без флагов (NULL), а закрытый — отвечать RST. Однако стек Windows отклоняется от RFC 793 и отвечает RST даже на открытые порты, поэтому `135/tcp` и `445/tcp` в этих сканированиях отображаются как `closed`. Единственный порт, не ответивший на пробы, — `137/tcp`; он попал в состояние `open|filtered` (его блокирует фильтр). Таким образом, на Windows данные методы не позволяют выявить открытые порты, но по характерному результату можно предположить Windows-стек.

### 1.4 ACK-сканирование (`-sA`) и TCP Window (`-sW`)

**Команда:** `nmap -sA -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00040s latency).
Not shown: 1023 unfiltered tcp ports (reset)
PORT    STATE    SERVICE
137/tcp filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.76 seconds
```

**Команда:** `nmap -sW -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0014s latency).
Not shown: 1023 closed tcp ports (reset)
PORT    STATE    SERVICE
137/tcp filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.78 seconds
```

**Пояснение.** ACK-сканирование никогда не показывает открытые порты: RST-ответ означает `unfiltered`, отсутствие ответа — `filtered`. Получено 1023 `unfiltered` порта (на ACK пришёл RST) и `137/tcp filtered` (ответа нет, порт блокируется). Это показывает, что на localhost есть фильтрация только по порту NetBIOS name service (137/tcp), а в целом правила не блокируют ACK-пакеты. Метод `-sW` анализирует размер окна в RST-пакете: 1023 порта классифицированы как `closed`, `137/tcp` — `filtered`; открытые порты этим методом здесь не выявляются.

### 1.5 UDP-сканирование (`-sU`)

**Команда:** `nmap -sU --top-ports 50 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00036s latency).
Not shown: 45 closed udp ports (port-unreach)
PORT     STATE         SERVICE
137/udp  open|filtered netbios-ns
500/udp  open|filtered isakmp
1900/udp open|filtered upnp
4500/udp open|filtered nat-t-ike
5353/udp open|filtered zeroconf

Nmap done: 1 IP address (1 host up) scanned in 1.87 seconds
```

**Пояснение.** Проверены 50 наиболее часто используемых UDP-портов. 45 портов ответили ICMP «port unreachable» и определены как `closed`. Пять портов (`137/udp netbios-ns`, `500/udp isakmp`, `1900/udp upnp`, `4500/udp nat-t-ike`, `5353/udp zeroconf`) не дали ответа и получили состояние `open|filtered`: порт может быть открыт, но служба не отвечает на пустой UDP-пакет, либо пакеты блокируются межсетевым экраном. Для уточнения требовалось бы определение версий или дополнительные UDP-пробы.

### 1.6 Полное TCP-сканирование всех портов (1–65535)

Дополнительно выполнено SYN-сканирование всего диапазона TCP-портов, чтобы получить полный список открытых портов, а не только порты 1–1024.

**Команда:** `nmap -sS -p- -T4 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00040s latency).
Not shown: 65518 closed tcp ports (reset)
PORT      STATE    SERVICE
135/tcp   open     msrpc
137/tcp   filtered netbios-ns
445/tcp   open     microsoft-ds
2179/tcp  open     vmrdp
5040/tcp  open     unknown
5354/tcp  open     mdnsresponder
10674/tcp open     unknown
24830/tcp open     unknown
28894/tcp open     unknown
30994/tcp open     unknown
49664/tcp open     unknown
49665/tcp open     unknown
49666/tcp open     unknown
49667/tcp open     unknown
49668/tcp open     unknown
49670/tcp open     unknown
52396/tcp open     unknown

Nmap done: 1 IP address (1 host up) scanned in 6.85 seconds
```

**Пояснение.** Помимо `135/tcp` и `445/tcp`, обнаружены открытые порты `2179/tcp` (vmrdp), `5040/tcp`, `5354/tcp` (mdnsresponder), `10674/tcp`, `24830/tcp`, `28894/tcp`, `30994/tcp`, динамические RPC-порты `49664–49668`, `49670/tcp` и `52396/tcp`. Порт `137/tcp` остаётся `filtered`, 65518 портов — `closed`. Многие высокие порты являются динамическими: при повторном сканировании часть из них (например, `30994/tcp`, `52396/tcp` во время проверки версий) уже была закрыта, что нормально для временно выделяемых RPC-портов Windows.

### 1.7 Определение версий служб на localhost (`-sV`)

**Команда:** `nmap -sT -sV -p 135,445 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00s latency).

PORT    STATE SERVICE       VERSION
135/tcp open  msrpc         Microsoft Windows RPC
445/tcp open  microsoft-ds?
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 6.93 seconds
```

**Пояснение.** Для открытого порта `135/tcp` определена служба `msrpc` — Microsoft Windows RPC; для `445/tcp` — `microsoft-ds?` (SMB; точная версия службы не определена, вопросительный знак означает неуверенное распознавание). В строке `Service Info` Nmap определил ОС `Windows` и CPE `cpe:/o:microsoft:windows`. Дополнительное сканирование версий по полному списку открытых портов показало `2179/tcp vmrdp?`, `5354/tcp mdnsresponder?`, а для ряда динамических портов (`24830`, `28894`) версия не распознана (порты вернули HTTP-подобные ответы, но однозначного шаблона нет).

### 1.8 Сравнение методов сканирования localhost

| Метод | Команда | Результат для 127.0.0.1 | Вывод |
|---|---|---|---|
| TCP SYN | `nmap -sS -p 1-1024 127.0.0.1` | `135, 445 open`; `137 filtered`; 1021 `closed` | Наиболее точный и относительно скрытный метод для TCP; не устанавливает полное соединение |
| TCP connect | `nmap -sT -p 1-1024 127.0.0.1` | `135, 445 open`; `137 filtered`; 1021 `closed` | Результат тот же, привилегии не нужны, но соединения заметны в журналах |
| FIN | `nmap -sF -p 1-1024 127.0.0.1` | `137 open\|filtered`; `135, 445 closed`; 1023 `closed` | На Windows не работает по RFC 793: открытые порты выглядят закрытыми |
| Xmas Tree | `nmap -sX -p 1-1024 127.0.0.1` | `137 open\|filtered`; `135, 445 closed`; 1023 `closed` | Аналогично FIN-сканированию; для Windows неинформативно |
| NULL | `nmap -sN -p 1-1024 127.0.0.1` | `137 open\|filtered`; `135, 445 closed`; 1023 `closed` | Аналогично FIN/Xmas; подтверждает поведение Windows-стека |
| ACK | `nmap -sA -p 1-1024 127.0.0.1` | 1023 `unfiltered`; `137 filtered` | Показывает правила фильтрации (блокируется только 137/tcp), но не открытые порты |
| TCP Window | `nmap -sW -p 1-1024 127.0.0.1` | 1023 `closed`; `137 filtered` | Открытые порты не выявляет, информативность низкая |
| UDP | `nmap -sU --top-ports 50 127.0.0.1` | 45 `closed`; `137, 500, 1900, 4500, 5353 open\|filtered` | UDP-порты требуют дополнительной проверки: состояние `open\|filtered` неоднозначно |
| Версии служб | `nmap -sT -sV -p 135,445 127.0.0.1` | `135 Microsoft Windows RPC`; `445 microsoft-ds?`; OS: Windows | Позволяет связать открытые порты со службами и ОС |
| SYN, все порты | `nmap -sS -p- -T4 127.0.0.1` | 16 `open`, `137 filtered`, 65518 `closed` | Даёт полный перечень открытых TCP-портов, включая динамические |

**Вывод по п. 1.** Для TCP наиболее информативны SYN- и connect-сканирование (одинаковый результат); SYN предпочтительнее для скрытности. FIN/Xmas/NULL на Windows неэффективны. ACK-сканирование полезно для оценки фильтрации и выявило блокировку `137/tcp`. UDP-сканирование выявило пять `open|filtered` портов, но без дополнительного определения версий их состояние остаётся неоднозначным.

---

## 2. Определение операционной системы localhost

**Команда:** `nmap -O --osscan-guess -p 135,445,80 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0014s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp open   msrpc
445/tcp open   microsoft-ds
Device type: general purpose
Running: Microsoft Windows 11
OS CPE: cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 11 24H2 - 25H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 1.64 seconds
```

**Пояснение.** Для определения ОС использовался метод снятия отпечатка стека TCP/IP (`-O`): Nmap анализирует реакции на серию тестов (закон изменения ISN — Tseq, SYN-пакет с опциями — T1, NULL-пакет — T2, SYN|FIN|PSH|URG — T3, ACK на открытый и закрытый порты — T4–T6, FIN|PSH|URG на закрытый порт — T7, ICMP-ответы — IE/U1) и сравнивает отпечаток с базой. Для теста нужны хотя бы один открытый и один закрытый порт: использованы открытые `135/tcp`, `445/tcp` и закрытый `80/tcp`. Опция `--osscan-guess` разрешает агрессивное угадывание при неполном совпадении. Результат: `Device type: general purpose`, `Running: Microsoft Windows 11`, `OS CPE: cpe:/o:microsoft:windows_11`, `OS details: Microsoft Windows 11 24H2 - 25H2`, `Network Distance: 0 hops` (сканирование loopback). Результат совпадает с реальной ОС машины.

---

## 3. Поиск активных хостов в сети лаборатории без сканирования портов

**Команда:** `nmap -sn 192.168.0.0/24` (устаревший синоним из методички — `-sP`)

Первый запуск (при включённом мобильном устройстве):

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:06 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0029s latency).
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Nmap scan report for 192.168.0.177
Host is up (0.018s latency).
MAC Address: A8:8F:D9:DB:11:51 (Apple)
Nmap scan report for 192.168.0.140
Host is up.
Nmap done: 256 IP addresses (3 hosts up) scanned in 3.54 seconds
```

Повторный запуск (когда устройство Apple уже ушло в спящий режим):

**Команда:** `nmap -sn 192.168.0.0/24`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:17 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0036s latency).
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Nmap scan report for 192.168.0.140
Host is up.
Nmap done: 256 IP addresses (2 hosts up) scanned in 3.52 seconds
```

**Пояснение.** Опция `-sn` (ранее `-sP`) выполняет только ping-опрос (ICMP echo, TCP ACK/SYN и ARP для локального сегмента) и не сканирует порты. В сети `192.168.0.0/24` обнаружены:

- `192.168.0.1` — шлюз/маршрутизатор Huawei (MAC `A8:E9:78:11:F9:90`);
- `192.168.0.140` — сама рабочая станция (локальный адрес, MAC не выводится);
- `192.168.0.177` — мобильное устройство Apple (MAC `A8:8F:D9:DB:11:51`), которое периодически уходит в спящий режим и пропадает из результатов ping-сканирования.

Дополнительно, когда устройство `192.168.0.177` было активно, прямое SYN-сканирование показало, что все 1000 проверенных портов закрыты:

**Команда:** `nmap -sS -Pn -p 1-1000 -T4 192.168.0.177`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:07 +0300
Nmap scan report for 192.168.0.177
Host is up (0.016s latency).
All 1000 scanned ports on 192.168.0.177 are in ignored states.
Not shown: 1000 closed tcp ports (reset)
MAC Address: A8:8F:D9:DB:11:51 (Apple)

Nmap done: 1 IP address (1 host up) scanned in 1.43 seconds
```

---

## 4. Сканирование хоста №1 (192.168.0.1) разными методами

Хост №1 — основной шлюз лабораторной сети, маршрутизатор Huawei (`192.168.0.1`, MAC `A8:E9:78:11:F9:90`).

### 4.1 TCP SYN-сканирование (`-sS`)

**Команда:** `nmap -sS -p 1-1024 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0057s latency).
Not shown: 1021 closed tcp ports (reset)
PORT    STATE SERVICE
53/tcp  open  domain
80/tcp  open  http
443/tcp open  https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 1.38 seconds
```

**Пояснение.** Открыты порты `53/tcp` (domain), `80/tcp` (http), `443/tcp` (https); 1021 порт закрыт. MAC-адрес указывает на устройство Huawei. Порт 53/tcp — DNS-служба маршрутизатора, 80 и 443 — веб-интерфейс администратора.

### 4.2 TCP connect-сканирование (`-sT`)

**Команда:** `nmap -sT -p 1-1024 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.013s latency).
Not shown: 1021 closed tcp ports (conn-refused)
PORT    STATE SERVICE
53/tcp  open  domain
80/tcp  open  http
443/tcp open  https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 1.42 seconds
```

**Пояснение.** Результат полностью совпадает с SYN-сканированием: открыты `53/tcp`, `80/tcp`, `443/tcp`, остальные 1021 порт закрыты (в выводе причина `conn-refused` вместо `reset`). Метод устанавливает полное соединение и потому более заметен для средств обнаружения.

### 4.3 FIN-, Xmas Tree- и NULL-сканирование

**Команда:** `nmap -sF -p 1-1024 -T4 --host-timeout 90s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0045s latency).
Not shown: 1021 closed tcp ports (reset)
PORT    STATE         SERVICE
53/tcp  open|filtered domain
80/tcp  open|filtered http
443/tcp open|filtered https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 2.34 seconds
```

**Команда:** `nmap -sX -p 1-1024 -T4 --host-timeout 90s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0030s latency).
Not shown: 1021 closed tcp ports (reset)
PORT    STATE         SERVICE
53/tcp  open|filtered domain
80/tcp  open|filtered http
443/tcp open|filtered https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 2.38 seconds
```

**Команда:** `nmap -sN -p 1-1024 -T4 --host-timeout 90s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.059s latency).
Not shown: 1021 closed tcp ports (reset)
PORT    STATE         SERVICE
53/tcp  open|filtered domain
80/tcp  open|filtered http
443/tcp open|filtered https
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 2.47 seconds
```

**Пояснение.** Все три метода дают одинаковый результат: `53/tcp`, `80/tcp`, `443/tcp` — `open|filtered`, остальные 1021 порт — `closed`. В отличие от Windows-машины, встроенный стек маршрутизатора ведёт себя по RFC 793: на закрытые порты отвечает RST (`closed`), а на открытые не отвечает на FIN/Xmas/NULL-пробы (`open|filtered`). Методы позволяют обходить некоторые простые stateless-фильтры, но не отличают открытый порт от фильтруемого; для точного определения нужен SYN-скан.

### 4.4 ACK-сканирование (`-sA`) и TCP Window (`-sW`)

**Команда:** `nmap -sA -p 1-1024 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0071s latency).
All 1024 scanned ports on 192.168.0.1 are in ignored states.
Not shown: 1024 unfiltered tcp ports (reset)
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 1.28 seconds
```

**Команда:** `nmap -sW -p 1-1024 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0031s latency).
All 1024 scanned ports on 192.168.0.1 are in ignored states.
Not shown: 1024 closed tcp ports (reset)
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 2.28 seconds
```

**Пояснение.** ACK-сканирование показало все 1024 порта `unfiltered`: на каждый ACK-пакет маршрутизатор ответил RST. Это означает отсутствие фильтрации ACK-пакетов (нет stateful-правил, блокирующих ACK) и принципиальную невозможность определить открытые порты методом `-sA`. Метод `-sW` также не выявил открытых портов: для всех 1024 портов получен RST с ненулевым размером окна, поэтому они отнесены к `closed`.

### 4.5 UDP-сканирование (`-sU`)

**Команда:** `nmap -sU -Pn --top-ports 20 -T4 --host-timeout 40s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0051s latency).

PORT      STATE         SERVICE
53/udp    open          domain
67/udp    open|filtered dhcps
68/udp    open|filtered dhcpc
69/udp    closed        tftp
123/udp   open|filtered ntp
135/udp   closed        msrpc
137/udp   closed        netbios-ns
138/udp   closed        netbios-dgm
139/udp   closed        netbios-ssn
161/udp   open|filtered snmp
162/udp   closed        snmptrap
445/udp   closed        microsoft-ds
500/udp   closed        isakmp
514/udp   open|filtered syslog
520/udp   open|filtered route
631/udp   open|filtered ipp
1434/udp  closed        ms-sql-m
1900/udp  closed        upnp
4500/udp  closed        nat-t-ike
49152/udp closed        unknown
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 8.02 seconds
```

**Пояснение.** Открыт `53/udp domain` — DNS-служба роутера (ожидаемо для шлюза). Порты `67/udp dhcps`, `68/udp dhcpc`, `123/udp ntp`, `161/udp snmp`, `514/udp syslog`, `520/udp route`, `631/udp ipp` получили `open|filtered` (ответа нет: служба может быть открыта, но не отвечать на пустую UDP-пробу, либо порт фильтруется). Остальные проверенные порты (`69, 135, 137, 138, 139, 162, 445, 500, 1434, 1900, 4500, 49152`) — `closed`. UDP-сканирование зависит от прихода ICMP «port unreachable», которые маршрутизатор может ограничивать, поэтому состояния `open|filtered` и `closed` при повторных запусках могут меняться (в частности, при одном из первых запусков больше портов отображались как `open|filtered`).

### 4.6 Определение версий служб и ОС хоста №1

**Команда:** `nmap -sS -sV -O --osscan-guess -Pn -p 53,80,443,135,445,8080 --host-timeout 120s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0083s latency).

PORT     STATE  SERVICE      VERSION
53/tcp   open   tcpwrapped
80/tcp   open   http         Huawei router http admin
135/tcp  closed msrpc
443/tcp  open   ssl/http     Huawei router http admin
445/tcp  closed microsoft-ds
8080/tcp closed http-proxy
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)
Device type: switch
Running: Netgear embedded, Linux 3.X
OS CPE: cpe:/o:linux:linux_kernel:3.18.24
OS details: Netgear GS108Tv3, GS110Tv3, or GS308T switch (Linux 3.18.24)
Network Distance: 1 hop
Service Info: Device: router

OS and Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 21.45 seconds
```

**Пояснение.** Nmap определил:

- `53/tcp` — `tcpwrapped` (соединение принимается и сразу закрывается, баннер не получен; часто так выглядит TCP-DNS или фильтрация, пропускающая только определённые запросы);
- `80/tcp` и `443/tcp` — `http Huawei router http admin` и `ssl/http Huawei router http admin`, то есть веб-интерфейс управления роутером Huawei (HTTP и HTTPS);
- порты `135`, `445`, `8080` закрыты.

`Service Info: Device: router` подтверждает назначение устройства. Определение ОС дало `Device type: switch`, `Running: Netgear embedded, Linux 3.X`, `OS details: Netgear GS108Tv3, GS110Tv3, or GS308T switch (Linux 3.18.24)`. Это обобщённый отпечаток встроенного Linux-стека: Nmap сопоставил сигнатуры со стека Netgear, хотя реальный производитель — Huawei (по MAC и HTTP-баннеру). Достоверный вывод: устройство работает под управлением встроенной Linux-прошивки; точная модель по отпечатку не определяется. Открытый веб-интерфейс администратора — потенциальная цель для подбора пароля, поэтому важно сменить заводской пароль и ограничить доступ к административной панели.

### 4.7 Сканирование IP-протоколов (`-sO`)

**Команда:** `nmap -sO -Pn -p 1,6,17,41,47,50,51,58,132 -T4 --max-retries 1 --host-timeout 45s 192.168.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:12 +0300
Nmap scan report for 192.168.0.1
Host is up (0.0035s latency).

PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
41       open|filtered ipv6
47       open|filtered gre
50       closed        esp
51       closed        ah
58       closed        ipv6-icmp
132      closed        sctp
MAC Address: A8:E9:78:11:F9:90 (Huawei Device)

Nmap done: 1 IP address (1 host up) scanned in 2.12 seconds
```

**Пояснение.** Метод `-sO` отправляет IP-пакеты с указанным номером протокола и анализирует ответы (ICMP «protocol unreachable» означает, что протокол не поддерживается):

- `1 icmp`, `6 tcp`, `17 udp` — `open` (поддерживаются и отвечают);
- `41 ipv6`, `47 gre` — `open|filtered` (ответа нет, нельзя подтвердить поддержку);
- `50 esp`, `51 ah`, `58 ipv6-icmp`, `132 sctp` — `closed` (хост вернул сообщение о недоступности протокола, протоколы не поддерживаются/не используются).

Полное сканирование всех 255 протоколов на маршрутизаторе не завершилось за 60 с (`Skipping host due to host timeout`), поэтому проверен представительный набор ключевых протоколов. Практически подтверждены базовые протоколы ICMP, TCP, UDP; остальные либо не поддерживаются, либо не ответили.

### 4.8 Сравнение результатов по хосту №1

| Метод | Команда (сокращённо) | Результат | Пояснение |
|---|---|---|---|
| TCP SYN | `nmap -sS -p 1-1024 192.168.0.1` | `53, 80, 443 open`; 1021 `closed` | Точное определение открытых портов |
| TCP connect | `nmap -sT -p 1-1024 192.168.0.1` | `53, 80, 443 open`; 1021 `closed` | Совпадает с SYN, но заметнее |
| FIN / Xmas / NULL | `nmap -sF / -sX / -sN -p 1-1024 192.168.0.1` | `53, 80, 443 open\|filtered`; 1021 `closed` | Обходит простые stateless-фильтры, но не отделяет open от filtered |
| ACK | `nmap -sA -p 1-1024 192.168.0.1` | 1024 `unfiltered` | Фильтрация ACK отсутствует; открытые порты не показываются |
| TCP Window | `nmap -sW -p 1-1024 192.168.0.1` | 1024 `closed` | Неинформативно: RST с ненулевым окном |
| UDP | `nmap -sU --top-ports 20 192.168.0.1` | `53/udp open`; ещё 7 портов `open\|filtered`; остальные `closed` | Подтверждена DNS-служба; часть UDP-портов неоднозначна |
| Версии + ОС | `nmap -sS -sV -O --osscan-guess ... 192.168.0.1` | `80/443 — Huawei router http admin`; `53/tcp tcpwrapped`; ОС — встроенный Linux (шаблон Netgear) | Выявлен веб-интерфейс администратора; ОС — приблизительно |
| IP-протоколы | `nmap -sO -p 1,6,17,41,47,50,51,58,132 192.168.0.1` | ICMP, TCP, UDP — `open`; GRE, IPv6 — `open\|filtered`; ESP, AH, IPv6-ICMP, SCTP — `closed` | Подтверждены базовые протоколы, остальные не поддерживаются/не ответили |

**Вывод по хосту №1.** Маршрутизатор Huawei предоставляет сервисы DNS (`53/tcp`, `53/udp`), веб-администрирование (`80/tcp`, `443/tcp`) и ряд UDP-служб, часть из которых неоднозначна (`open|filtered`). SYN- и connect-сканирование дают одинаковый и наиболее полный результат; FIN/Xmas/NULL подтверждают открытые порты как `open|filtered`, но требуют уточнения; ACK-сканирование показывает отсутствие фильтрации ACK-пакетов; определение ОС даёт обобщённый отпечаток встроенного Linux. Для снижения заметности сканирования применимы SYN-сканирование с замедлением (`-T2`, `--scan-delay`), фрагментация (`-f`) и ложные хосты (`-D`), а для обхода stateless-фильтров — FIN/Xmas/NULL с последующим уточнением.

---

## 5. Анализ хостов №2–5

В сети `192.168.0.0/24` постоянно доступны шлюз `192.168.0.1` (хост №1), рабочая станция `192.168.0.140` и её виртуальные интерфейсы. Мобильное устройство `192.168.0.177` (Apple) периодически уходит в спящий режим, поэтому для стабильного выполнения четырёх однотипных исследований в качестве хостов №2–5 выбраны следующие узлы стенда:

| № | IP-адрес | Назначение |
|---|---|---|
| 2 | `192.168.0.140` | Рабочая станция, Wi-Fi-интерфейс |
| 3 | `172.17.64.1` | Hyper-V vEthernet (Default Switch) |
| 4 | `26.0.0.1` | Radmin VPN, виртуальный шлюз (фильтруемый узел) |
| 5 | `127.0.0.1` | localhost (петлевой интерфейс) |

Хосты №2, №3 и №5 фактически относятся к одной рабочей станции (разные её интерфейсы), поэтому у них совпадают ОС и набор служб; это видно и по `Network Distance: 0 hops` при определении ОС. Хост №4 — виртуальный шлюз Radmin VPN, демонстрирующий поведение полностью фильтруемого узла.

### 5.1 Хост №2 — 192.168.0.140 (рабочая станция, Wi-Fi)

#### 5.1.1 Проверка наличия межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -Pn -p 1-1024 -T4 --host-timeout 60s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 192.168.0.140
Host is up (0.00056s latency).
Not shown: 1023 unfiltered tcp ports (reset)
PORT    STATE    SERVICE
137/tcp filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 2.38 seconds
```

**Пояснение.** 1023 порта `unfiltered` (на ACK пришёл RST), а `137/tcp netbios-ns` — `filtered` (ответа нет). Следовательно, на хосте включён межсетевой экран (Windows Defender Firewall), который отбрасывает входящие пакеты на порт 137/tcp, но не блокирует остальные порты (они отвечают RST). Хост защищён межсетевым экраном частично: фильтруется NetBIOS name service, остальные порты доступны для проверки и, если служба запущена, могут быть открыты.

#### 5.1.2 Определение поддерживаемых протоколов (`-sO`)

**Команда:** `nmap -sO -Pn -p 1,6,17,41,47,50,51,58,132 -T4 --max-retries 1 --host-timeout 45s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:15 +0300
Nmap scan report for 192.168.0.140
Host is up (0.00041s latency).

PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
41       open|filtered ipv6
47       closed        gre
50       open|filtered esp
51       open|filtered ah
58       open|filtered ipv6-icmp
132      closed        sctp

Nmap done: 1 IP address (1 host up) scanned in 2.21 seconds
```

**Пояснение.** Подтверждены поддерживаемые протоколы `1 icmp`, `6 tcp`, `17 udp` (состояние `open`). Протоколы `47 gre` и `132 sctp` — `closed` (хост вернул сообщение о недоступности протокола). Протоколы `41 ipv6`, `50 esp`, `51 ah`, `58 ipv6-icmp` — `open|filtered`: ответа на пробы нет, поэтому нельзя однозначно сказать, поддерживаются ли они (для Windows характерно отсутствие ответов на часть служебных протоколов). Итог: достоверно поддерживаются ICMP, TCP и UDP; остальные не подтверждены.

#### 5.1.3 Сканирование портов, версии служб и выбор метода

**Полное TCP SYN-сканирование:** `nmap -sS -Pn -p- -T4 --host-timeout 120s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 192.168.0.140
Host is up (0.00030s latency).
Not shown: 65523 closed tcp ports (reset)
PORT      STATE    SERVICE
135/tcp   open     msrpc
137/tcp   filtered netbios-ns
139/tcp   open     netbios-ssn
445/tcp   open     microsoft-ds
2179/tcp  open     vmrdp
5040/tcp  open     unknown
49664/tcp open     unknown
49665/tcp open     unknown
49666/tcp open     unknown
49667/tcp open     unknown
49668/tcp open     unknown
49670/tcp open     unknown

Nmap done: 1 IP address (1 host up) scanned in 8.13 seconds
```

**Определение версий служб:** `nmap -sT -sV -p 135,139,445,5357 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 192.168.0.140
Host is up (0.00076s latency).

PORT     STATE  SERVICE       VERSION
135/tcp  open   msrpc         Microsoft Windows RPC
139/tcp  open   netbios-ssn   Microsoft Windows netbios-ssn
445/tcp  open   microsoft-ds?
5357/tcp closed wsdapi
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 7.43 seconds
```

**Проверка FIN-сканирования:** `nmap -sF -Pn -p 135,139,445,80 -T4 --host-timeout 45s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:15 +0300
Nmap scan report for 192.168.0.140
Host is up (0.00067s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp closed msrpc
139/tcp closed netbios-ssn
445/tcp closed microsoft-ds

Nmap done: 1 IP address (1 host up) scanned in 1.00 seconds
```

**RPC-сканирование:** `nmap -sR -Pn -p 135 192.168.0.140`

```text
WARNING: -sR is now an alias for -sV and activates version detection as well as RPC scan.
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:15 +0300
Nmap scan report for 192.168.0.140
Host is up (0.0010s latency).

PORT    STATE SERVICE VERSION
135/tcp open  msrpc   Microsoft Windows RPC
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 7.29 seconds
```

**UDP-сканирование:** `nmap -sU -Pn --top-ports 20 -T4 --max-retries 1 --host-timeout 40s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:15 +0300
Nmap scan report for 192.168.0.140
Host is up (0.025s latency).

PORT      STATE         SERVICE
53/udp    closed        domain
67/udp    closed        dhcps
68/udp    closed        dhcpc
69/udp    closed        tftp
123/udp   closed        ntp
135/udp   closed        msrpc
137/udp   open|filtered netbios-ns
138/udp   open|filtered netbios-dgm
139/udp   closed        netbios-ssn
161/udp   closed        snmp
162/udp   closed        snmptrap
445/udp   closed        microsoft-ds
500/udp   open|filtered isakmp
514/udp   closed        syslog
520/udp   closed        route
631/udp   closed        ipp
1434/udp  closed        ms-sql-m
1900/udp  open|filtered upnp
4500/udp  open|filtered nat-t-ike
49152/udp closed        unknown

Nmap done: 1 IP address (1 host up) scanned in 2.66 seconds
```

**Пояснение.** Открыты TCP-порты `135` (msrpc), `139` (netbios-ssn), `445` (microsoft-ds), `2179` (vmrdp), `5040`, а также динамические RPC-порты `49664–49668`, `49670`; `137/tcp` — `filtered`, остальные 65523 порта — `closed`. Определение версий показало:

- `135/tcp` — `msrpc`, Microsoft Windows RPC;
- `139/tcp` — `netbios-ssn`, Microsoft Windows netbios-ssn;
- `445/tcp` — `microsoft-ds?` (SMB, точная версия не определена);
- `5357/tcp` — `closed` (wsdapi).

`Service Info: OS: Windows` подтверждает ОС. FIN-сканирование на открытых портах `135`, `139`, `445` дало `closed` — типичное поведение Windows-стека (RST на FIN-пробы), поэтому FIN/Xmas/NULL для скрытого сканирования этого хоста не подходят. Команда `-sR` в Nmap 7.993 выдала предупреждение: `-sR is now an alias for -sV and activates version detection as well as RPC scan`; в результате на `135/tcp` подтверждена служба Microsoft Windows RPC. UDP-сканирование top-20: `137/udp`, `138/udp`, `500/udp`, `1900/udp`, `4500/udp` — `open|filtered`, остальные проверенные UDP-порты закрыты (`53/udp` — `closed`).

**Оптимальный метод для хоста №2.** Для скрытого и при этом достоверного сканирования оптимален полуоткрытый SYN-скан (`-sS -Pn`) с умеренным таймингом (`-T2`/`-T3`) или фрагментацией (`-f`), а для определения служб — `-sV` на найденных открытых портах. FIN/Xmas/NULL на Windows неэффективны; UDP-скан даёт лишь `open|filtered`; ACK-скан полезен для проверки правил фильтрации (порт 137). RPC-сканирование отдельной опцией в современном Nmap выполняется через `-sV` и подтвердило Windows RPC на порту 135.

#### 5.1.4 Определение операционной системы

**Команда:** `nmap -sS -O --osscan-guess -p 135,139,445,80 --host-timeout 90s 192.168.0.140`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:15 +0300
Nmap scan report for 192.168.0.140
Host is up (0.0012s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp open   msrpc
139/tcp open   netbios-ssn
445/tcp open   microsoft-ds
Device type: general purpose
Running: Microsoft Windows 11
OS CPE: cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 11 24H2 - 25H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 2.14 seconds
```

**Пояснение.** Для отпечатка использованы открытые порты `135`, `139`, `445` и закрытый `80`. Результат: `Device type: general purpose`, `Running: Microsoft Windows 11`, `OS CPE: cpe:/o:microsoft:windows_11`, `OS details: Microsoft Windows 11 24H2 - 25H2`, `Network Distance: 0 hops` (обращение к собственному IP идёт через loopback). ОС определена однозначно.

---

### 5.2 Хост №3 — 172.17.64.1 (Hyper-V vEthernet)

#### 5.2.1 Проверка наличия межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -Pn -p 1-1024 -T4 --host-timeout 60s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00075s latency).
Not shown: 1023 unfiltered tcp ports (reset)
PORT    STATE    SERVICE
137/tcp filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 2.36 seconds
```

**Пояснение.** Как и для хоста №2, 1023 порта `unfiltered` и `137/tcp filtered`. Это тот же экземпляр Windows на рабочей станции, доступный через виртуальный адаптер Hyper-V; межсетевой экран фильтрует только `137/tcp`, остальные порты отвечают RST.

#### 5.2.2 Определение поддерживаемых протоколов (`-sO`)

**Команда:** `nmap -sO -Pn -p 1,6,17,41,47,50,51,58,132 -T4 --max-retries 1 --host-timeout 45s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00076s latency).

PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
41       open|filtered ipv6
47       closed        gre
50       open|filtered esp
51       open|filtered ah
58       open|filtered ipv6-icmp
132      closed        sctp

Nmap done: 1 IP address (1 host up) scanned in 2.22 seconds
```

**Пояснение.** Результат идентичен хосту №2: `1 icmp`, `6 tcp`, `17 udp` — `open`; `41 ipv6`, `50 esp`, `51 ah`, `58 ipv6-icmp` — `open|filtered`; `47 gre`, `132 sctp` — `closed`. Подтверждённые поддерживаемые протоколы — ICMP, TCP, UDP.

#### 5.2.3 Сканирование портов, версии служб и выбор метода

**Полное TCP SYN-сканирование:** `nmap -sS -Pn -p- -T4 --host-timeout 120s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00053s latency).
Not shown: 65523 closed tcp ports (reset)
PORT      STATE    SERVICE
135/tcp   open     msrpc
137/tcp   filtered netbios-ns
139/tcp   open     netbios-ssn
445/tcp   open     microsoft-ds
2179/tcp  open     vmrdp
5040/tcp  open     unknown
49664/tcp open     unknown
49665/tcp open     unknown
49666/tcp open     unknown
49667/tcp open     unknown
49668/tcp open     unknown
49670/tcp open     unknown

Nmap done: 1 IP address (1 host up) scanned in 7.90 seconds
```

**Определение версий служб:** `nmap -sT -sV -p 135,139,445,5357 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00067s latency).

PORT     STATE  SERVICE       VERSION
135/tcp  open   msrpc         Microsoft Windows RPC
139/tcp  open   netbios-ssn   Microsoft Windows netbios-ssn
445/tcp  open   microsoft-ds?
5357/tcp closed wsdapi
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 7.47 seconds
```

**Проверка FIN-сканирования:** `nmap -sF -Pn -p 135,139,445,80 -T4 --host-timeout 45s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00067s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp closed msrpc
139/tcp closed netbios-ssn
445/tcp closed microsoft-ds

Nmap done: 1 IP address (1 host up) scanned in 1.05 seconds
```

**RPC-сканирование:** `nmap -sR -Pn -p 135 172.17.64.1`

```text
WARNING: -sR is now an alias for -sV and activates version detection as well as RPC scan.
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.00s latency).

PORT    STATE SERVICE VERSION
135/tcp open  msrpc   Microsoft Windows RPC
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 7.41 seconds
```

**UDP-сканирование:** `nmap -sU -Pn --top-ports 20 -T4 --max-retries 1 --host-timeout 40s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.032s latency).

PORT      STATE         SERVICE
53/udp    open          domain
67/udp    open|filtered dhcps
68/udp    open|filtered dhcpc
69/udp    closed        tftp
123/udp   closed        ntp
135/udp   closed        msrpc
137/udp   open|filtered netbios-ns
138/udp   open|filtered netbios-dgm
139/udp   closed        netbios-ssn
161/udp   closed        snmp
162/udp   closed        snmptrap
445/udp   closed        microsoft-ds
500/udp   open|filtered isakmp
514/udp   closed        syslog
520/udp   closed        route
631/udp   closed        ipp
1434/udp  closed        ms-sql-m
1900/udp  open|filtered upnp
4500/udp  open|filtered nat-t-ike
49152/udp closed        unknown

Nmap done: 1 IP address (1 host up) scanned in 2.60 seconds
```

**Пояснение.** Набор открытых TCP-портов и версии служб совпадают с хостом №2: `135/tcp` (Microsoft Windows RPC), `139/tcp` (Microsoft Windows netbios-ssn), `445/tcp` (microsoft-ds?), `2179/tcp` (vmrdp), `5040/tcp`, динамические `49664–49668`, `49670`; `137/tcp` — `filtered`. FIN-сканирование снова показывает открытые порты как `closed` из-за особенностей Windows. `-sR` работает как алиас `-sV` и подтверждает Microsoft Windows RPC на 135/tcp. По UDP, в отличие от Wi-Fi-интерфейса, дополнительно открыт `53/udp domain` (DNS-служба/прокси Hyper-V на адресе шлюза виртуального коммутатора); `67/udp`, `68/udp`, `137/udp`, `138/udp`, `500/udp`, `1900/udp`, `4500/udp` — `open|filtered`, остальные проверенные UDP-порты — `closed`.

**Оптимальный метод для хоста №3.** Тот же, что для хоста №2: SYN-сканирование (`-sS -Pn`) с определением версий (`-sV`) на открытых портах; для снижения заметности — замедление (`-T2`), фрагментация (`-f`), исключение лишних повторов. FIN/Xmas/NULL не подходят для Windows; ACK-скан используется для контроля фильтрации; RPC-функциональность доступна через `-sV`.

#### 5.2.4 Определение операционной системы

**Команда:** `nmap -sS -O --osscan-guess -p 135,139,445,80 --host-timeout 90s 172.17.64.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 172.17.64.1
Host is up (0.0021s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp open   msrpc
139/tcp open   netbios-ssn
445/tcp open   microsoft-ds
Device type: general purpose
Running: Microsoft Windows 11
OS CPE: cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 11 24H2 - 25H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 2.13 seconds
```

**Пояснение.** Результат: `Microsoft Windows 11`, `OS CPE: cpe:/o:microsoft:windows_11`, `OS details: Microsoft Windows 11 24H2 - 25H2`, `Network Distance: 0 hops`. Как и ожидалось, это та же рабочая станция Windows 11, доступная по адресу виртуального адаптера Hyper-V.

---

### 5.3 Хост №4 — 26.0.0.1 (Radmin VPN, виртуальный шлюз)

#### 5.3.1 Проверка наличия межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -Pn -p 1-1024 -T4 --max-retries 1 --host-timeout 90s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:13 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).
All 1024 scanned ports on 26.0.0.1 are in ignored states.
Not shown: 1024 filtered tcp ports (no-response)
MAC Address: 02:00:00:00:51:00 (Unknown)

Nmap done: 1 IP address (1 host up) scanned in 24.66 seconds
```

**Пояснение.** Все 1024 проверенных порта — `filtered` (`no-response`): на ACK-пакеты хост не отвечает. Это означает, что узел защищён межсетевым экраном (или фильтрацией виртуального шлюза), который отбрасывает входящие пакеты. MAC-адрес `02:00:00:00:51:00 (Unknown)` — локально администрируемый адрес виртуального адаптера Radmin VPN. Хост надёжно скрыт от сканирования: открытых портов не обнаружено.

#### 5.3.2 Определение поддерживаемых протоколов (`-sO`)

**Команда:** `nmap -sO -Pn -p 1,6,17,41,47,50,51,58,132 -T4 --max-retries 1 --host-timeout 45s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:13 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).

PROTOCOL STATE         SERVICE
1        open|filtered icmp
6        open|filtered tcp
17       open|filtered udp
41       open|filtered ipv6
47       open|filtered gre
50       open|filtered esp
51       open|filtered ah
58       open|filtered ipv6-icmp
132      open|filtered sctp
MAC Address: 02:00:00:00:51:00 (Unknown)

Nmap done: 1 IP address (1 host up) scanned in 2.25 seconds
```

**Пояснение.** Все девять проверенных протоколов (`icmp`, `tcp`, `udp`, `ipv6`, `gre`, `esp`, `ah`, `ipv6-icmp`, `sctp`) получили состояние `open|filtered`: ни на один запрос не пришло ни ответа, ни ICMP-сообщения о недоступности протокола. Это согласуется с полностью фильтрующим поведением узла: достоверно определить поддерживаемые протоколы невозможно, все они выглядят фильтруемыми.

#### 5.3.3 Сканирование портов, версии служб и выбор метода

**TCP SYN-сканирование:** `nmap -sS -Pn -p 1-1024 -T4 --max-retries 1 --host-timeout 90s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:13 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).
All 1024 scanned ports on 26.0.0.1 are in ignored states.
Not shown: 1024 filtered tcp ports (no-response)
MAC Address: 02:00:00:00:51:00 (Unknown)

Nmap done: 1 IP address (1 host up) scanned in 24.59 seconds
```

**Проверка FIN-сканирования:** `nmap -sF -Pn -p 1-100 -T4 --max-retries 1 --host-timeout 45s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:13 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).
All 100 scanned ports on 26.0.0.1 are in ignored states.
Not shown: 100 open|filtered tcp ports (no-response)
MAC Address: 02:00:00:00:51:00 (Unknown)

Nmap done: 1 IP address (1 host up) scanned in 4.27 seconds
```

**Определение версий служб:** `nmap -sS -sV -Pn -p 22,80,443,135 -T4 --host-timeout 60s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).

PORT    STATE    SERVICE VERSION
22/tcp  filtered ssh
80/tcp  filtered http
135/tcp filtered msrpc
443/tcp filtered https
MAC Address: 02:00:00:00:51:00 (Unknown)

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 2.63 seconds
```

**UDP-сканирование:** `nmap -sU -Pn --top-ports 20 -T4 --max-retries 1 --host-timeout 40s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:13 +0300
Nmap scan report for 26.0.0.1
Host is up (0.00s latency).

PORT      STATE         SERVICE
53/udp    open|filtered domain
67/udp    open|filtered dhcps
68/udp    open|filtered dhcpc
69/udp    open|filtered tftp
123/udp   open|filtered ntp
135/udp   open|filtered msrpc
137/udp   open|filtered netbios-ns
138/udp   open|filtered netbios-dgm
139/udp   open|filtered netbios-ssn
161/udp   open|filtered snmp
162/udp   open|filtered snmptrap
445/udp   open|filtered microsoft-ds
500/udp   open|filtered isakmp
514/udp   open|filtered syslog
520/udp   open|filtered route
631/udp   open|filtered ipp
1434/udp  open|filtered ms-sql-m
1900/udp  open|filtered upnp
4500/udp  open|filtered nat-t-ike
49152/udp open|filtered unknown
MAC Address: 02:00:00:00:51:00 (Unknown)

Nmap done: 1 IP address (1 host up) scanned in 2.64 seconds
```

**Пояснение.** SYN-сканирование 1024 портов: все `filtered` (`no-response`). FIN-сканирование первых 100 портов: все 100 `open|filtered` (`no-response`) — при отсутствии ответов Nmap не может отличить открытый порт от фильтруемого, что подтверждает пассивную фильтрацию/отбрасывание пакетов. UDP top-20: все 20 портов `open|filtered` (ответов нет). Определение версий на типовых портах `22, 80, 443, 135` также показало `filtered` для всех, версии служб не определены. Открытых портов не обнаружено; фильтруются все проверенные TCP- и UDP-порты. RPC-сканирование неприменимо: порт 135/tcp фильтруется и открытых RPC-служб нет.

**Оптимальный метод для хоста №4.** Чтобы избежать обнаружения при сканировании фильтруемого узла, используют SYN-сканирование (`-sS`) с минимальным числом повторов (`--max-retries 1`), медленным таймингом (`-T2`, `--scan-delay`) и/или фрагментацией (`-f`); для картирования правил фильтрации — ACK-сканирование (`-sA`), которое здесь показало `filtered` по всем портам. FIN/Xmas/NULL в данном случае не дают преимущества: из-за отсутствия ответов все порты остаются `open|filtered`. Метод `-sS` с `-Pn` позволяет сделать вывод, что хост недоступен для TCP-подключений и, вероятно, закрыт межсетевым экраном.

#### 5.3.4 Определение операционной системы

**Команда:** `nmap -sS -O --osscan-guess -Pn -p 22,80,443,135 -T4 --host-timeout 60s 26.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:14 +0300
Nmap scan report for 26.0.0.1
Host is up (0.0010s latency).

PORT    STATE    SERVICE
22/tcp  filtered ssh
80/tcp  filtered http
135/tcp filtered msrpc
443/tcp filtered https
MAC Address: 02:00:00:00:51:00 (Unknown)
Too many fingerprints match this host to give specific OS details
Network Distance: 1 hop

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 5.29 seconds
```

**Пояснение.** Все проверенные порты `filtered`, открытых портов нет, поэтому полноценный отпечаток стека TCP/IP получить нельзя. Nmap сообщает: `Too many fingerprints match this host to give specific OS details`, `Network Distance: 1 hop`. ОС достоверно не определена; по поведению (отсутствие ответов, локально администрируемый MAC виртуального адаптера) это фильтрующий виртуальный шлюз Radmin VPN, но конкретная ОС не установлена.

---

### 5.4 Хост №5 — 127.0.0.1 (localhost)

#### 5.4.1 Проверка наличия межсетевого экрана (ACK-сканирование)

**Команда:** `nmap -sA -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00040s latency).
Not shown: 1023 unfiltered tcp ports (reset)
PORT    STATE    SERVICE
137/tcp filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.76 seconds
```

**Пояснение.** 1023 порта `unfiltered` (RST), `137/tcp` — `filtered` (ответа нет). Как и для других интерфейсов рабочей станции, межсетевой экран Windows блокирует только `137/tcp netbios-ns`; остальные порты не фильтруются. Хост защищён частично: фильтрация есть, но большинство портов доступно для проверки.

#### 5.4.2 Определение поддерживаемых протоколов (`-sO`)

**Команда:** `nmap -sO -Pn -p 1,6,17,41,47,50,51,58,132 -T4 --max-retries 1 --host-timeout 45s 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:18 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0015s latency).

PROTOCOL STATE         SERVICE
1        open          icmp
6        open          tcp
17       open          udp
41       open|filtered ipv6
47       closed        gre
50       open|filtered esp
51       open|filtered ah
58       open|filtered ipv6-icmp
132      closed        sctp

Nmap done: 1 IP address (1 host up) scanned in 1.70 seconds
```

**Пояснение.** `1 icmp`, `6 tcp`, `17 udp` — `open`; `41 ipv6`, `50 esp`, `51 ah`, `58 ipv6-icmp` — `open|filtered`; `47 gre`, `132 sctp` — `closed`. Набор поддерживаемых протоколов совпадает с хостами №2 и №3 (та же Windows 11).

#### 5.4.3 Сканирование портов, версии служб и выбор метода

**Полное TCP SYN-сканирование:** `nmap -sS -p- -T4 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00040s latency).
Not shown: 65518 closed tcp ports (reset)
PORT      STATE    SERVICE
135/tcp   open     msrpc
137/tcp   filtered netbios-ns
445/tcp   open     microsoft-ds
2179/tcp  open     vmrdp
5040/tcp  open     unknown
5354/tcp  open     mdnsresponder
10674/tcp open     unknown
24830/tcp open     unknown
28894/tcp open     unknown
30994/tcp open     unknown
49664/tcp open     unknown
49665/tcp open     unknown
49666/tcp open     unknown
49667/tcp open     unknown
49668/tcp open     unknown
49670/tcp open     unknown
52396/tcp open     unknown

Nmap done: 1 IP address (1 host up) scanned in 6.85 seconds
```

**UDP-сканирование:** `nmap -sU --top-ports 50 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00036s latency).
Not shown: 45 closed udp ports (port-unreach)
PORT     STATE         SERVICE
137/udp  open|filtered netbios-ns
500/udp  open|filtered isakmp
1900/udp open|filtered upnp
4500/udp open|filtered nat-t-ike
5353/udp open|filtered zeroconf

Nmap done: 1 IP address (1 host up) scanned in 1.87 seconds
```

**Определение версий служб:** `nmap -sT -sV -p 135,445 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00s latency).

PORT    STATE SERVICE       VERSION
135/tcp open  msrpc         Microsoft Windows RPC
445/tcp open  microsoft-ds?
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 6.93 seconds
```

**Проверка FIN-сканирования:** `nmap -sF -p 1-1024 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0013s latency).
Not shown: 1023 closed tcp ports (reset)
PORT    STATE         SERVICE
137/tcp open|filtered netbios-ns

Nmap done: 1 IP address (1 host up) scanned in 1.81 seconds
```

**RPC-сканирование:** `nmap -sR -Pn -p 135 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-25 15:18 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.00s latency).

PORT    STATE SERVICE VERSION
135/tcp open  msrpc   Microsoft Windows RPC
Service Info: OS: Windows; CPE: cpe:/o:microsoft:windows

Service detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 6.79 seconds
WARNING: -sR is now an alias for -sV and activates version detection as well as RPC scan.
```

**Пояснение.** Полное SYN-сканирование выявило 16 открытых TCP-портов: `135` (msrpc), `445` (microsoft-ds), `2179` (vmrdp), `5040`, `5354` (mdnsresponder), `10674`, `24830`, `28894`, `30994`, `49664–49668`, `49670`, `52396`; `137/tcp` — `filtered`; 65518 портов — `closed`. UDP top-50: `137/udp`, `500/udp`, `1900/udp`, `4500/udp`, `5353/udp` — `open|filtered`, 45 портов — `closed`. Определение версий: `135/tcp` — Microsoft Windows RPC, `445/tcp` — `microsoft-ds?`; `Service Info: OS: Windows`. FIN-сканирование, как и ожидалось для Windows, показывает открытые `135` и `445` как `closed`, а `137/tcp` — как `open|filtered`. RPC-сканирование (`-sR`) в Nmap 7.993 является алиасом `-sV` (выводится соответствующее предупреждение) и подтверждает Microsoft Windows RPC на `135/tcp`.

**Оптимальный метод для хоста №5.** SYN-сканирование (`-sS`) с определением версий (`-sV`) — наиболее точный и относительно скрытный метод; при отсутствии прав на сырые сокеты используется `-sT`, дающий тот же результат. FIN/Xmas/NULL для Windows неэффективны. UDP-сканирование даёт только `open|filtered`; для хостов за фильтрацией применяют ACK-сканирование (`-sA`), показавшее блокировку только `137/tcp`.

#### 5.4.4 Определение операционной системы

**Команда:** `nmap -O --osscan-guess -p 135,445,80 127.0.0.1`

```text
Starting Nmap 7.993 ( https://nmap.org ) at 2026-12-24 23:12 +0300
Nmap scan report for localhost (127.0.0.1)
Host is up (0.0014s latency).

PORT    STATE  SERVICE
80/tcp  closed http
135/tcp open   msrpc
445/tcp open   microsoft-ds
Device type: general purpose
Running: Microsoft Windows 11
OS CPE: cpe:/o:microsoft:windows_11
OS details: Microsoft Windows 11 24H2 - 25H2
Network Distance: 0 hops

OS detection performed. Please report any incorrect results at https://nmap.org/submit/ .
Nmap done: 1 IP address (1 host up) scanned in 1.64 seconds
```

**Пояснение.** Результат: `Device type: general purpose`, `Running: Microsoft Windows 11`, `OS CPE: cpe:/o:microsoft:windows_11`, `OS details: Microsoft Windows 11 24H2 - 25H2`, `Network Distance: 0 hops`. Использованы открытые порты `135`, `445` и закрытый `80`. ОС определена достоверно и совпадает с ОС рабочей станции.

---

### 5.5 Сводная таблица по хостам №2–5

| Показатель | Хост №2 — 192.168.0.140 | Хост №3 — 172.17.64.1 | Хост №4 — 26.0.0.1 | Хост №5 — 127.0.0.1 |
|---|---|---|---|---|
| Защита межсетевым экраном (ACK, 1–1024) | 1023 `unfiltered`, `137/tcp filtered` → фильтруется только NetBIOS NS | 1023 `unfiltered`, `137/tcp filtered` | все 1024 `filtered` → узел полностью фильтруется | 1023 `unfiltered`, `137/tcp filtered` |
| Поддерживаемые протоколы (`-sO`) | ICMP, TCP, UDP — `open`; GRE, SCTP — `closed`; IPv6, ESP, AH, IPv6-ICMP — `open\|filtered` | ICMP, TCP, UDP — `open`; GRE, SCTP — `closed`; IPv6, ESP, AH, IPv6-ICMP — `open\|filtered` | все проверенные протоколы `open\|filtered` (ответов нет) | ICMP, TCP, UDP — `open`; GRE, SCTP — `closed`; IPv6, ESP, AH, IPv6-ICMP — `open\|filtered` |
| Открытые TCP-порты (`-sS -Pn -p-`) | `135, 139, 445, 2179, 5040, 49664–49668, 49670` | `135, 139, 445, 2179, 5040, 49664–49668, 49670` | не обнаружены | `135, 445, 2179, 5040, 5354, 10674, 24830, 28894, 30994, 49664–49668, 49670, 52396` |
| Фильтруемые TCP-порты | `137/tcp` | `137/tcp` | все 1024 проверенных | `137/tcp` |
| UDP-порты (top-20/50) | `137, 138, 500, 1900, 4500` — `open\|filtered`; остальные `closed` | `53/udp open domain`; `67, 68, 137, 138, 500, 1900, 4500` — `open\|filtered`; остальные `closed` | все 20 проверенных — `open\|filtered` | `137, 500, 1900, 4500, 5353` — `open\|filtered` (top-50); 45 `closed` |
| Версии служб (`-sV`) | `135` Microsoft Windows RPC; `139` Microsoft Windows netbios-ssn; `445` microsoft-ds?; `5357` closed | `135` Microsoft Windows RPC; `139` Microsoft Windows netbios-ssn; `445` microsoft-ds?; `5357` closed | не определены (порты `filtered`) | `135` Microsoft Windows RPC; `445` microsoft-ds?; `2179` vmrdp?; `5354` mdnsresponder?; часть динамических портов не распознана |
| ОС (`-O --osscan-guess`) | Microsoft Windows 11 24H2–25H2 | Microsoft Windows 11 24H2–25H2 | не определена (`Too many fingerprints match this host`) | Microsoft Windows 11 24H2–25H2 |
| Вывод | Windows-станция, фильтруется `137/tcp`; открыты RPC, NetBIOS, SMB, динамические RPC-порты | Та же Windows-станция через Hyper-V; дополнительно `53/udp` | Фильтруемый виртуальный шлюз Radmin VPN; открытых портов нет, ОС не определена | Windows-станция; фильтруется `137/tcp`; открыты RPC, SMB, vmrdp, mdns и динамические порты |

*Примечание:* список динамических портов (обычно `49664+`) может меняться от запуска к запуску; например, при определении версий порты `30994/tcp` и `52396/tcp` уже были закрыты.

---

## 6. Выводы

В ходе лабораторной работы изучены и практически применены основные режимы Nmap 7.993: TCP SYN, TCP connect, FIN, Xmas Tree, NULL, ACK, TCP Window, UDP-сканирование, определение версий служб, определение ОС методом отпечатка TCP/IP, сканирование IP-протоколов, RPC-сканирование и поиск активных хостов без сканирования портов.

1. **Localhost (`127.0.0.1`).** SYN- и connect-сканирование дали одинаковый результат: открыты `135/tcp` (Microsoft Windows RPC) и `445/tcp` (SMB/microsoft-ds), `137/tcp` фильтруется, остальные порты закрыты. Полное сканирование `1–65535` выявило 16 открытых TCP-портов, включая `2179/tcp` (vmrdp), `5354/tcp` (mdnsresponder) и динамические RPC-порты. UDP-сканирование top-50 выявило 5 портов `open|filtered` (`137, 500, 1900, 4500, 5353`). FIN/Xmas/NULL-сканирование на Windows неинформативно: из-за отклонения стека Windows от RFC 793 открытые порты отображаются как `closed`. ACK-сканирование показало, что фильтруется только `137/tcp`. ОС достоверно определена как **Microsoft Windows 11 24H2–25H2**.
2. **Активные хосты сети `192.168.0.0/24`.** Ping-сканирование (`-sn`) без проверки портов обнаружило шлюз `192.168.0.1` (Huawei), рабочую станцию `192.168.0.140` и мобильное устройство `192.168.0.177` (Apple), которое периодически уходит в спящий режим (при повторном сканировании остаются два хоста). Когда устройство Apple было активно, SYN-сканирование показало все 1000 проверенных портов закрытыми.
3. **Хост №1 (`192.168.0.1`, роутер Huawei).** SYN- и connect-сканирование выявили открытые `53/tcp`, `80/tcp`, `443/tcp`; UDP-сканирование — открытый `53/udp` (DNS) и ряд `open|filtered` UDP-портов. FIN/Xmas/NULL-сканирование показало эти же порты в состоянии `open|filtered`, демонстрируя поведение встроенного Linux-стека; ACK-сканирование — все 1024 порта `unfiltered`. Определение версий показало веб-интерфейс администратора `Huawei router http admin` на 80 и 443 и `tcpwrapped` на 53/tcp; ОС — встроенный Linux (обобщённый отпечаток Netgear). Сканирование протоколов подтвердило поддержку ICMP, TCP, UDP. Практические рекомендации: сменить пароль администратора роутера, ограничить доступ к веб-интерфейсу, отключить ненужные UDP-службы и удалённое управление, обновить прошивку.
4. **Хосты №2–5.** Для четырёх узлов стенда выполнены проверка межсетевого экрана, определение поддерживаемых протоколов, выбор оптимального метода сканирования, поиск открытых/фильтруемых портов и версий служб, а также определение ОС. Узлы №2 (`192.168.0.140`), №3 (`172.17.64.1`) и №5 (`127.0.0.1`) — это один и тот же компьютер с **Windows 11 24H2–25H2**, у которого межсетевой экран фильтрует только `137/tcp`, открыты службы RPC (135), SMB (445), vmrdp (2179) и динамические RPC-порты, а на интерфейсах №2 и №3 также NetBIOS (139). Узел №4 (`26.0.0.1`, Radmin VPN) полностью фильтруется: все проверенные TCP-порты `filtered`, UDP и протоколы — `open|filtered`, версии служб и ОС не определены; для него оптимально SYN-сканирование с минимальным числом повторов и ACK-сканирование для картирования фильтрации.
5. **Сравнение методов.** Для TCP-сканирования оптимальны SYN (`-sS`, скрытнее) и connect (`-sT`, без привилегий); на Windows FIN/Xmas/NULL неэффективны, но на встроенном Linux (роутер) дают `open|filtered` и могут обходить простые stateless-фильтры. ACK (`-sA`) не выявляет открытые порты, но показывает правила фильтрации; TCP Window (`-sW`) на исследованных хостах неинформативен. UDP (`-sU`) часто даёт `open|filtered`, поэтому требует уточнения версиями служб. Определение ОС (`-O --osscan-guess`) успешно для Windows-хостов и не работает при отсутствии открытых портов (хост №4). Наилучшим сочетанием скрытности и информативности в работе показало себя SYN-сканирование с `-Pn`, замедлением тайминга и последующим `-sV` на открытых портах.

**Основные меры защиты, вытекающие из результатов:** ограничение доступа к портам RPC/NetBIOS/SMB (`135, 137, 139, 445`) доверенными сетями, отключение NetBIOS/SMB и ненужных UDP-служб, закрытие динамических RPC-портов межсетевым экраном, смена заводских паролей и ограничение доступа к административным веб-интерфейсам сетевых устройств, регулярное обновление ОС и прошивок. Цель работы достигнута.
