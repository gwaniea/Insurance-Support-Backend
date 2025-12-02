## Praktikum 09

1. Bukti screenshot berhasil melakukan deploy Sidating BE1, BE2 dan FE, serta BE dan FE Tugas Individu

Jawab:
1. Sidating
- Backend 1:
![img_2.png](img_2.png)
![img_3.png](img_3.png)
- backend 2:
![img_4.png](img_4.png)
![img_5.png](img_5.png)
- Test Cross BE1-BE2:
![img_6.png](img_6.png)
![img_7.png](img_7.png)
- Frontend:
![img_8.png](img_8.png)
2. TI
- Backend:
![img.png](img.png)
- Frontend
![img_1.png](img_1.png)
2. gambar pipeline CI/CD pada TI springboot

Jawab:
![img_9.png](img_9.png)
Penjelasan:
1) Development Phase
Developer menulis kode di local, melakukan commit ke Git, dan push ke branch feat/praktikum-9 di GitLab. Push ini akan otomatis men-trigger pipeline GitLab CI/CD.
2) Stage 1 - Build: GitLab Runner menggunakan Gradle image untuk build aplikasi Spring Boot
Menjalankan ./gradlew clean bootJar untuk menghasilkan file app.jar
Artifact yang dihasilkan (app.jar, Dockerfile, file k8s) disimpan untuk digunakan stage berikutnya
3) Stage 2 - Docker Push: Membuat Docker image dari Dockerfile menggunakan Docker-in-Docker. Image berisi JRE 21 dan app.jar yang sudah di-build. Image diberi tag unik sesuai commit hash (misal: username/ti-app:a1b2c3d). Image di-push ke Docker Hub sebagai registry
4) Stage 3 - Deploy: Generate file secret.yaml berisi variabel sensitif (database password, JWT secret, CORS). Generate file config.yaml berisi variabel konfigurasi (database URL, username). Update deployment.yaml dengan tag image terbaru dari Docker Hub. SSH ke EC2 instance dan transfer semua file konfigurasi Kubernetes. Jalankan kubectl apply untuk setiap file konfigurasi secara berurutan
5) AWS EC2 (K3s Cluster): K3s cluster pull image terbaru dari Docker Hub. Kubernetes membuat/update pods berdasarkan deployment.yaml. Service ClusterIP dibuat untuk internal routing. Ingress mengatur routing dari domain eksternal ke service. Aplikasi berjalan dalam pod dengan environment variables yang sudah dikonfigurasi
6) Production Access: Aplikasi dapat diakses oleh frontend via domain http://2306245466-be.hafizmuh.site. Traffic dari internet masuk via Ingress, diteruskan ke Service, kemudian ke Pod. Aplikasi siap menerima request dari user atau frontend

3. gambar pipeline CI/CD Improvement
![img_10.png](img_10.png)
Jawab:

1) Code Quality Stage
Improvement:
- Melakukan analisis kualitas kode 
- Checkstyle untuk menjaga coding standards 
- Melalukan deteksi bug potensial
Manfaat:
- Mendeteksi code smell dan technical debt sejak dini 
- Mencegah security vulnerabilities masuk ke production 
- Menjaga code maintainability 
- Menerapkan quality gate sebelum build
2) Enhanced Build Stage
Improvement:
- Gradle dependency caching untuk build lebih cepat
- Build metadata generation (version, timestamp, git info)
- Better artifact management
Manfaat:
- Pipeline execution lebih cepat 40-60% 
- Traceability lebih baik dengan metadata 
- Resource server lebih efisien
3) Comprehensive Testing Stage
Improvement:
- Unit Tests dengan JaCoCo coverage report 
- Integration Tests untuk test database dan API 
- Contract Tests untuk verify API contracts antar services 
- Security Tests dengan OWASP ZAP untuk detect vulnerabilities 
- Automated test report generation
Manfaat:
- Confidence level lebih tinggi sebelum deploy 
- Mendeteksi bug lebih awal 
- Mengurangi production bugs hingga 70%
4) Docker Image Security Scan
Improvement:
- Trivy scanner untuk scan vulnerabilities di Docker image 
- Multi-tagging strategy (commit SHA, version tag, latest)
- Optimized multi-stage build untuk smaller image size
Manfaat:
- Mencegah vulnerable images masuk production 
- Better version management
5) Staging Environment Deployment
Improvement:
- Deploy ke staging namespace terlebih dahulu 
- Smoke tests otomatis di staging 
- Performance tests dengan k6/JMeter (load test 100 users)
- Verify response time dan error rate
Manfaat:
- Catch production issues di staging environment 
- Zero risk deployment ke production 
- Performance validation sebelum production
6) Enhanced Production Deployment
Improvement:
- Automatic backup sebelum deployment
- Rollout monitoring real-time 
- Post-deployment verification otomatis
Manfaat:
- zero-downtime deployment 
- Easy rollback jika ada masalah 

