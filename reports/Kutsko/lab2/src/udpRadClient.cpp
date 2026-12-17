#define _CRT_SECURE_NO_WARNINGS
#define _WINSOCK_DEPRECATED_NO_WARNINGS

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <conio.h>
#include <winsock2.h>
#include <windows.h>

/* #pragma comment(lib, "ws2_32.lib")  -- убрано, линкуем через -lws2_32 */

#define DEFAULT_IP "127.0.0.1"
#define DEFAULT_PORT 666
#define BUF_SIZE 1024
#define LOG_FILE "udp_client.log"

static void get_current_time_str(char* outBuf, size_t outSize)
{
    time_t now = time(NULL);
    struct tm* tmInfo = localtime(&now);
    if (tmInfo != NULL)
    {
        strftime(outBuf, outSize, "%Y-%m-%d %H:%M:%S", tmInfo);
    }
    else
    {
        snprintf(outBuf, outSize, "0000-00-00 00:00:00");
    }
}

static void log_event(FILE* logFp, const char* message)
{
    if (!logFp) return;
    char timeStr[64];
    get_current_time_str(timeStr, sizeof(timeStr));
    fprintf(logFp, "[%s] %s\n", timeStr, message);
    fflush(logFp);
}

int main(int argc, char* argv[])
{
    WSADATA wsaData;
    SOCKET clientSocket;
    struct sockaddr_in serverAddr;
    FILE* logFp = fopen(LOG_FILE, "a");

    char serverIp[64] = DEFAULT_IP;
    int serverPort = DEFAULT_PORT;
    int connected = 0;

    if (!logFp)
    {
        printf("Warning: cannot open log file %s\n", LOG_FILE);
    }

    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0)
    {
        printf("WSAStartup error: %d\n", WSAGetLastError());
        if (logFp) fclose(logFp);
        return -1;
    }

    clientSocket = socket(AF_INET, SOCK_DGRAM, 0);
    if (clientSocket == INVALID_SOCKET)
    {
        printf("Socket error: %d\n", WSAGetLastError());
        WSACleanup();
        if (logFp) fclose(logFp);
        return -1;
    }

    DWORD timeoutMs = 200;
    setsockopt(clientSocket, SOL_SOCKET, SO_RCVTIMEO, (const char*)&timeoutMs, sizeof(timeoutMs));

    memset(&serverAddr, 0, sizeof(serverAddr));
    serverAddr.sin_family = AF_INET;
    serverAddr.sin_port = htons(serverPort);
    serverAddr.sin_addr.s_addr = inet_addr(serverIp);

    printf("UDP Client (Table 3, row 2)\n");
    printf("Commands:\n");
    printf("  connect <ip> <port>  - set target server address and port\n");
    printf("  Type text, then press [PgUp] to send string (or type 'exit' to quit)\n\n");

    log_event(logFp, "Session started (client launched).");

    char lineBuf[BUF_SIZE] = { 0 };
    int lineLen = 0;
    bool pgUpWasPressed = false;

    while (1)
    {
        SHORT pgUpState = GetAsyncKeyState(VK_PRIOR);
        bool pgUpPressed = (pgUpState & 0x8000) != 0;

        if (pgUpPressed && !pgUpWasPressed)
        {
            lineBuf[lineLen] = '\0';

            if (strncmp(lineBuf, "connect ", 8) == 0)
            {
                char ipArg[64] = { 0 };
                int portArg = 0;
                if (sscanf(lineBuf + 8, "%63s %d", ipArg, &portArg) == 2 && portArg > 0 && portArg <= 65535)
                {
                    unsigned long addrNum = inet_addr(ipArg);
                    if (addrNum == INADDR_NONE)
                    {
                        struct hostent* hst = gethostbyname(ipArg);
                        if (hst && hst->h_addr_list[0])
                        {
                            addrNum = *((unsigned long*)hst->h_addr_list[0]);
                        }
                    }

                    if (addrNum != INADDR_NONE)
                    {
                        strcpy(serverIp, ipArg);
                        serverPort = portArg;
                        memset(&serverAddr, 0, sizeof(serverAddr));
                        serverAddr.sin_family = AF_INET;
                        serverAddr.sin_port = htons(serverPort);
                        serverAddr.sin_addr.s_addr = addrNum;
                        connected = 1;

                        char ev[256];
                        snprintf(ev, sizeof(ev), "Connected to %s:%d", serverIp, serverPort);
                        printf("\n[INFO] %s\n", ev);
                        log_event(logFp, ev);
                    }
                    else
                    {
                        printf("\n[ERROR] Invalid address: %s\n", ipArg);
                    }
                }
                else
                {
                    printf("\n[ERROR] Usage: connect <address> <port>\n");
                }
            }
            else if (_stricmp(lineBuf, "exit") == 0)
            {
                printf("\nExiting...\n");
                break;
            }
            else if (lineLen > 0)
            {
                if (!connected)
                {
                    connected = 1;
                    char ev[256];
                    snprintf(ev, sizeof(ev), "Connected (default) to %s:%d", serverIp, serverPort);
                    log_event(logFp, ev);
                }

                int sent = sendto(clientSocket, lineBuf, lineLen, 0,
                    (struct sockaddr*)&serverAddr, sizeof(serverAddr));
                if (sent == SOCKET_ERROR)
                {
                    printf("\n[ERROR] sendto failed: %d\n", WSAGetLastError());
                }
                else
                {
                    printf("\n[SENT via PgUp to %s:%d]: %s\n", serverIp, serverPort, lineBuf);
                }
            }

            lineLen = 0;
            lineBuf[0] = '\0';
        }
        pgUpWasPressed = pgUpPressed;

        if (_kbhit())
        {
            int ch = _getch();
            if (ch == 0 || ch == 224)
            {
                int ext = _getch();
                (void)ext;
            }
            else if (ch == '\r')
            {
                printf("\n");
            }
            else if (ch == '\b')
            {
                if (lineLen > 0)
                {
                    lineLen--;
                    lineBuf[lineLen] = '\0';
                    printf("\b \b");
                }
            }
            else if (ch >= 32 && ch < 127)
            {
                if (lineLen < BUF_SIZE - 1)
                {
                    lineBuf[lineLen++] = (char)ch;
                    lineBuf[lineLen] = '\0';
                    putchar(ch);
                }
            }
        }

        char recvBuf[BUF_SIZE];
        struct sockaddr_in fromAddr;
        int fromLen = sizeof(fromAddr);
        int n = recvfrom(clientSocket, recvBuf, BUF_SIZE - 1, 0,
            (struct sockaddr*)&fromAddr, &fromLen);
        if (n > 0)
        {
            recvBuf[n] = '\0';
            while (n > 0 && (recvBuf[n - 1] == '\n' || recvBuf[n - 1] == '\r'))
            {
                recvBuf[--n] = '\0';
            }

            char timeStr[64];
            get_current_time_str(timeStr, sizeof(timeStr));
            printf("\n[RECV %s]: %s\n", timeStr, recvBuf);

            char logEntry[BUF_SIZE + 128];
            snprintf(logEntry, sizeof(logEntry), "Received from server: \"%s\"", recvBuf);
            log_event(logFp, logEntry);

            if (lineLen > 0)
            {
                printf("%s", lineBuf);
            }
        }

        Sleep(20);
    }

    log_event(logFp, "Session ended (client closed).");
    closesocket(clientSocket);
    WSACleanup();
    if (logFp) fclose(logFp);
    return 0;
}