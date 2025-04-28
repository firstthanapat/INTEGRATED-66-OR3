FROM mysql:8.0

ENV MYSQL_ROOT_PASSWORD=rootpassword
ENV MYSQL_DATABASE=integrated
ENV MYSQL_USER=test
ENV MYSQL_PASSWORD=test1234
ENV TZ=UTC

COPY init.sql /docker-entrypoint-initdb.d/
