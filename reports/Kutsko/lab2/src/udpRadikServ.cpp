#define _CRT_SECURE_NO_WARNINGS
#define _WINSOCK_DEPRECATED_NO_WARNINGS

#include <stdio.h>
#include <string.h>
#include <winsock2.h>
#include <ws2tcpip.h>

/* #pragma comment(lib, "ws2_32.lib")  -- убрано, линкуем через -lws2_32 */

#define PORT 666
#define BUF_SIZE 1024
#define BLOCK_LEN 10

int main(int argc, char* argv[])
{
    WSADATA wsaData;
    SOCKET serverSocket;
    struct sockaddr_in localAddr, clientAddr;
    int clientAddrSize = sizeof(clientAddr);
    char recvBuf[BUF_SIZE];
    char streamBuf[BUF_SIZE * 4];
    int streamLen = 0;

    printf("UDP Server (Table 2, item 3) starting on port %d...\n", PORT);

    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0)
    {
        printf("WSAStartup error: %d\n", WSAGetLastError());
        return -1;
    }

    serverSocket = socket(AF_INET, SOCK_DGRAM, 0);
    if (serverSocket == INVALID_SOCKET)
    {
        printf("Socket error: %d\n", WSAGetLastError());
        WSACleanup();
        return -1;
    }

    memset(&localAddr, 0, sizeof(localAddr));
    localAddr.sin_family = AF_INET;
    localAddr.sin_addr.s_addr = INADDR_ANY;
    localAddr.sin_port = htons(PORT);

    if (bind(serverSocket, (struct sockaddr*)&localAddr, sizeof(localAddr)) == SOCKET_ERROR)
    {
        printf("Bind error: %d\n", WSAGetLastError());
        closesocket(serverSocket);
        WSACleanup();
        return -1;
    }

    printf("Waiting for client datagrams...\n");

    while (1)
    {
        clientAddrSize = sizeof(clientAddr);
        int bytesRecv = recvfrom(serverSocket, recvBuf, BUF_SIZE - 1, 0,
            (struct sockaddr*)&clientAddr, &clientAddrSize);
        if (bytesRecv == SOCKET_ERROR)
        {
            printf("recvfrom error: %d\n", WSAGetLastError());
            continue;
        }

        recvBuf[bytesRecv] = '\0';

        for (int i = 0; i < bytesRecv; ++i)
        {
            if (streamLen < (int)sizeof(streamBuf) - 1)
            {
                streamBuf[streamLen++] = recvBuf[i];
            }

            if (streamLen == BLOCK_LEN)
            {
                unsigned int checksum = 0;
                char chunk[BLOCK_LEN + 1];

                for (int j = 0; j < BLOCK_LEN; ++j)
                {
                    checksum += (unsigned char)streamBuf[j];
                    chunk[j] = streamBuf[j];
                }
                chunk[BLOCK_LEN] = '\0';

                char replyBuf[128];
                snprintf(replyBuf, sizeof(replyBuf),
                    "Chunk \"%s\" ASCII checksum: %u\n", chunk, checksum);

                sendto(serverSocket, replyBuf, (int)strlen(replyBuf), 0,
                    (struct sockaddr*)&clientAddr, clientAddrSize);

                char ipStr[INET_ADDRSTRLEN] = { 0 };
                inet_ntop(AF_INET, &clientAddr.sin_addr, ipStr, sizeof(ipStr));

                printf("From %s:%d -> chunk \"%s\", checksum = %u\n",
                    ipStr,
                    ntohs(clientAddr.sin_port),
                    chunk, checksum);

                streamLen = 0;
            }
        }
    }

    closesocket(serverSocket);
    WSACleanup();
    return 0;
}