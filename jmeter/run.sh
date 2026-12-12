#!/bin/sh
set -eu

if [ "$#" -ne 2 ]; then
    printf 'Usage: sh jmeter/run.sh {jm-01|jm-02|jm-03} RUN_LABEL\n' >&2
    exit 2
fi

scenario=$1
label=$2
case "$scenario" in
    jm-01) plan=jm-01-home-category.jmx ;;
    jm-02) plan=jm-02-product-search.jmx ;;
    jm-03) plan=jm-03-product-details.jmx ;;
    *) printf 'Unknown JMeter scenario: %s\n' "$scenario" >&2; exit 2 ;;
esac
case "$label" in
    ''|*[!A-Za-z0-9_-]*) printf 'Use letters, digits, hyphens or underscores in RUN_LABEL.\n' >&2; exit 2 ;;
esac

protocol=${JM_PROTOCOL:-http}
host=$(printf '%s' "${JM_HOST:-127.0.0.1}" | tr '[:upper:]' '[:lower:]')
host=${host%.}
port=${JM_PORT:-8765}
case "$protocol" in
    http|https) ;;
    *) printf 'JM_PROTOCOL must be http or https.\n' >&2; exit 2 ;;
esac
case "$host" in
    ''|*[!a-z0-9.-]*) printf 'JM_HOST must be a hostname or IPv4 address.\n' >&2; exit 2 ;;
    demo.mage-os.org|*.demo.mage-os.org)
        printf 'Refusing to run against the shared public Magento demo.\n' >&2
        exit 2 ;;
    localhost|127.0.0.1) target_type='Local fixture validation' ;;
    *)
        if [ "${JM_AUTHORIZED:-0}" != 1 ]; then
            printf 'Non-local targets require explicit authorization and JM_AUTHORIZED=1.\n' >&2
            exit 2
        fi
        target_type='Authorized target run' ;;
esac

cd "$(dirname "$0")"
output="results/$label/$scenario"
mkdir -p "results/$label"
# mkdir without -p protects an earlier dashboard and its raw evidence from overwrites.
mkdir "$output"
jmeter_bin=${JMETER_BIN:-jmeter}
export HEAP="${HEAP:--Xms128m -Xmx384m -XX:MaxMetaspaceSize=192m}"
exec "$jmeter_bin" -n -t "$plan" -l "$output/results.jtl" -j "$output/jmeter.log" \
    -e -o "$output/dashboard" \
    "-Jprotocol=$protocol" "-Jhost=$host" "-Jport=$port" \
    "-Jusers=${JM_USERS:-5}" "-Jramp_up=${JM_RAMP_UP:-5}" "-Jloops=${JM_LOOPS:-2}" \
    "-Jjmeter.reportgenerator.report_title=$target_type - $scenario"
