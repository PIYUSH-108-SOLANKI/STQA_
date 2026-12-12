pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }

    parameters {
        string(name: 'STQA_SOURCE', defaultValue: '', trim: true,
            description: 'Absolute path to the project source on the agent')
        booleanParam(name: 'RUN_JMETER', defaultValue: false,
            description: 'Validate the three JMeter plans against the local Python fixture only')
    }

    stages {
        stage('Preparation') {
            steps {
                sh '''
                    set -eu
                    case "${STQA_SOURCE:-}" in
                        /*) ;;
                        *) echo 'Set STQA_SOURCE to an absolute path on the agent.' >&2; exit 2 ;;
                    esac
                    source_dir=$(cd "$STQA_SOURCE" && pwd -P)
                    workspace_dir=$(pwd -P)
                    case "$source_dir/" in
                        "$workspace_dir/project/"*)
                            echo 'STQA_SOURCE must be outside the disposable project workspace.' >&2
                            exit 2
                            ;;
                    esac
                    test -f "$source_dir/pom.xml"
                    test -f "$source_dir/cypress-tests/package-lock.json"
                '''
                dir('project') {
                    // Clean only the dedicated subdirectory in the Jenkins job workspace.
                    deleteDir()
                    sh '''
                        set -eu
                        test -f "$STQA_SOURCE/pom.xml"
                        test -f "$STQA_SOURCE/cypress-tests/package-lock.json"
                        java --version
                        mvn --version
                        node --version
                        npm --version

                        mkdir -p cypress-tests jmeter
                        rsync -a "$STQA_SOURCE/pom.xml" "$STQA_SOURCE/testng.xml" "$STQA_SOURCE/src" .
                        rsync -a --exclude=node_modules --exclude=artifacts \
                            "$STQA_SOURCE/cypress-tests/" cypress-tests/
                        rsync -a "$STQA_SOURCE"/jmeter/*.jmx "$STQA_SOURCE/jmeter/run.sh" \
                            "$STQA_SOURCE/jmeter/fixture.py" jmeter/
                    '''
                }
            }
        }

        stage('Selenium') {
            steps {
                // Keep the build failed, but let the other tools collect their own evidence.
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', catchInterruptions: false) {
                    dir('project') {
                        sh '''#!/bin/bash
                        set -euo pipefail
                        mkdir -p target
                        mvn -B -ntp test -Dheadless=true 2>&1 | tee target/jenkins-maven.log
                        test -s target/surefire-reports/TEST-TestSuite.xml
                        '''
                    }
                }
            }
        }

        stage('Cypress') {
            steps {
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', catchInterruptions: false) {
                    dir('project/cypress-tests') {
                        sh '''#!/bin/bash
                        set -euo pipefail
                        npm ci --no-audit --no-fund
                        mkdir -p artifacts
                        npm test 2>&1 | tee artifacts/console.log
                        test -s artifacts/junit/cyp-01.xml
                        '''
                    }
                }
            }
        }

        stage('JMeter local validation') {
            when { expression { params.RUN_JMETER } }
            steps {
                dir('project') {
                    sh '''#!/bin/bash
                        set -euo pipefail
                        export JMETER_BIN="${JMETER_BIN:-$(command -v jmeter)}"
                        export JM_PROTOCOL=http JM_HOST=127.0.0.1 JM_PORT=8765 JM_AUTHORIZED=0
                        export JM_USERS=5 JM_RAMP_UP=5 JM_LOOPS=2
                        test -x "$JMETER_BIN"
                        python3 --version

                        mkdir -p jmeter/results/jenkins-local
                        python3 jmeter/fixture.py --port "$JM_PORT" > jmeter/results/jenkins-local/fixture.log 2>&1 &
                        fixture_pid=$!
                        stop_fixture() {
                            kill "$fixture_pid" 2>/dev/null || true
                            wait "$fixture_pid" 2>/dev/null || true
                        }
                        trap stop_fixture EXIT
                        trap 'exit 130' INT
                        trap 'exit 143' TERM

                        # Wait for the fixture to bind and confirm that the process we started is alive.
                        for attempt in {1..50}; do
                            kill -0 "$fixture_pid"
                            if grep -q 'Local STQA fixture listening' jmeter/results/jenkins-local/fixture.log; then break; fi
                            sleep 0.1
                        done
                        grep -q 'Local STQA fixture listening' jmeter/results/jenkins-local/fixture.log

                        for scenario in jm-01 jm-02 jm-03; do
                            sh jmeter/run.sh "$scenario" jenkins-local
                        done

                        # JMeter can exit successfully even when a sample fails an assertion.
                        python3 - <<'PY'
import csv
from pathlib import Path
from urllib.parse import urlsplit

for scenario, expected in {'jm-01': 20, 'jm-02': 10, 'jm-03': 10}.items():
    folder = Path('jmeter/results/jenkins-local') / scenario
    with (folder / 'results.jtl').open(newline='') as stream:
        samples = list(csv.DictReader(stream))
    passed = sum(row['success'] == 'true' and row['responseCode'] == '200'
                 and urlsplit(row['URL']).netloc == '127.0.0.1:8765' for row in samples)
    print(f'{scenario}: {passed}/{len(samples)} successful localhost samples (expected {expected})')
    if len(samples) != expected or passed != expected or not (folder / 'dashboard/index.html').is_file():
        raise SystemExit(f'{scenario}: local validation failed. See its JTL and JMeter log.')
PY
                    '''
                }
            }
        }
    }

    post {
        always {
            script {
                // Run reporting even when a tool exits early with a failure.
                stage('Reporting and artifacts') {
                    archiveArtifacts artifacts: 'project/target/reports/**,project/target/logs/**,project/target/surefire-reports/**,project/target/jenkins-maven.log,project/cypress-tests/artifacts/**,project/jmeter/results/**', allowEmptyArchive: true
                    junit testResults: 'project/target/surefire-reports/TEST-*.xml,project/cypress-tests/artifacts/junit/*.xml', allowEmptyResults: true
                }
            }
        }
    }
}
