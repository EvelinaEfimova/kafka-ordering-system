set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo ">> Ensuring Maven Wrapper exists..."
if [[ ! -x "$ROOT_DIR/mvnw" ]]; then
  echo ">> Generating Maven Wrapper (Apache plugin)..."
  mvn -N -q -DwrapperVersion=3.3.2 org.apache.maven.plugins:maven-wrapper-plugin:3.3.2:wrapper || {
    echo ">> Apache plugin failed, trying Takari as fallback..."
    mvn -N -q io.takari:maven:wrapper -Dmaven=3.9.9
  }
fi

echo ">> Building all modules with Maven Wrapper..."
./mvnw -q -DskipTests clean package

echo ">> OK. Artifacts are in */target"
