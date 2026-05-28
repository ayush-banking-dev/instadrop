# 📦 Instadrop - Temporary File Sharing Application

A professional and secure backend REST API system for temporary file sharing, allowing users to upload files with expiration time-limits and optional password protection.

## 🚀 Features

* **Secure File Upload:** Endpoint to upload files securely and receive a unique shareable download link.
* **Auto-Expiry & Cleanup:** Background service running on Spring Scheduler that automatically deletes files from the server and database after 24 hours.
* **Password Protection:** Optional security layer allowing users to password-protect their shared links.
* **Dynamic File I/O Management:** Automatically generates storage directories inside the local file system (`C:/fileshare_uploads/`) on runtime.
* **Robust Database Integration:** Utilizes Spring Data JPA/Hibernate for tracking file entities, status, and metadata efficiently.
