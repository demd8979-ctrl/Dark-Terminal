package com.example.data.local

import com.example.config.AppConfigDefaults

object SeedData {

    fun defaultSiteConfig(): SiteConfigEntity = SiteConfigEntity(
        id = 1,
        developerName = AppConfigDefaults.DEFAULT_DEVELOPER_NAME,
        websiteUrl = "",
        supportEmail = "",
        telegramUrl = "",
        discordUrl = "",
        youtubeUrl = "",
        facebookUrl = "",
        communityLandingUrl = "",
        safetyBannerText = AppConfigDefaults.DEFAULT_SAFETY_BANNER,
        remoteCatalogUrl = "",
        adminPinEnabled = false,
        adminPinCode = AppConfigDefaults.DEFAULT_ADMIN_PIN
    )

    fun tutorials(): List<TutorialEntity> = listOf(
        TutorialEntity(
            id = "termux_basics",
            title = "Termux Basics for Beginners",
            shortTitle = "Termux Basics",
            category = "Linux",
            description = "Step-by-step guide to get started with Termux.",
            synopsis = "Learn Termux from scratch with safe package management, shell navigation, and essential productivity workflows on Android.",
            difficulty = "Beginner",
            durationMinutes = 10,
            artworkKey = "termux",
            isFeatured = true,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Install Termux safely from official F-Droid or GitHub releases",
                "Navigate the Linux file hierarchy and inspect permissions",
                "Update packages and manage software with pkg and apt",
                "Configure safe non-privileged workspace directories",
                "Apply terminal hygiene and ethical usage boundaries"
            ).joinToString("|"),
            sortOrder = 1
        ),
        TutorialEntity(
            id = "linux_handbook",
            title = "Linux Commands Handbook",
            shortTitle = "Linux Handbook",
            category = "Linux",
            description = "Essential Linux commands with examples.",
            synopsis = "Master day-to-day Linux shell commands, pipes, text processing, permissions, and process monitoring for administrators and defenders.",
            difficulty = "Beginner",
            durationMinutes = 18,
            artworkKey = "linux",
            isFeatured = true,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Navigate directories and manipulate files safely",
                "Understand chmod, chown, and least-privilege permissions",
                "Combine commands using pipes, grep, awk, and redirection",
                "Monitor running processes and local resource usage"
            ).joinToString("|"),
            sortOrder = 2
        ),
        TutorialEntity(
            id = "cyber_fundamentals",
            title = "Cyber Security Fundamentals",
            shortTitle = "Cyber Security",
            category = "Security",
            description = "Learn the basics of cyber security.",
            synopsis = "Understand the CIA triad, threat modeling, authentication hardening, encryption basics, and defensive security operations.",
            difficulty = "Beginner",
            durationMinutes = 15,
            artworkKey = "shield",
            isFeatured = true,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Apply Confidentiality, Integrity, and Availability principles",
                "Recognize phishing, credential stuffing, and social engineering",
                "Harden accounts with passphrases and hardware/app MFA",
                "Verify software checksums and maintain offline backups"
            ).joinToString("|"),
            sortOrder = 3
        ),
        TutorialEntity(
            id = "ethical_hacking_guide",
            title = "Ethical Hacking Guide",
            shortTitle = "Ethical Hacking",
            category = "Security",
            description = "Step-by-step hacking methodology.",
            synopsis = "Structured authorized testing methodology: rules of engagement, scoping, passive discovery, vulnerability validation, and responsible reporting.",
            difficulty = "Intermediate",
            durationMinutes = 22,
            artworkKey = "hacker",
            isFeatured = false,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Define written authorization and strict scope boundaries",
                "Follow the 5-phase ethical assessment lifecycle",
                "Set up isolated local lab environments (localhost / VMs)",
                "Document reproducible findings with remediation steps"
            ).joinToString("|"),
            sortOrder = 4
        ),
        TutorialEntity(
            id = "nmap_scanning",
            title = "Network Scanning with Nmap",
            shortTitle = "Nmap Scanning",
            category = "Networking",
            description = "Discover hosts & analyze networks.",
            synopsis = "Learn defensive host discovery, port state interpretation, and service inventory auditing inside your own local lab network.",
            difficulty = "Intermediate",
            durationMinutes = 16,
            artworkKey = "nmap",
            isFeatured = false,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Interpret open, closed, and filtered port states",
                "Audit your own localhost or lab subnet services safely",
                "Understand TCP connect vs SYN scan mechanics",
                "Use output flags to record baseline asset inventories"
            ).joinToString("|"),
            sortOrder = 5
        ),
        TutorialEntity(
            id = "wireshark_analysis",
            title = "Wireshark Analysis",
            shortTitle = "Wireshark",
            category = "Networking",
            description = "Deep dive into packet analysis.",
            synopsis = "Inspect PCAP captures, build display filters, trace TCP handshakes, and spot plaintext leaks or anomalous network traffic.",
            difficulty = "Intermediate",
            durationMinutes = 20,
            artworkKey = "wireshark",
            isFeatured = false,
            videoUrl = "",
            learningOutcomesPipe = listOf(
                "Apply Wireshark display filters for HTTP, DNS, and TLS",
                "Trace a TCP three-way handshake and follow streams",
                "Identify unencrypted protocols that require TLS hardening",
                "Export filtered packet evidence responsibly"
            ).joinToString("|"),
            sortOrder = 6
        )
    )

    fun lessons(): List<LessonEntity> = listOf(
        // Termux Basics
        LessonEntity(
            id = "tb_1",
            tutorialId = "termux_basics",
            orderIndex = 1,
            title = "1. Installing Termux Safely & First Boot",
            contentMarkdown = """
                Termux is a terminal emulator and Linux environment app for Android. Note that the legacy Google Play build is outdated; always obtain official builds from F-Droid or the verified Termux GitHub Releases page.

                After opening Termux for the first time, it bootstraps a minimal Debian-style userland inside its own app sandbox—no root access is required.

                Best practices before installing anything:
                • Keep Termux updated via pkg upgrade.
                • Store personal scripts inside your home directory (~).
                • Never run random unverified curl | bash scripts from unknown sources.
            """.trimIndent(),
            codeSnippet = "pkg update && pkg upgrade -y\npwd\nls -la ~",
            safetyNote = "Do not grant root or run untrusted setup scripts. Practice strictly inside your local userland."
        ),
        LessonEntity(
            id = "tb_2",
            tutorialId = "termux_basics",
            orderIndex = 2,
            title = "2. Package Management with pkg & apt",
            contentMarkdown = """
                Termux provides the pkg wrapper around apt to make installing open-source utilities straightforward and consistent.

                Common package tasks:
                • Search available tools with pkg search <keyword>.
                • Inspect package metadata before installing using pkg show <name>.
                • Remove unneeded tools cleanly with pkg uninstall <name>.
            """.trimIndent(),
            codeSnippet = "pkg search python\npkg show git\npkg install -y git nano python",
            safetyNote = "Always verify package names and keep repositories up to date."
        ),
        LessonEntity(
            id = "tb_3",
            tutorialId = "termux_basics",
            orderIndex = 3,
            title = "3. Workspace Organization & Safe Storage",
            contentMarkdown = """
                Organize your learning projects in clean directories such as ~/labs, ~/notes, and ~/scripts.

                If you want Termux to access Android shared Downloads, run termux-setup-storage once and confirm the Android permission prompt. This creates ~/storage/shared symlinks without needing root.
            """.trimIndent(),
            codeSnippet = "mkdir -p ~/labs ~/notes ~/scripts\ncd ~/labs && touch checklist.md\nls -lh",
            safetyNote = "Avoid modifying system partitions or running scripts against external networks."
        ),

        // Linux Handbook
        LessonEntity(
            id = "lh_1",
            tutorialId = "linux_handbook",
            orderIndex = 1,
            title = "1. Filesystem Navigation & Inspection",
            contentMarkdown = """
                Everything in Linux is organized under the root tree /. Understanding pwd, ls, cd, cp, mv, and find lets you work quickly and safely.

                Key flags to memorize:
                • ls -la: show hidden dotfiles and permissions.
                • find . -maxdepth 2 -type f: locate files without traversing deep mounts.
                • df -h: inspect available storage cleanly.
            """.trimIndent(),
            codeSnippet = "pwd\nls -lah\nfind ~ -maxdepth 2 -name \"*.md\"",
            safetyNote = "Double-check paths before running mv or rm commands."
        ),
        LessonEntity(
            id = "lh_2",
            tutorialId = "linux_handbook",
            orderIndex = 2,
            title = "2. Permissions, Pipes & Log Filtering",
            contentMarkdown = """
                Linux enforces read (4), write (2), and execute (1) permissions for Owner, Group, and Others. Least privilege means giving scripts only the permissions they actually require.

                Pipes (|) send stdout from one command directly into stdin of another, enabling powerful defensive log auditing with grep, sort, and uniq.
            """.trimIndent(),
            codeSnippet = "chmod 700 ~/scripts/backup_check.sh\ngrep -i \"failed\" sample_auth.log | sort | uniq -c",
            safetyNote = "Never use chmod 777 on sensitive scripts or key files."
        ),

        // Cyber Security Fundamentals
        LessonEntity(
            id = "cs_1",
            tutorialId = "cyber_fundamentals",
            orderIndex = 1,
            title = "1. The CIA Triad & Threat Modeling",
            contentMarkdown = """
                Every defensive architecture balances three pillars:
                • Confidentiality: ensuring only authorized entities read sensitive data (encryption, ACLs).
                • Integrity: ensuring data cannot be silently altered (HMACs, SHA-256 checksums, audit logs).
                • Availability: keeping systems reliable under failure or traffic spikes (backups, redundancy).

                Threat modeling asks: What are we protecting, who might target it, how could it fail, and how do we mitigate each risk?
            """.trimIndent(),
            codeSnippet = "sha256sum downloaded_archive.zip",
            safetyNote = "Always verify file hashes before unpacking third-party archives."
        ),
        LessonEntity(
            id = "cs_2",
            tutorialId = "cyber_fundamentals",
            orderIndex = 2,
            title = "2. Authentication Hardening & Phishing Defense",
            contentMarkdown = """
                Most account compromises stem from reused passwords and social engineering.

                Defensive essentials:
                • Use a unique 14+ character passphrase per service managed by a trusted password manager.
                • Enable phishing-resistant MFA (passkeys / FIDO2 or TOTP authenticator apps) instead of SMS.
                • Inspect full sender domains and hover/preview URLs before entering credentials.
            """.trimIndent(),
            codeSnippet = "# Example: Generate local high-entropy random token (Python)\npython3 -c \"import secrets; print(secrets.token_urlsafe(24))\"",
            safetyNote = "Never share recovery codes or one-time passcodes with anyone."
        ),

        // Ethical Hacking Guide
        LessonEntity(
            id = "eh_1",
            tutorialId = "ethical_hacking_guide",
            orderIndex = 1,
            title = "1. Rules of Engagement & Legal Authorization",
            contentMarkdown = """
                Ethical security testing differs from malicious intrusion by one decisive boundary: explicit written authorization and clearly defined scope.

                Before running any scan or assessment:
                1. Obtain signed written permission listing exact IP ranges, domains, and testing windows.
                2. Confirm out-of-scope systems and emergency stop contacts.
                3. For self-study, restrict tests strictly to localhost (127.0.0.1), local VMs, or official training platforms (e.g., OWASP Juice Shop running locally).
            """.trimIndent(),
            codeSnippet = "# Safe local-only training target check\ncurl -I http://127.0.0.1:3000",
            safetyNote = "Unauthorized scanning or probing of third-party hosts is illegal and strictly prohibited."
        ),
        LessonEntity(
            id = "eh_2",
            tutorialId = "ethical_hacking_guide",
            orderIndex = 2,
            title = "2. Assessment Lifecycle & Responsible Reporting",
            contentMarkdown = """
                A disciplined ethical assessment follows five structured stages:
                1. Scoping & Documentation
                2. Asset Inventory & Configuration Review
                3. Vulnerability Verification (non-destructive proof of concept)
                4. Impact & Risk Prioritization (CVSS / business context)
                5. Remediation Verification & Retesting

                Good security engineers measure success by fixed vulnerabilities and clearer defenses—not exploits run.
            """.trimIndent(),
            codeSnippet = "# Template finding summary\nTitle | Severity | Affected Component | Reproduction (Lab) | Remediation",
            safetyNote = "Never exfiltrate real user data during verification; stop as soon as impact is proven."
        ),

        // Nmap Scanning
        LessonEntity(
            id = "nm_1",
            tutorialId = "nmap_scanning",
            orderIndex = 1,
            title = "1. Understanding Ports, States & Localhost Audits",
            contentMarkdown = """
                Nmap (Network Mapper) helps administrators inventory which services are listening on their own machines and lab subnets.

                Port states reported by Nmap:
                • open: an application is actively accepting connections.
                • closed: host reachable, no service listening on that port.
                • filtered: a firewall or packet filter blocks probes from reaching the port.

                On non-rooted Android/Termux, TCP connect scans (-sT) work against permitted targets without raw socket privileges, while SYN stealth scans (-sS) require elevated kernel privileges not available on standard Android devices.
            """.trimIndent(),
            codeSnippet = "# Audit only your own local loopback interface\nnmap -sT -p 1-1024 127.0.0.1",
            safetyNote = "Run scans ONLY on localhost (127.0.0.1) or hosts you explicitly own and have written permission to audit."
        ),
        LessonEntity(
            id = "nm_2",
            tutorialId = "nmap_scanning",
            orderIndex = 2,
            title = "2. Service Banner Auditing & Output Reports",
            contentMarkdown = """
                Knowing which software version is exposed on a lab host helps defenders detect outdated services before attackers do.

                Use -sV for polite version detection and -oN / -oX to save structured audit logs for comparison over time.
            """.trimIndent(),
            codeSnippet = "nmap -sT -sV -oN ~/labs/local_baseline.txt 127.0.0.1",
            safetyNote = "Compare baseline scans weekly in your lab to catch unintended open ports."
        ),

        // Wireshark
        LessonEntity(
            id = "ws_1",
            tutorialId = "wireshark_analysis",
            orderIndex = 1,
            title = "1. Display Filters & TCP Handshake Inspection",
            contentMarkdown = """
                Wireshark is the industry-standard defensive packet analyzer. While live interface capture on Android requires special hardware or root, you can analyze sample .pcap files on desktop/laptop or inspect exported captures to learn protocol forensics.

                Essential display filters:
                • dns — inspect domain lookups
                • http.request — spot unencrypted web requests
                • tcp.flags.syn == 1 && tcp.flags.ack == 0 — isolate new connection starts
                • tls.handshake.type == 1 — examine ClientHello SNI metadata
            """.trimIndent(),
            codeSnippet = "tshark -r lab_capture.pcap -Y \"http.request || dns\" -T fields -e ip.src -e http.host",
            safetyNote = "Capture traffic only on networks you own or administer with clear user notice."
        )
    )

    fun quizQuestions(): List<QuizQuestionEntity> = listOf(
        QuizQuestionEntity(
            id = "q_tb_1",
            tutorialId = "termux_basics",
            question = "Which command safely updates the package index and upgrades installed packages in Termux?",
            optionsPipe = "pkg update && pkg upgrade|chmod 777 *|rm -rf /|su - root",
            correctIndex = 0,
            explanation = "pkg update refreshes repository metadata and pkg upgrade installs verified package updates without needing root."
        ),
        QuizQuestionEntity(
            id = "q_tb_2",
            tutorialId = "termux_basics",
            question = "Does Termux require rooting your Android phone for standard Linux learning?",
            optionsPipe = "Yes, always|No, Termux runs inside its own unprivileged app sandbox|Only for ls and pwd|Only on Android 14",
            correctIndex = 1,
            explanation = "Termux runs a full unprivileged Linux userland inside Android's application sandbox without root."
        ),
        QuizQuestionEntity(
            id = "q_lh_1",
            tutorialId = "linux_handbook",
            question = "What does the pipe operator (|) do in a Linux shell?",
            optionsPipe = "Deletes the first command's output|Passes stdout of the left command as stdin to the right command|Runs both commands as root|Compresses files into a zip",
            correctIndex = 1,
            explanation = "The pipe connects standard output of one utility directly into standard input of the next."
        ),
        QuizQuestionEntity(
            id = "q_cs_1",
            tutorialId = "cyber_fundamentals",
            question = "Which MFA factor provides the strongest defense against phishing?",
            optionsPipe = "SMS text codes|4-digit PIN|FIDO2 / Passkey hardware or platform authenticator|Security question",
            correctIndex = 2,
            explanation = "FIDO2/WebAuthn passkeys cryptographically bind authentication to the exact domain, blocking lookalike phishing sites."
        ),
        QuizQuestionEntity(
            id = "q_eh_1",
            tutorialId = "ethical_hacking_guide",
            question = "What is mandatory BEFORE performing any security scan or test on a system?",
            optionsPipe = "Disabling logging|Explicit written authorization and defined scope|Testing during midnight only|Using public Wi-Fi",
            correctIndex = 1,
            explanation = "Written authorization and strict scope boundaries distinguish ethical testing from unauthorized access."
        ),
        QuizQuestionEntity(
            id = "q_nm_1",
            tutorialId = "nmap_scanning",
            question = "Why do raw SYN scans (-sS) fail on standard non-rooted Android devices?",
            optionsPipe = "Android disables TCP entirely|Raw packet injection requires privileged root/CAP_NET_RAW sockets|Nmap only runs on Windows|Wi-Fi chips lack IPv4",
            correctIndex = 1,
            explanation = "Crafting raw SYN packets requires CAP_NET_RAW/root; unprivileged environments use TCP connect (-sT) instead."
        ),
        QuizQuestionEntity(
            id = "q_ws_1",
            tutorialId = "wireshark_analysis",
            question = "Which Wireshark display filter isolates unencrypted HTTP request packets?",
            optionsPipe = "tcp.port == 443|http.request|arp.opcode == 1|icmp.type == 8",
            correctIndex = 1,
            explanation = "http.request filters specifically for plaintext HTTP requests in a packet capture."
        )
    )

    fun tools(): List<ToolEntity> = listOf(
        ToolEntity(
            id = "metasploit",
            name = "Metasploit Framework",
            category = "Exploitation",
            shortDescription = "Modular security verification framework for authorized penetration testing labs.",
            purpose = "Provides a structured database of vulnerability checks, auxiliary scanners, and lab validation modules for authorized assessments.",
            authorizedUse = "Use strictly inside isolated local VMs, CTF sandboxes, or engagements with signed written permission.",
            supportedPlatforms = "Linux (Kali/Ubuntu), macOS, Windows. Partial Ruby setups exist on Termux with high storage overhead.",
            prerequisites = "Ruby runtime, PostgreSQL (optional workspace DB), Git, and basic TCP/IP knowledge.",
            androidLimitations = "Heavy dependencies and raw socket limitations on non-rooted Android make desktop/VM labs strongly preferred.",
            officialDocsUrl = "https://docs.metasploit.com/",
            iconKey = "metasploit",
            isPopular = true,
            sortOrder = 1
        ),
        ToolEntity(
            id = "nmap",
            name = "Nmap",
            category = "Scanning",
            shortDescription = "Industry-standard network discovery and security auditing utility.",
            purpose = "Audits open ports, running service versions, and host availability on authorized networks and localhost.",
            authorizedUse = "Run asset inventories against 127.0.0.1, home lab subnets you own, or explicitly authorized targets.",
            supportedPlatforms = "Linux, macOS, Windows, Termux (unprivileged TCP connect mode).",
            prerequisites = "pkg install nmap (in Termux) or system package manager.",
            androidLimitations = "Non-rooted Android cannot send raw SYN/ICMP OS fingerprinting packets; use -sT (TCP connect).",
            officialDocsUrl = "https://nmap.org/docs.html",
            iconKey = "nmap",
            isPopular = true,
            sortOrder = 2
        ),
        ToolEntity(
            id = "wireshark",
            name = "Wireshark",
            category = "Scanning",
            shortDescription = "Deep packet inspection and protocol analysis suite.",
            purpose = "Captures and dissects network frames to troubleshoot latency, inspect protocols, and detect plaintext leaks.",
            authorizedUse = "Analyze lab PCAP captures or traffic on networks you administer.",
            supportedPlatforms = "Linux, macOS, Windows (GUI + tshark CLI).",
            prerequisites = "Desktop OS with libpcap/Npcap; sample .pcap files for offline study.",
            androidLimitations = "No official full Android Wireshark GUI; live packet capture across apps requires root or VPN-capture APIs. Study PCAPs via tshark/desktop.",
            officialDocsUrl = "https://www.wireshark.org/docs/",
            iconKey = "wireshark",
            isPopular = true,
            sortOrder = 3
        ),
        ToolEntity(
            id = "aircrack",
            name = "Aircrack-ng",
            category = "Wireless",
            shortDescription = "Suite for auditing wireless network configuration and encryption strength.",
            purpose = "Evaluates 802.11 capture files and wireless configuration resilience in controlled lab testbeds.",
            authorizedUse = "Audit ONLY your own test access point and lab wireless interface.",
            supportedPlatforms = "Linux desktop/laptop with compatible monitor-mode Wi-Fi chipset.",
            prerequisites = "External USB Wi-Fi adapter supporting monitor mode & Linux drivers.",
            androidLimitations = "Stock Android internal Wi-Fi chips and non-rooted kernels do NOT support monitor mode or packet injection.",
            officialDocsUrl = "https://www.aircrack-ng.org/documentation.html",
            iconKey = "aircrack",
            isPopular = true,
            sortOrder = 4
        ),
        ToolEntity(
            id = "hashcat",
            name = "Hashcat",
            category = "Exploitation",
            shortDescription = "GPU-accelerated password strength auditing and hash recovery utility.",
            purpose = "Helps security teams audit password policy strength against leaked/test hashes in authorized reviews.",
            authorizedUse = "Test synthetic hashes or authorized audit datasets to enforce stronger password policies.",
            supportedPlatforms = "Linux, Windows, macOS with OpenCL/CUDA GPU drivers.",
            prerequisites = "Modern desktop/server GPU with OpenCL or Vulkan compute drivers.",
            androidLimitations = "Not practical for mobile CPUs/batteries and lacks standard OpenCL desktop drivers on most Android phones.",
            officialDocsUrl = "https://hashcat.net/wiki/",
            iconKey = "hashcat",
            isPopular = true,
            sortOrder = 5
        ),
        ToolEntity(
            id = "burpsuite",
            name = "Burp Suite",
            category = "Exploitation",
            shortDescription = "Web security testing proxy for inspecting HTTP/HTTPS requests and responses.",
            purpose = "Intercepts browser traffic to audit session cookies, headers, CSRF defenses, and input validation in authorized web apps.",
            authorizedUse = "Use against local deliberately vulnerable apps (OWASP Juice Shop, DVWA) or authorized staging apps.",
            supportedPlatforms = "Linux, macOS, Windows (JVM Desktop).",
            prerequisites = "Desktop environment and browser proxy configuration.",
            androidLimitations = "Desktop-only GUI; mobile browsers can route through a desktop Burp proxy only inside a local lab.",
            officialDocsUrl = "https://portswigger.net/burp/documentation",
            iconKey = "burp",
            isPopular = false,
            sortOrder = 6
        ),
        ToolEntity(
            id = "sqlmap",
            name = "SQLMap",
            category = "Exploitation",
            shortDescription = "Educational & authorized database injection auditing tool.",
            purpose = "Verifies whether web parameters properly sanitize SQL queries in authorized test environments.",
            authorizedUse = "Restrict strictly to local test labs and authorized staging environments.",
            supportedPlatforms = "Linux, macOS, Windows, Termux (Python 3).",
            prerequisites = "Python 3.x.",
            androidLimitations = "Runs in Termux via Python for lab targets, though large scans drain battery quickly.",
            officialDocsUrl = "https://github.com/sqlmapproject/sqlmap/wiki",
            iconKey = "sqlmap",
            isPopular = false,
            sortOrder = 7
        ),
        ToolEntity(
            id = "nikto",
            name = "Nikto",
            category = "Scanning",
            shortDescription = "Web server configuration and outdated component scanner.",
            purpose = "Checks web servers in authorized labs for default files, missing security headers, and outdated server banners.",
            authorizedUse = "Audit local web servers you manage (e.g., localhost Apache/Nginx) to harden headers.",
            supportedPlatforms = "Linux, macOS, Termux (Perl).",
            prerequisites = "Perl runtime.",
            androidLimitations = "Generates noisy HTTP traffic; run only against your own lab web servers.",
            officialDocsUrl = "https://github.com/sullo/nikto/wiki",
            iconKey = "nikto",
            isPopular = false,
            sortOrder = 8
        ),
        ToolEntity(
            id = "dirb",
            name = "Dirb",
            category = "Scanning",
            shortDescription = "Web content and directory path discovery tool for authorized audits.",
            purpose = "Identifies forgotten backup paths or unlinked admin routes on your own web applications.",
            authorizedUse = "Audit your own staging sites to remove accidentally exposed files.",
            supportedPlatforms = "Linux, macOS, Termux (C binary).",
            prerequisites = "C compiler or distribution package, small lab wordlist.",
            androidLimitations = "High-rate HTTP requests should never be pointed at public servers.",
            officialDocsUrl = "https://tools.kali.org/web-applications/dirb",
            iconKey = "dirb",
            isPopular = false,
            sortOrder = 9
        ),
        ToolEntity(
            id = "hydra",
            name = "Hydra",
            category = "Exploitation",
            shortDescription = "Authentication rate-limit and credential-policy testing tool.",
            purpose = "Tests whether local lab services enforce account lockouts and rate limiting against weak credentials.",
            authorizedUse = "Use solely on local VMs/containers to verify fail2ban and lockout rules.",
            supportedPlatforms = "Linux, macOS, Termux.",
            prerequisites = "C/libssh dependencies.",
            androidLimitations = "Unauthorized login attempts violate computer misuse laws and trigger lockouts.",
            officialDocsUrl = "https://github.com/vanhauser-thc/thc-hydra",
            iconKey = "hydra",
            isPopular = false,
            sortOrder = 10
        ),
        ToolEntity(
            id = "john",
            name = "John the Ripper",
            category = "Exploitation",
            shortDescription = "Open-source password strength auditing suite.",
            purpose = "Identifies weak passwords in authorized shadow/test files so defenders can enforce stronger policies.",
            authorizedUse = "Verify password complexity on synthetic lab datasets only.",
            supportedPlatforms = "Linux, macOS, Windows, Termux.",
            prerequisites = "GCC/OpenSSL build or distro package.",
            androidLimitations = "Mobile CPUs throttle under sustained hashing; use desktop/lab servers.",
            officialDocsUrl = "https://www.openwall.com/john/doc/",
            iconKey = "john",
            isPopular = false,
            sortOrder = 11
        ),
        ToolEntity(
            id = "gobuster",
            name = "Gobuster",
            category = "Scanning",
            shortDescription = "Fast Go-based URI and DNS subdomain enumeration utility.",
            purpose = "Audits exposed paths and DNS records on domains you own and administer.",
            authorizedUse = "Verify internal lab routing and DNS hygiene.",
            supportedPlatforms = "Linux, macOS, Windows, Termux (Go).",
            prerequisites = "Go toolchain or prebuilt binary for your architecture.",
            androidLimitations = "Ensure DNS/HTTP targets belong exclusively to your authorized scope.",
            officialDocsUrl = "https://github.com/OJ/gobuster",
            iconKey = "gobuster",
            isPopular = false,
            sortOrder = 12
        )
    )

    fun cyberTopics(): List<CyberTopicEntity> = listOf(
        CyberTopicEntity(
            id = "security_basics",
            title = "Security Basics",
            subtitle = "Fundamental concepts",
            summary = "Build strong personal and device security habits: least privilege, password managers, MFA, encrypted backups, and timely patching.",
            defensiveChecklistPipe = listOf(
                "Use unique 14+ character passphrases in a reputable password manager",
                "Enable app-based TOTP or FIDO2 passkey multi-factor authentication",
                "Keep Android OS, browsers, and Termux packages patched",
                "Verify SHA-256 checksums before trusting downloaded archives",
                "Maintain encrypted offline/cloud backups for recovery"
            ).joinToString("|"),
            labGuidance = "Practice calculating SHA-256 hashes and checking file permissions locally on sample files.",
            iconKey = "shield_check",
            sortOrder = 1
        ),
        CyberTopicEntity(
            id = "network_security",
            title = "Network Security",
            subtitle = "Secure your network",
            summary = "Protect local networks with WPA3 Wi-Fi encryption, firewalling unused ports, DNS-over-HTTPS, and VPNs on untrusted networks.",
            defensiveChecklistPipe = listOf(
                "Disable WPS and legacy WEP/WPA2-TKIP on home routers; prefer WPA3",
                "Change default router admin credentials and disable WAN remote admin",
                "Segregate IoT devices onto a guest VLAN",
                "Audit listening services on localhost to ensure only expected ports are open",
                "Prefer TLS 1.3 and HTTPS-only browsing"
            ).joinToString("|"),
            labGuidance = "Inspect your own localhost open ports and review router firewall settings responsibly.",
            iconKey = "network",
            sortOrder = 2
        ),
        CyberTopicEntity(
            id = "web_security",
            title = "Web Application Security",
            subtitle = "Protect web apps",
            summary = "Understand the OWASP Top 10 defenses: parameterized SQL queries, output encoding against XSS, CSRF tokens, and secure HTTP headers.",
            defensiveChecklistPipe = listOf(
                "Use parameterized queries / prepared statements to prevent SQL Injection",
                "Apply Content-Security-Policy (CSP) and context-aware output escaping",
                "Set HttpOnly, Secure, and SameSite=Strict/Lax on session cookies",
                "Validate authorization server-side on every API endpoint",
                "Enforce strict rate limiting on login and password-reset endpoints"
            ).joinToString("|"),
            labGuidance = "Run OWASP Juice Shop or DVWA strictly on localhost (127.0.0.1) to test defenses safely.",
            iconKey = "web",
            sortOrder = 3
        ),
        CyberTopicEntity(
            id = "penetration_testing",
            title = "Penetration Testing",
            subtitle = "Test and find vulnerabilities",
            summary = "Learn the ethical assessment workflow from written scoping and threat modeling to safe validation and remediation reporting.",
            defensiveChecklistPipe = listOf(
                "Never test any host or IP without explicit written permission",
                "Document exact in-scope targets, testing hours, and emergency contacts",
                "Use isolated local VMs or authorized CTF platforms for practice",
                "Keep detailed logs of every command executed during an assessment",
                "Deliver clear remediation guidance alongside every finding"
            ).joinToString("|"),
            labGuidance = "Always verify scope confirmation before running any lab scanning exercise.",
            iconKey = "pentest",
            sortOrder = 4
        ),
        CyberTopicEntity(
            id = "digital_forensics",
            title = "Digital Forensics",
            subtitle = "Investigate digital evidence",
            summary = "Preserve evidence integrity using cryptographic hashes, timeline reconstruction, log correlation, and read-only artifact analysis.",
            defensiveChecklistPipe = listOf(
                "Compute SHA-256 hashes immediately before and after imaging artifacts",
                "Work exclusively on verified copies—never alter original evidence",
                "Normalize all log timestamps to UTC for accurate timeline analysis",
                "Preserve volatile memory and active network state in incident response",
                "Maintain a strict chain-of-custody log for every artifact"
            ).joinToString("|"),
            labGuidance = "Practice hashing sample log files and correlating timestamps using grep and awk.",
            iconKey = "forensics",
            sortOrder = 5
        )
    )

    // Real, trusted HTTPS documentation & open-source educational cheatsheets (no fake files/URLs!)
    fun catalogResources(): List<CatalogResourceEntity> = listOf(
        CatalogResourceEntity(
            id = "res_owasp_cheatsheet_index",
            title = "OWASP Cheat Sheet Series (README)",
            category = "Resources",
            description = "Official OWASP defensive security cheatsheet index from GitHub.",
            httpsUrl = "https://raw.githubusercontent.com/OWASP/CheatSheetSeries/master/README.md",
            fileName = "OWASP-Security-Cheatsheets-README.md",
            mimeType = "text/markdown",
            expectedSizeLabel = "~14 KB",
            sha256 = "",
            publisher = "OWASP Foundation (GitHub)"
        ),
        CatalogResourceEntity(
            id = "res_linux_bash_guide",
            title = "Termux & Bash Reference Guide",
            category = "Scripts",
            description = "Official Termux packages repository README & safe build guidelines.",
            httpsUrl = "https://raw.githubusercontent.com/termux/termux-packages/master/README.md",
            fileName = "Termux-Packages-Reference.md",
            mimeType = "text/markdown",
            expectedSizeLabel = "~10 KB",
            sha256 = "",
            publisher = "Termux Open Source (GitHub)"
        ),
        CatalogResourceEntity(
            id = "res_nmap_reference",
            title = "Nmap Official README & Documentation",
            category = "Tools",
            description = "Official Nmap project README and usage safety overview.",
            httpsUrl = "https://raw.githubusercontent.com/nmap/nmap/master/README.md",
            fileName = "Nmap-Project-README.md",
            mimeType = "text/markdown",
            expectedSizeLabel = "~8 KB",
            sha256 = "",
            publisher = "Nmap Project (GitHub)"
        ),
        CatalogResourceEntity(
            id = "res_wireshark_notes",
            title = "Wireshark Display Filter & Study Guide",
            category = "Resources",
            description = "Official Wireshark repository README & protocol study overview.",
            httpsUrl = "https://raw.githubusercontent.com/wireshark/wireshark/master/README.md",
            fileName = "Wireshark-Overview-README.md",
            mimeType = "text/markdown",
            expectedSizeLabel = "~9 KB",
            sha256 = "",
            publisher = "Wireshark Foundation (GitHub)"
        )
    )
}
