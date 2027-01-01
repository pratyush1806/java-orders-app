pipeline {
    agent any

    tools {
        maven 'maven-3.9'
        jdk 'jdk-17'
    }

    environment {
        APP_NAME = 'java-orders-app'
        APP_OPEN_API_SPECS = "http://host.docker.internal:8181/v3/api-docs"

        // Docker registry
        DOCKER_REGISTRY = "docker.io"
        DOCKER_REPO_NAME = 'prat1980/java-orders-app'
        DOCKER_CREDENTIALS = "dockerhub-login"

        // GitOps repository
        GITOPS_REPO_URL = "github.com/pratyush1806/java-orders-gitops.git"
        GITOPS_REPO_NAME = "java-orders-gitops"
        GITOPS_CREDENTIALS = "github-pat-login"
    }

    stages {
        stage('Check') {
            steps {
                script {
                    env.IMAGE_TAG = sh(
                        script: 'mvn help:evaluate -Dexpression=project.version -q -DforceStdout',
                        returnStdout: true
                    ).trim()

                    env.GIT_COMMIT_SHORT = sh(
                        script: 'git rev-parse --short HEAD',
                        returnStdout: true
                    ).trim()

                    env.IMAGE_NAME = "${DOCKER_REPO_NAME}:${IMAGE_TAG}"
                    echo "Image Name: ${env.IMAGE_NAME}"
                    echo "WORKSPACE: ${WORKSPACE}"
                }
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

        stage('Trivy Files Scan') {
            steps {
                sh '''
                    mkdir -p .trivy/contrib

                    if [ ! -f .trivy/contrib/html.tpl ]; then
                        curl -sSL \
                            https://raw.githubusercontent.com/aquasecurity/trivy/main/contrib/html.tpl \
                            -o .trivy/contrib/html.tpl
                    fi

                    trivy fs \
                        --scanners vuln,misconfig \
                        --exit-code 0 \
                        --format template --template "@.trivy/contrib/html.tpl" -o trivy-fs-report.html \
                        --severity MEDIUM,HIGH,CRITICAL \
                        .
                '''
            }

            post {
                always {
                    archiveArtifacts artifacts: 'trivy-fs-report.html', allowEmptyArchive: true
                }
            }
        }

        stage('Snyk Dependency Scan') {
            steps {
                sh 'snyk test --file=pom.xml --json | snyk-to-html -o snyk-report.html'
            }

            post {
                always {
                    archiveArtifacts artifacts: 'snyk-report.html', allowEmptyArchive: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
					--label "app=${APP_NAME}" \
					--label "commit=${GIT_COMMIT_SHORT}" \
					--label "build=${BUILD_NUMBER}" \
					-t ${IMAGE_NAME} .
                '''
            }
        }

        stage('Trivy Image Scan') {
            steps {
                sh '''
					mkdir -p .trivy/contrib

					if [ ! -f .trivy/contrib/html.tpl ]; then
						curl -sSL \
							https://raw.githubusercontent.com/aquasecurity/trivy/main/contrib/html.tpl \
							-o .trivy/contrib/html.tpl
					fi

					trivy image \
						--exit-code 0 \
						--format template --template "@.trivy/contrib/html.tpl" -o trivy-image-report.html \
						--severity HIGH,CRITICAL \
						${IMAGE_NAME}
				'''
            }

            post {
                always {
                    archiveArtifacts artifacts: 'trivy-image-report.html', allowEmptyArchive: true
                }
            }
        }

        stage('Trivy Generate SBOM') {
            // generated file can be read using https://cyclonedx.github.io/Sunshine/
            steps {
                sh '''
                    trivy image \
                        --scanners vuln \
                        --format cyclonedx \
                        --output sbom.cdx.json \
                        ${IMAGE_NAME}
                '''
            }

            post {
                always {
                    archiveArtifacts artifacts: 'sbom.cdx.json', allowEmptyArchive: true
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                        usernamePassword(
                            credentialsId: "${DOCKER_CREDENTIALS}",
                            usernameVariable: 'DOCKER_USER',
                            passwordVariable: 'DOCKER_PASSWORD'
                        )
                    ]) {
                    sh '''
						set +x

						echo "$DOCKER_PASSWORD" | docker login \
						${DOCKER_REGISTRY} \
						-u "$DOCKER_USER" \
						--password-stdin

						docker push ${IMAGE_NAME}

						docker logout ${DOCKER_REGISTRY} || true
					'''
                }
            }
        }

        stage('Trigger ArgoCD GitOps') {
            steps {
                withCredentials([usernamePassword(
                        credentialsId: "${GITOPS_CREDENTIALS}",
                        usernameVariable: 'GIT_USER',
                        passwordVariable: 'GIT_TOKEN'
                    )]) {
                    sh '''
                        # Clone the GitOps manifest repository
						git clone https://${GIT_USER}:${GIT_TOKEN}@${GITOPS_REPO_URL}
						cd ${GITOPS_REPO_NAME}

						# Configure Git commit identity
						git config user.name "Pratyush Majumdar"
						git config user.email ${ADMIN_EMAIL}

                        # Safely update image tag in YAML using yq
                        yq e '.spec.template.spec.containers[0].image = strenv(IMAGE_NAME)' -i k8s/deployment.yaml

                        # Commit and push only if changes were actually made
						git add .

						if ! git diff --cached --quiet; then
							git commit -m "GitOps: updated image tag to ${IMAGE_TAG}"
							git push origin main
						else
							echo "No changes to commit."
						fi
                    '''
                }
            }
        }

        stage('DAST OWASP ZAP Scan') {
            steps {
                sh '''
					docker run --rm \
                        -v "${WORKSPACE}:/zap/wrk/:rw" \
                        ghcr.io/zaproxy/zaproxy:stable \
                        zap-api-scan.py \
                        -t "${APP_OPEN_API_SPECS}" \
                        -f openapi \
                        -r /zap/wrk/zap-report.html \
                        -I
				'''
            }

            post {
                always {
                    archiveArtifacts artifacts: 'zap-report.html', allowEmptyArchive: true
                }
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ${APP_NAME} pipeline completed."
            echo "Docker image: ${IMAGE_NAME}"
        }

        failure {
            script {
                echo 'Send Failure Email'
            }
        }

        fixed {
            script {
                echo 'Send Fixed Email'
            }
        }

        cleanup {
            sh '''
                # Clean up any gitops directory for next runs
				rm -rf ${GITOPS_REPO_NAME}

				# Clean up image to save space locally
				docker image rm ${IMAGE_NAME} || true
            '''
        }
    }
}