1. Gen file private.key, crt. Cấu hình thông tin company tại file cert.conf 
- Câu lệnh: openssl req -x509 -nodes -days 365 -newkey rsa:2048 -keyout private.key -out certificate.crt -config cert.conf -extensions v3_req

2. Gen file pfx (đặt password cho file pfx)
- Câu lệnh:   openssl pkcs12 -export  -out certificate.pfx -inkey private.key -in certificate.crt -name "Self-Signed Cert" -passout pass:123456

