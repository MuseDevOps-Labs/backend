from pathlib import Path

Path("images").mkdir(exist_ok=True)

svg = r'''<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="1050" viewBox="0 0 1600 1050">
<defs>
  <linearGradient id="bg" x2="1" y2="1">
    <stop stop-color="#101c35"/>
    <stop offset="1" stop-color="#172b4d"/>
  </linearGradient>
  <linearGradient id="blue" x2="1" y2="1">
    <stop stop-color="#2563eb"/><stop offset="1" stop-color="#0ea5e9"/>
  </linearGradient>
  <marker id="arrow" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto">
    <path d="M0 0 L0 6 L9 3 z" fill="#67b7ff"/>
  </marker>
  <style>
    text{font-family:Arial,sans-serif;fill:#f1f5f9}
    .muted{fill:#a9bad1}
    .section{font-size:21px;font-weight:bold;letter-spacing:2px;fill:#67b7ff}
    .heading{font-size:25px;font-weight:bold}
    .body{font-size:17px}
    .small{font-size:15px}
    .card{fill:#1e3558;stroke:#45658d;stroke-width:2}
    .line{stroke:#67b7ff;stroke-width:3;fill:none;marker-end:url(#arrow)}
  </style>
</defs>
<rect width="1600" height="1050" rx="24" fill="url(#bg)"/>
<text x="800" y="65" text-anchor="middle" font-size="38" font-weight="bold">ZENPHARMA</text>
<text x="800" y="103" text-anchor="middle" font-size="20" class="muted">Cloud-Native Pharmaceutical Management Platform</text>

<rect x="70" y="135" width="1460" height="115" rx="16" class="card"/>
<text x="105" y="174" class="section">01 / CLIENT ACCESS</text>
<rect x="115" y="190" width="1370" height="43" rx="9" fill="#263f65"/>
<text x="800" y="219" text-anchor="middle" class="body">Web Application  •  REST API  •  HTTPS / JSON</text>

<path d="M800 250 V285" class="line"/>
<rect x="570" y="290" width="460" height="85" rx="14" fill="url(#blue)"/>
<text x="800" y="325" text-anchor="middle" class="heading">API GATEWAY</text>
<text x="800" y="352" text-anchor="middle" class="body">Spring Cloud Gateway • Port 8080</text>

<path d="M800 375 V405 H255 V435 M800 405 V435 M800 405 H1345 V435" class="line"/>
<text x="800" y="425" text-anchor="middle" class="small muted">SERVICE ROUTING</text>

<text x="90" y="470" class="section">02 / MICROSERVICES</text>
<g>
  <rect x="75" y="490" width="345" height="105" rx="13" class="card"/>
  <text x="247" y="528" text-anchor="middle" class="heading">Auth Service</text>
  <text x="247" y="558" text-anchor="middle" class="body muted">Java 17 • JWT • :8081</text>
  <rect x="445" y="490" width="345" height="105" rx="13" class="card"/>
  <text x="617" y="528" text-anchor="middle" class="heading">Drug Catalog</text>
  <text x="617" y="558" text-anchor="middle" class="body muted">Java 17 • :8082</text>
  <rect x="815" y="490" width="345" height="105" rx="13" class="card"/>
  <text x="987" y="528" text-anchor="middle" class="heading">Inventory Service</text>
  <text x="987" y="558" text-anchor="middle" class="body muted">Java 17 • :8083</text>
  <rect x="1185" y="490" width="345" height="105" rx="13" class="card"/>
  <text x="1357" y="528" text-anchor="middle" class="heading">Supplier Service</text>
  <text x="1357" y="558" text-anchor="middle" class="body muted">Java 17 • :8084</text>

  <rect x="75" y="615" width="440" height="105" rx="13" class="card"/>
  <text x="295" y="653" text-anchor="middle" class="heading">Manufacturing Service</text>
  <text x="295" y="683" text-anchor="middle" class="body muted">Java 17 • :8085</text>
  <rect x="580" y="615" width="440" height="105" rx="13" class="card"/>
  <text x="800" y="653" text-anchor="middle" class="heading">Quality Control Service</text>
  <text x="800" y="683" text-anchor="middle" class="body muted">Java 17 • :8086</text>
  <rect x="1085" y="615" width="440" height="105" rx="13" class="card"/>
  <text x="1305" y="653" text-anchor="middle" class="heading">Notification Service</text>
  <text x="1305" y="683" text-anchor="middle" class="body muted">Node.js 22 • :3000</text>
</g>

<path d="M800 720 V755" class="line"/>
<rect x="75" y="765" width="1450" height="105" rx="15" class="card"/>
<text x="110" y="800" class="section">03 / DATA LAYER</text>
<rect x="115" y="815" width="850" height="40" rx="8" fill="#254c55"/>
<text x="540" y="842" text-anchor="middle" class="body">PostgreSQL • Persistent Service Data</text>
<rect x="1000" y="815" width="480" height="40" rx="8" fill="#51456e"/>
<text x="1240" y="842" text-anchor="middle" class="body">H2 • QC Service</text>

<text x="90" y="920" class="section">04 / DELIVERY &amp; CLOUD PLATFORM</text>
<g>
  <rect x="75" y="940" width="340" height="75" rx="12" class="card"/>
  <text x="245" y="972" text-anchor="middle" class="heading">GitHub Actions</text>
  <text x="245" y="998" text-anchor="middle" class="small muted">CI • Tests • Security</text>
  <rect x="445" y="940" width="340" height="75" rx="12" class="card"/>
  <text x="615" y="972" text-anchor="middle" class="heading">Docker + Amazon ECR</text>
  <text x="615" y="998" text-anchor="middle" class="small muted">Build • Scan • Store</text>
  <rect x="815" y="940" width="340" height="75" rx="12" class="card"/>
  <text x="985" y="972" text-anchor="middle" class="heading">AWS EKS</text>
  <text x="985" y="998" text-anchor="middle" class="small muted">Kubernetes Runtime</text>
  <rect x="1185" y="940" width="340" height="75" rx="12" class="card"/>
  <text x="1355" y="972" text-anchor="middle" class="heading">Terraform + Argo CD</text>
  <text x="1355" y="998" text-anchor="middle" class="small muted">IaC • GitOps Delivery</text>
</g>
</svg>'''

Path("images/backend_architecture.svg").write_text(svg, encoding="utf-8")
print("Created images/backend_architecture.svg")
print(f"Size: {Path('images/backend_architecture.svg').stat().st_size} bytes")
