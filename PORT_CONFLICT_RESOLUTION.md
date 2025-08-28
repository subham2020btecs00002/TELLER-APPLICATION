# MySQL Port Conflict Resolution

## Issue

When trying to run the Docker containers, you encountered the following error:

```
Error response from daemon: ports are not available: exposing port TCP 0.0.0.0:3306 -> 127.0.0.1:0: listen tcp 0.0.0.0:3306: bind: Only one usage of each socket address (protocol/network address/port) is normally permitted.
```

## Cause

This error occurs because port 3306 (the default MySQL port) is already in use on your host system. This is likely because:

1. You have MySQL installed and running on your local machine
2. Another Docker container is already using port 3306
3. Some other application is using port 3306

## Resolution

I've made the following changes to resolve this issue:

1. **Changed MySQL port mapping in docker-compose.yml**:
   - Changed from `3306:3306` to `3307:3306`
   - This maps port 3307 on your host to port 3306 inside the container
   - This allows the MySQL container to run without conflict

2. **Updated the build-all.ps1 script**:
   - Added port conflict detection
   - Will warn you if any required ports are in use before attempting to deploy
   - Gives you the option to proceed or abort if conflicts are detected

3. **Updated CONTAINERIZATION.md**:
   - Added troubleshooting section for port conflicts
   - Updated MySQL port information

## How to Access MySQL

With the new configuration:

- MySQL is accessible from your host machine at `localhost:3307`
- The username is still `root` and the password is `1234`
- Inside the Docker network, services still connect to MySQL using `mysqldb:3306`

## Testing the Changes

Run the build script again to test the changes:

```powershell
.\build-all.ps1
```

The containers should now start successfully without the port conflict error.

## Other Fixes

I've also addressed the dependency issue with the bank service by explicitly downloading the iTextPDF dependencies in the Dockerfile.bank.
