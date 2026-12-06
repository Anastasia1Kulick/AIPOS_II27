#include <winsock2.h>
#include <ws2tcpip.h>
#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#pragma comment(lib, "ws2_32.lib")
#define SERVER_PORT 666

int main() {
    WSADATA wsaData;
    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
        printf("Ошибка Winsock: %d\n", WSAGetLastError());
        return -1;
    }

    SOCKET sock = socket(AF_INET, SOCK_DGRAM, IPPROTO_UDP);
    if (sock == INVALID_SOCKET) {
        printf("Ошибка сокета: %d\n", WSAGetLastError());
        WSACleanup();
        return -1;
    }

    struct sockaddr_in server_addr;
    memset(&server_addr, 0, sizeof(server_addr));
    server_addr.sin_family = AF_INET;
    server_addr.sin_port = htons(SERVER_PORT);
    server_addr.sin_addr.s_addr = INADDR_ANY;

    if (bind(sock, (struct sockaddr*)&server_addr, sizeof(server_addr)) == SOCKET_ERROR) {
        printf("Ошибка bind: %d\n", WSAGetLastError());
        closesocket(sock);
        WSACleanup();
        return -1;
    }

    printf("UDP Сервер запущен. Порт: %d.\n", SERVER_PORT);

    char buffer[8192];

    while (1) {
        struct sockaddr_in client_addr;
        int client_len = sizeof(client_addr);

        int bytes_received = recvfrom(sock, buffer, sizeof(buffer) - 1, 0,
                                      (struct sockaddr*)&client_addr, &client_len);

        if (bytes_received == SOCKET_ERROR) {
            printf("Ошибка recvfrom: %d\n", WSAGetLastError());
            continue;
        }

        buffer[bytes_received] = '\0';

        char client_ip[INET_ADDRSTRLEN];
        inet_ntop(AF_INET, &client_addr.sin_addr, client_ip, INET_ADDRSTRLEN);
        printf("Получен запрос от %s:%d: %s\n",
               client_ip, ntohs(client_addr.sin_port), buffer);

        /* В UDP «соединения» нет — команда лишь логируется. */
        if (strncmp(buffer, "disconnect", 10) == 0) {
            printf("Клиент запросил разрыв соединения (UDP: соединения нет).\n");
            continue;
        }

        char command[16], filename[256];
        if (sscanf(buffer, "%15s %255s", command, filename) == 2 &&
            strcmp(command, "load") == 0) {

            FILE* file = fopen(filename, "rb");
            if (file) {
                size_t bytes_read;

                /* Файл шлём несколькими датаграммами. */
                while ((bytes_read = fread(buffer, 1, sizeof(buffer), file)) > 0) {
                    sendto(sock, buffer, (int)bytes_read, 0,
                           (struct sockaddr*)&client_addr, client_len);
                }
                fclose(file);

                const char* end_marker = "\r\n[--- END OF FILE ---]\r\n";
                sendto(sock, end_marker, (int)strlen(end_marker), 0,
                       (struct sockaddr*)&client_addr, client_len);

                printf("Файл '%s' отправлен.\n", filename);
            } else {
                const char* msg = "Ошибка: Файл не найден на сервере!\r\n";
                sendto(sock, msg, (int)strlen(msg), 0,
                       (struct sockaddr*)&client_addr, client_len);
                printf("Файл не найден: %s\n", filename);
            }
        } else {
            const char* msg = "Неверная команда. Ожидается: load <имя_файла>\r\n";
            sendto(sock, msg, (int)strlen(msg), 0,
                   (struct sockaddr*)&client_addr, client_len);
        }
    }

    closesocket(sock);
    WSACleanup();
    return 0;
}