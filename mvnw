#!//bash
# mvnw - Maven wrapper script for Unix/Linux/MacOS
# DayFlow requires Maven 3.9+ for Spring Boot 3.3.5 / Java 21 support.
# Override MVN_DIR or MVN_PORTABLE to point to your Maven installation.

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# Attempt to use bundled wrapper first
if [ -f "${SCRIPT_DIR}/.mvn/wrapper/maven-wrapper.jar" ]; then
  exec java -jar "${SCRIPT_DIR}/.mvn/wrapper/maven-wrapper.jar" "$@"
fi

# Fall back to portable Maven (set by CI/build environment)
if [ -n "$MVN_PORTABLE" ] && [ -x "$MVN_PORTABLE/bin/mvn" ]; then
  exec "$MVN_PORTABLE/bin/mvn" "$@"
fi

# Fall back to system Maven
if command -v mvn &> /dev/null; then
  exec mvn "$@"
else
  echo "Error: Maven not found. Set MVN_DIR, MVN_PORTABLE, or install Maven." >&2
  exit 1
fi