Setelah itu, proses dilanjutkan seperti pada nomor sebelumnya sampai akhirnya bisa diakses oleh frontend.

4. Pada EC2 instance yang kalian gunakan, kalian diperintahkan untuk mengaitkan dengan Elastic IP. Mengapa demikian ? Lalu apa yang terjadi jika kalian tidak mengaitkan instance dengan Elastic IP?

Jawab:
Elastic IP diperlukan karena AWS Academy memiliki durasi aktif terbatas (4 jam). Ketika AWS Academy dimatikan dan dihidupkan kembali, IP publik instance EC2 akan berubah secara otomatis. Dengan mengaitkan Elastic IP, instance mendapatkan alamat IP statis yang tidak berubah meskipun AWS Academy restart.

Tanpa Elastic IP, setiap kali AWS Academy dimatikan dan dihidupkan kembali:
- IP publik instance berubah 
- Konfigurasi DNS domain (hafizmuh.site) harus diupdate manual setiap kali 
- Pipeline deployment akan gagal karena domain mengarah ke IP lama 
- Koneksi database dari aplikasi akan terputus 
- Manajemen deployment menjadi sangat merepotkan dan tidak praktis
5. Apa perbedaan utama dari penggunaan Docker dan Kubernetes pada praktikum ini?

Jawab:

Docker:
- Berfungsi untuk containerization (membungkus aplikasi beserta dependensinya)
- Menghasilkan image yang portable dan konsisten di berbagai environment 
- Menjalankan container secara individual 
- Fokus pada packaging dan runtime environment

Kubernetes (K3s):
- Berfungsi untuk orchestration (mengelola dan mengatur container)
- Mengatur deployment, scaling, load balancing, dan health monitoring 
- Mengelola multiple containers sebagai satu kesatuan (pods)
- Menyediakan service discovery, automatic restart, dan resource management 
- Fokus pada automation dan high availability

Docker membuat image aplikasi, sedangkan Kubernetes menjalankan dan mengelola image tersebut di server dengan fitur seperti auto-restart, service networking, dan ingress routing.

6. Dari keseluruhan pipeline yang dibuat, menurutmu proses mana yang paling penting dan mengapa?

Jawab:

Proses Deploy adalah yang paling penting karena:
- Titik kritis implementasi: Di sinilah semua hasil build dan containerization diterapkan ke production 
- Menghubungkan semua komponen: Mengintegrasikan image Docker, konfigurasi Kubernetes, secrets, dan infrastructure 
- Menentukan keberhasilan akhir: Build dan docker-push bisa sukses, tapi jika deploy gagal, aplikasi tidak akan accessible 
- Complexity tertinggi: Melibatkan SSH ke server, kubectl apply, secret management, dan DNS configuration 
- Impact langsung ke user: Hanya setelah deploy berhasil, aplikasi benar-benar bisa diakses oleh end user

