pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Run API and UI tests') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'

                    $backend = Start-Process `
                        -FilePath 'java' `
                        -ArgumentList @(
                            '-jar',
                            'electronics-store-0.0.1-SNAPSHOT.jar',
                            '--server.port=18080'
                        ) `
                        -RedirectStandardOutput 'backend.log' `
                        -RedirectStandardError 'backend-error.log' `
                        -PassThru

                    try {
                        $ready = $false

                        for ($i = 0; $i -lt 60; $i++) {
                            try {
                                $response = Invoke-WebRequest `
                                    -Uri 'http://localhost:18080/api/api/products' `
                                    -UseBasicParsing `
                                    -TimeoutSec 2

                                if ($response.StatusCode -eq 200) {
                                    $ready = $true
                                    break
                                }
                            } catch {
                                Start-Sleep -Seconds 1
                            }

                            if ($backend.HasExited) {
                                throw 'Backend exited unexpectedly'
                            }
                        }

                        if (-not $ready) {
                            throw 'Backend did not start in time'
                        }

                        $gradle = Join-Path $PWD 'gradlew.bat'

                        & $gradle clean test `
                            "-DbaseUri=http://localhost:18080/api/api" `
                            "-Dui.browser=edge" `
                            "-Dui.headless=true"

                        $testExit = $LASTEXITCODE

                        if (Test-Path 'build/allure-results') {
                            & $gradle allureReport

                            if ($LASTEXITCODE -ne 0) {
                                throw 'Allure report generation failed'
                            }

                            Compress-Archive `
                                -Path 'build/reports/allure-report/allureReport/*' `
                                -DestinationPath 'build/allure-report.zip' `
                                -Force
                        }

                        if ($testExit -ne 0) {
                            throw 'Automated tests failed'
                        }

                    } finally {
                        if (-not $backend.HasExited) {
                            Stop-Process -Id $backend.Id -Force
                        }
                    }
                '''
            }
        }
    }

    post {
        always {
            junit testResults: 'build/test-results/test/*.xml',
                allowEmptyResults: true

            archiveArtifacts artifacts: 'build/allure-results/**/*,build/allure-report.zip,build/screenshots/**/*,backend*.log',
                allowEmptyArchive: true
        }
    }
}
