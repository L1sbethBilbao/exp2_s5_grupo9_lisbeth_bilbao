#!/bin/sh
set -e
# OpenVAS "ICMP Timestamp Reply Information Disclosure": drop timestamp requests (type 13)
# so the kernel does not reply with type 14. Requires NET_ADMIN on the service.
if iptables -C INPUT -p icmp --icmp-type 13 -j DROP 2>/dev/null; then
  :
elif iptables -A INPUT -p icmp --icmp-type 13 -j DROP 2>/dev/null; then
  :
else
  echo "WARN: could not apply iptables ICMP filter (missing NET_ADMIN?)"
fi
exec su-exec spring:spring java -jar /app/app.jar
