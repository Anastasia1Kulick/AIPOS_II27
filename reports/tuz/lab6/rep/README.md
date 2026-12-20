
# Лабораторная работа №7
Туз Глеб
## Вариант 11

Цепочка варианта 2, как в лабах 5 и 6. Вместо P4 стоит веб-сервер. Его LAN вынесена в `172.16.11.0/24`: команда `network 11.0.0.0` эту сеть не захватывает, и соседи узнают про сервер только через default.

```text
P1 —— R1 —— R2 —— R3 —— R4 —— Web
              |         |
              P2       P2b
```

R1–R3: обычный RIP, `network 11.0.0.0`, version 2, `no auto-summary`.

Только R4:

```text
interface GigabitEthernet0/0
 ip address 172.16.11.1 255.255.255.0
 no shutdown
ip route 0.0.0.0 0.0.0.0 GigabitEthernet0/0
router rip
 version 2
 no auto-summary
 network 11.0.0.0
 default-information originate
```

`network 11.0.0.0` включает RIP на Serial (`11.11.34.2`) и не включает Gi0/0 (`172.16.11.1`). Серверная сеть наружу не уходит.

С P1:

```text
ping 172.16.11.10
```

Ответы есть. В Web Browser адрес `http://172.16.11.10` открывает страницу сервера: TCP доходит по тому же default route.

