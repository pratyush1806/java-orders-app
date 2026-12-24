pipeline {
    agent any

    tools {
        maven 'maven-3.9'
        jdk 'jdk-17'
    }

    environment {
        APP_NAME = 'java-orders-app'
    }

    stages {
        stage('Check') {
            steps {
                sh '''
                    mvn --version
                    java --version
                    git --version
					docker --version
                '''
            }
        }

        stage('Gitleaks Secrets Scan') {
            steps {
                sh '''
                    gitleaks detect --source . \
                    --verbose \
                    --redact \
                    --exit-code 0 \
                    --report-format template \
                    --report-template "${JENKINS_HOME}/gitleaks-report.tmpl" \
                    --report-path gitleaks-report.html
                '''
            }

            post {
                always {
                    archiveArtifacts artifacts: 'gitleaks-report.html', allowEmptyArchive: true
                }
            }
        }

        stage('Build & Unit Tests') {
            steps {
                sh 'mvn clean verify'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SAST Sonar Scan') {
            steps {
                withSonarQubeEnv('sonar-server') {
                    sh '''
                        mvn sonar:sonar \
                          -Dsonar.projectKey=${APP_NAME} \
                          -Dsonar.projectName=${APP_NAME}
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
    }
}