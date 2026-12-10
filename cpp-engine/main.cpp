#include <iostream>
#include <string>
#include <vector>
#include <netdb.h>
#include <arpa/inet.h>

int main(int argc, char* argv[]) {
    if (argc < 2) {
        std::cout << "Usage: ./network_engine <domain>\n";
        return 1;
    }

    std::string target = argv[1];
    addrinfo hints{};
    hints.ai_family = AF_UNSPEC;
    hints.ai_socktype = SOCK_STREAM;

    addrinfo* results = nullptr;
    int status = getaddrinfo(target.c_str(), nullptr, &hints, &results);

    if (status != 0) {
        std::cerr << "DNS error: " << gai_strerror(status) << "\n";
        return 1;
    }

    std::cout << "Target: " << target << "\n";
    std::cout << "Resolved addresses:\n";

    for (auto* item = results; item != nullptr; item = item->ai_next) {
        char address[INET6_ADDRSTRLEN]{};
        void* addr = nullptr;

        if (item->ai_family == AF_INET) {
            addr = &reinterpret_cast<sockaddr_in*>(item->ai_addr)->sin_addr;
        } else if (item->ai_family == AF_INET6) {
            addr = &reinterpret_cast<sockaddr_in6*>(item->ai_addr)->sin6_addr;
        }

        if (addr && inet_ntop(item->ai_family, addr, address, sizeof(address))) {
            std::cout << "- " << address << "\n";
        }
    }

    freeaddrinfo(results);
    return 0;
}