Meskipun build dan docker-push penting, mereka adalah tahap preparasi. Deploy adalah tahap yang benar-benar menghidupkan aplikasi di production environment.
7. Pada konfigurasi kubernetes, sebenarnya kalian menggunakan 5 file konfigurasi 3 pada repository folder k8s dan 2 (secret.yaml & config.yaml) dibuat pada .gitlab-ci.yml. Buatkan penjelasan kegunaan dari kelima file tersebut!

Jawab:

1. deployment.yaml (di folder k8s)
- Mendefinisikan bagaimana aplikasi dijalankan dalam cluster 
- Mengatur jumlah replicas, container image, ports, dan environment variables 
- Menentukan resource limits (CPU, memory)
- Mengatur health checks dan restart policies

2. service.yaml (di folder k8s)
- Membuat ClusterIP service untuk expose pods ke dalam cluster 
- Mendefinisikan port mapping antara service dan pods 
- Memungkinkan pods diakses melalui nama service yang konsisten 
- Menyediakan load balancing internal antar pods

3. ingress.yaml (di folder k8s)
- Mengatur routing traffic dari luar cluster ke service internal 
- Mendefinisikan domain dan path untuk mengakses aplikasi 
- Mengkonfigurasi SSL/TLS certificates (jika ada)
- Berfungsi sebagai "gerbang masuk" dari internet ke aplikasi

4. secret.yaml (dibuat di .gitlab-ci.yml)
- Menyimpan data sensitif seperti database password, JWT secret key, CORS origins 
- Data di-encode secara otomatis oleh Kubernetes 
- Diinjeksi ke pods sebagai environment variables 
- Tidak di-commit ke repository untuk keamanan

5. config.yaml (dibuat di .gitlab-ci.yml)
- Menyimpan konfigurasi non-sensitif seperti database URL, username 
- Dipisahkan dari secret untuk memudahkan management 
- Dapat diubah tanpa rebuild image 
- Diinjeksi ke pods sebagai environment variables

8. Tanpa kalian sadari konfigurasi yang sudah kalian lakukan baik untuk docker database maupun deployment kubernetes sudah menerapkan start on restart, padahal by default docker dan kubernetes tidak menerapkan ini (jika server dimatikan lalu dinyalakan ulang service tetap mati dan harus dinyalakan ulang). Jelaskan dibagian mana sistem start on restart ini kalian terapkan dan bagaimana diterapkannya?

Jawab:

1. Docker Database

Diterapkan pada file docker-compose.yml dan command Docker:
```
restart: 'no'  
```
Kemudian diubah dengan command:
```
bashsudo systemctl enable docker
sudo systemctl start docker
docker update --restart=always ubuntu-sidating-app-db-1
```

- systemctl enable docker: Docker service akan start otomatis saat server boot 
- docker update --restart=always: Container akan restart otomatis jika crash atau server reboot

2. Kubernetes Deployment

Diterapkan secara implisit di deployment.yaml:
```
spec:
replicas: 1  # Kubernetes akan maintain jumlah pod yang diinginkan
```
- Kubernetes secara default memiliki desired state management 
- Jika pod crash atau server restart, Kubernetes controller akan otomatis membuat pod baru 
- Selama K3s service aktif (sudo systemctl enable k3s), semua deployment akan di-restore
9. Apa keuntungan dari menerapkan kubernetes pada proses deployment kalian, dibandingkan langsung run image docker saja di server?

Jawab:

Keuntungan menggunakan Kubernetes:
- Automatic Recovery: Jika container crash, Kubernetes otomatis restart tanpa manual intervention 
- Service Discovery: Pods bisa saling komunikasi menggunakan service name, tidak perlu hardcode IP 
- Load Balancing: Traffic otomatis didistribusikan ke multiple replicas (jika ada)
- Rolling Updates: Update aplikasi tanpa downtime dengan deployment strategy 
- Resource Management: Bisa set CPU/memory limits dan requests per container 
- Declarative Configuration: Cukup define desired state, Kubernetes akan maintain-nya 
- Ingress Management: Routing berbasis domain dan path lebih mudah dengan Ingress controller 
- Scalability: Mudah scale horizontal dengan mengubah replicas 
- Health Checks: Built-in liveness dan readiness probes 
- Centralized Management: Satu command kubectl apply untuk update semua komponen

