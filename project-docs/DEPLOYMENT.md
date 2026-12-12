# Deployment

How the server the app runs on is set up, so it can be rebuilt. It is a demo server, not production.

The config files are in `deploy/`, copies of the ones on the server. Change both together. This repository is public:
never add the server's address, passwords or other secrets.

## Overview
* A VPS with Ubuntu 26.04 (x86_64), 2 cores and 4 GB of RAM.
* Everything runs as one unprivileged user, `claude`, without `sudo`, installed under its home folder and started by
  its systemd user services. Only Docker needs root to be installed.
* Caddy is the only public entrance, on port 8080 over plain HTTP (no domain yet; ports 80 and 443 need root). MySQL
  and the app listen on 127.0.0.1 only.
  * `/`: list of the apps (`deploy/portal.html`).
  * `/todo-app/`: the app, its web app and Swagger UI.
  * Any other path: 404.
* Rate limits per client IP: 100 requests per minute, and 5 per second not counting the files of the web app and
  Swagger UI (a page load asks for more than 5 at once).
* The app runs with no Spring profile set, so as `local`: the web app and Swagger UI are served, which `prod` turns off.
  The datasource comes from environment variables. It has no login, so it must only hold made-up data.

| What | Version | Where (in the user's home) |
|---|---|---|
| Java (Temurin) | 25.0.5.1 | `apps/jdk` |
| MySQL | 8.4.13 | `apps/mysql`, data in `data/mysql` |
| Caddy, with `mholt/caddy-ratelimit` v0.1.0 | 2.11.9 | `apps/caddy/bin` |
| The app | built from `main` | `apps/todo-app/todo-app.jar` |

## Files

| In `deploy/` | On the server |
|---|---|
| `my.cnf` | `apps/etc/my.cnf` |
| `Caddyfile` | `apps/etc/Caddyfile` |
| `portal.html` | `apps/portal/index.html` |
| `mysql.service`, `caddy.service`, `todo-app.service` | `.config/systemd/user/` |

Not in the repository, because they hold passwords (both `chmod 600`):
* `.my.cnf`: MySQL root login.
* `apps/etc/todo-app.env`: the app's settings.

## Rebuilding
Commands run as `claude` in its home folder, unless said otherwise. Verify every download against its publisher's
checksum or signature.

1. Folders: `mkdir -p apps/{lib,run,etc,portal,todo-app,caddy/bin} data .local/bin .config/systemd/user`, and copy the
   files of the table above into place.
2. Java: unpack the Temurin JDK for Linux x64 (adoptium.net) and link it as `apps/jdk`.
3. MySQL: unpack the "Linux - Generic" x86_64 tarball (dev.mysql.com) into `apps/` and link it as `apps/mysql`. It
   looks for a library under its old name:
   `ln -s /usr/lib/x86_64-linux-gnu/libaio.so.1t64 apps/lib/libaio.so.1`, and `export LD_LIBRARY_PATH=$HOME/apps/lib`.
4. Initialize MySQL and set the root password before it listens on the network:
   * `apps/mysql/bin/mysqld --defaults-file=$HOME/apps/etc/my.cnf --initialize-insecure`
   * Start it with the same `--defaults-file` plus `--skip-networking`, in the background.
   * `ALTER USER 'root'@'localhost' IDENTIFIED BY '<random password>';`, save it in `.my.cnf` (below) and shut it down
     with `apps/mysql/bin/mysqladmin shutdown`.

   ```
   [client]
   user=root
   password=<password>
   socket=/home/claude/apps/run/mysql.sock
   ```
5. The app's database, with a new random password:

   ```sql
   CREATE DATABASE todoapp;
   CREATE USER 'todoapp'@'127.0.0.1' IDENTIFIED BY '<password>';
   GRANT ALL PRIVILEGES ON todoapp.* TO 'todoapp'@'127.0.0.1';
   ```

   and `apps/etc/todo-app.env`:

   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/todoapp
   SPRING_DATASOURCE_USERNAME=todoapp
   SPRING_DATASOURCE_PASSWORD=<password>
   SERVER_ADDRESS=127.0.0.1
   SERVER_PORT=8081
   ```
6. Caddy: the official binary has no rate limiter, so build it with a Go toolchain (go.dev; it can be deleted
   afterwards):
   `go run github.com/caddyserver/xcaddy/cmd/xcaddy@v0.4.7 build v2.11.9 --with github.com/mholt/caddy-ratelimit@v0.1.0 --output apps/caddy/bin/caddy`
7. Copy the jar (see Deploying a new version).
8. Start the services, and keep them running after logout and across reboots:

   ```
   loginctl enable-linger
   systemctl --user daemon-reload
   systemctl --user enable --now mysql caddy todo-app
   ```

## Deploying a new version
It is not automatic. From an up-to-date `main` on your machine, where `<server>` is the SSH destination of `claude`:

```
./mvnw clean package
scp target/todo-app-*.jar <server>:apps/todo-app/todo-app.jar
ssh <server> 'systemctl --user restart todo-app'
```

Flyway applies new migrations when the app starts. Logs: `journalctl --user -u todo-app`.

Another app gets its own service, a path in `deploy/Caddyfile` and a link in `deploy/portal.html`. After changing the
Caddyfile: `systemctl --user restart caddy`.

## Docker
Rootless Docker is installed for `claude`; the app does not use it.
1. As an administrator: install Docker from its official apt repository (docs.docker.com/engine/install/ubuntu),
   including `docker-ce-rootless-extras`, `uidmap` and `dbus-user-session`, and disable the system-wide daemon:
   `sudo systemctl disable --now docker.service docker.socket`.
2. As `claude`: `dockerd-rootless-setuptool.sh install`, and in `.profile`
   `export DOCKER_HOST=unix:///run/user/$(id -u)/docker.sock`.

Publish container ports on `127.0.0.1` only: a published port listens on every address by default.
