package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class AcnQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Computer Networking", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("How many layers are there in the OSI model?", "7", "4", "5", "6", "Physical, Data Link, Network, Transport, Session, Presentation, Application."));
        l.add(n("Which OSI layer is responsible for routing?", "Network layer", "Data link layer", "Transport layer", "Session layer", "The network layer uses IP addresses to route packets."));
        l.add(n("How many layers does the TCP/IP model have?", "4", "7", "5", "3", "Link, Internet, Transport and Application."));
        l.add(n("An IPv4 address is how many bits long?", "32", "64", "128", "48", "IPv4 uses four 8-bit octets."));
        l.add(n("An IPv6 address is how many bits long?", "128", "32", "64", "256", "IPv6 gives a very large address space."));
        l.add(n("Which is the default subnet mask of a Class C network?", "255.255.255.0", "255.0.0.0", "255.255.0.0", "255.255.255.255", "Class C uses 24 network bits."));
        l.add(n("Which is a private IP address range?", "192.168.0.0 to 192.168.255.255", "8.8.8.0 to 8.8.8.255", "100.0.0.0 to 100.255.255.255", "200.1.1.0 to 200.1.1.255", "192.168.x.x is reserved for private networks."));
        l.add(n("DHCP is used to", "Assign IP addresses automatically", "Translate domain names", "Encrypt data", "Block viruses", "Dynamic Host Configuration Protocol gives hosts IP settings."));
        l.add(n("DNS translates", "Domain names to IP addresses", "IP to MAC addresses", "MAC to IP addresses", "Ports to protocols", "DNS is like the phonebook of the internet."));
        l.add(n("ARP maps", "IP address to MAC address", "Domain to IP", "Port to service", "URL to file", "Address Resolution Protocol works inside a local network."));
        l.add(n("The ping command uses which protocol?", "ICMP", "FTP", "SMTP", "HTTP", "ICMP echo request and reply test reachability."));
        l.add(n("Which transport protocol is connection-oriented?", "TCP", "UDP", "IP", "ICMP", "TCP sets up a connection and guarantees delivery."));
        l.add(n("Which protocol is faster but unreliable?", "UDP", "TCP", "SCTP", "FTP", "UDP has no handshake or retransmission."));
        l.add(n("Default port number of HTTP is", "80", "443", "21", "25", "HTTP uses TCP port 80."));
        l.add(n("Default port number of HTTPS is", "443", "80", "22", "53", "HTTPS is HTTP over TLS."));
        l.add(n("Default port number of FTP control is", "21", "22", "23", "25", "FTP uses port 21 for commands."));
        l.add(n("SSH uses port number", "22", "23", "25", "53", "SSH gives secure remote login."));
        l.add(n("SMTP uses port number", "25", "110", "143", "80", "SMTP sends email."));
        l.add(n("DNS uses port number", "53", "67", "80", "110", "DNS uses UDP and TCP port 53."));
        l.add(n("Telnet uses port number", "23", "22", "21", "25", "Telnet is insecure and unencrypted."));
        l.add(n("POP3 is used to", "Retrieve email from a server", "Send email", "Transfer files", "Browse the web", "POP3 uses port 110."));
        l.add(n("Which topology connects all devices to a central hub or switch?", "Star", "Bus", "Ring", "Mesh", "If the central device fails, the network fails."));
        l.add(n("A switch mainly works at which OSI layer?", "Data link layer", "Physical layer", "Network layer", "Application layer", "Switches use MAC addresses."));
        l.add(n("A router works at which OSI layer?", "Network layer", "Physical layer", "Data link layer", "Session layer", "Routers forward packets between networks."));
        l.add(n("A hub works at which OSI layer?", "Physical layer", "Data link layer", "Network layer", "Transport layer", "A hub simply repeats signals to all ports."));
        l.add(n("A firewall is used to", "Filter network traffic for security", "Increase speed", "Store files", "Print documents", "It allows or blocks traffic by rules."));
        l.add(n("NAT is used to", "Translate private IPs to public IPs", "Encrypt email", "Assign MAC addresses", "Compress data", "Network Address Translation shares one public IP."));
        l.add(n("A MAC address is how many bits long?", "48", "32", "64", "128", "It is written as six hexadecimal pairs."));
        l.add(n("CSMA/CD is used in", "Wired Ethernet", "Wi-Fi", "Bluetooth", "Cellular networks", "Collision detection is used in classic Ethernet."));
        l.add(n("CSMA/CA is used in", "Wi-Fi (IEEE 802.11)", "Wired Ethernet", "Fibre optic", "Token ring", "Collision avoidance suits wireless media."));
        l.add(n("RIP uses which metric?", "Hop count", "Bandwidth", "Delay only", "Cost of cable", "RIP allows a maximum of 15 hops."));
        l.add(n("OSPF is a", "Link-state routing protocol", "Distance-vector protocol", "Application protocol", "Email protocol", "It uses Dijkstra's shortest path algorithm."));
        l.add(n("BGP is used for routing", "Between autonomous systems", "Inside a LAN only", "Between two PCs", "Inside one switch", "BGP is the routing protocol of the internet."));
        l.add(n("TCP three-way handshake is", "SYN, SYN-ACK, ACK", "ACK, ACK, SYN", "SYN, FIN, ACK", "HELLO, OK, BYE", "It establishes a TCP connection."));
        l.add(n("Which IEEE standard defines Wi-Fi?", "802.11", "802.3", "802.15", "802.16", "802.3 is Ethernet."));
        l.add(n("Which IEEE standard defines Ethernet?", "802.3", "802.11", "802.15", "802.1Q", "802.3 covers wired LAN."));
        l.add(n("A VLAN is used to", "Logically separate networks on a switch", "Increase cable length", "Block websites", "Assign domain names", "VLANs divide broadcast domains."));
        l.add(n("Spanning Tree Protocol (STP) prevents", "Switching loops", "Viruses", "IP conflicts", "DNS failures", "STP blocks redundant paths to avoid loops."));
        l.add(n("Symmetric encryption uses", "The same key to encrypt and decrypt", "Two different keys", "No key", "Only public keys", "AES is an example."));
        l.add(n("Asymmetric encryption uses", "A public and private key pair", "One shared key", "No key", "Only hashes", "RSA is an example."));
        l.add(n("TLS/SSL is used to", "Secure communication over a network", "Speed up downloads", "Assign IPs", "Route packets", "It gives encryption, integrity and authentication."));
        l.add(n("HTTP status code 404 means", "Not Found", "OK", "Server Error", "Forbidden", "The requested resource does not exist."));
        l.add(n("HTTP status code 200 means", "OK", "Not Found", "Redirect", "Unauthorized", "The request succeeded."));
        l.add(n("A VPN provides", "A secure tunnel over a public network", "Faster CPU", "Free internet", "More storage", "Virtual Private Network encrypts traffic."));
        l.add(n("A proxy server", "Acts as an intermediary between client and server", "Stores only emails", "Is a type of cable", "Assigns MAC addresses", "It can cache content and filter requests."));
        l.add(n("A /24 subnet provides how many usable host addresses?", "254", "256", "255", "24", "256 addresses minus network and broadcast."));
        l.add(n("CIDR notation 192.168.1.0/24 means", "24 bits are the network part", "24 hosts", "24 routers", "Port 24", "CIDR replaced classful addressing."));
        l.add(n("MQTT is commonly used in", "IoT messaging", "Printing", "Video editing", "Disk backup", "It is a lightweight publish-subscribe protocol."));
        l.add(n("SDN separates", "Control plane from data plane", "Software from hardware vendors only", "LAN from WAN", "Email from web", "Software Defined Networking centralizes control."));
        l.add(n("Bandwidth is", "Maximum data transfer capacity of a link", "Delay of a packet", "Length of a cable", "Number of users", "It is measured in bits per second."));
        return l;
    }
}