Jika run Docker langsung:
- Harus manual restart jika crash 
- Harus manual manage networking antar containers 
- No automatic load balancing 
- Update requires manual stop-start dengan downtime 
- Sulit manage multiple services secara konsisten
10. Jelaskan perbedaan antara ketiga tipe service dari kubernetes, yaitu ClusterIP, NodePort dan LoadBalancer ? Dan kira-kira mengapa menggunakan ClusterIP merupakan pilihan yang sesuai untuk praktikum ini?

Jawab:

1. ClusterIP (Default):
- Scope: Internal cluster only 
- Access: Hanya bisa diakses dari dalam cluster oleh pods lain 
- Use case: Inter-service communication (BE1 ↔ BE2)
- IP: Virtual IP yang hanya valid di dalam cluster

2. NodePort:
- Scope: Expose ke luar cluster via port di setiap node 
- Access: Bisa diakses via <NodeIP>:<NodePort>
- Use case: Development/testing, atau ketika tidak ada LoadBalancer 
- Port range: 30000-32767

3. LoadBalancer:
- Scope: Expose ke internet via cloud load balancer 
- Access: Mendapat external IP dari cloud provider (AWS ELB, GCP LB)
- Use case: Production untuk aplikasi public-facing 
- Cost: Biasanya berbayar per load balancer

ClusterIP merupakan pilihan yang sesuai untuk praktikum ini sebab:
- Cost-effective: Tidak perlu provisioning load balancer eksternal yang mahal 
- Simple architecture: Ingress Traefik sudah handle routing dari internet 
- Security: Service tidak terexpose langsung ke internet, hanya via Ingress 
- Best practice: ClusterIP + Ingress adalah pattern standard untuk Kubernetes 
- Flexibility: Ingress bisa routing multiple services dengan satu entry point 
- TLS termination: SSL certificates dihandle di Ingress level, bukan per service

Dengan ClusterIP, Ingress menjadi satu-satunya gerbang masuk, memberikan kontrol terpusat untuk routing, TLS, dan access control.
11. Apa pelajaran terpenting yang kamu dapatkan dari proses deployment otomatis ini, dan bagaimana konsep CI/CD bisa diterapkan pada proyek lain?

Jawab:

Automation adalah kunci untuk development yang sustainable dan scalable. Dengan CI/CD, proses yang tadinya memakan waktu berjam-jam (build, test, package, deploy) bisa dilakukan dalam hitungan menit hanya dengan git push. Ini mengubah mindset dari deployment adalah event besar yang jarang menjadi deployment adalah rutinitas yang sering dan aman.
Penerapan CI/CD pada Proyek Lain:

1. Mobile App Development:
CI: Build APK/IPA, run unit tests, static analysis
CD: Deploy ke TestFlight/Google Play Beta
Benefit: QA team selalu punya latest build untuk testing
2. Machine Learning Projects:
CI: Train model, validate accuracy metrics, run inference tests
CD: Deploy model ke serving infrastructure (TensorFlow Serving, SageMaker)
Benefit: Model updates tanpa manual deployment
3. Microservices Architecture:
CI: Build & test setiap service independently
CD: Deploy ke staging lalu production dengan approval gates
Benefit: Team bisa deploy service mereka tanpa koordinasi besar-besaran
4. Static Website/Documentation:
CI: Build site, check broken links, validate content
CD: Deploy ke CDN (Netlify, Vercel, S3+CloudFront)
Benefit: Content updates langsung live dalam menit
5. Data Pipeline:
CI: Validate SQL queries, test ETL logic
CD: Deploy Airflow DAGs atau Apache Spark jobs
Benefit: Data pipeline updates tanpa production downtime

