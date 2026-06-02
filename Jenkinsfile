pipeline {
    agent any

    environment {
        MAVEN_OPTS = '-Dmaven.repo.local=.m2/repository'
        APP_NAME = 'student-management'
        IMAGE_NAME = "student-management-backend"
        IMAGE_TAG = "${env.BUILD_NUMBER ?: 'latest'}"
        OPENSHIFT_PROJECT = 'student-management'
    }

    tools {
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building backend with Maven...'
                dir('backend') {
                    bat 'mvn -B clean compile'
                }
            }
        }

        stage('Test') {
            steps {
                echo 'Running tests...'
                dir('backend') {
                    bat 'mvn -B test'
                }
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
                failure {
                    echo 'Tests failed! Pipeline will be aborted.'
                }
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging application...'
                dir('backend') {
                    bat 'mvn -B package -DskipTests'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/app/target/*.jar', fingerprint: true
                }
            }
        }

        stage('Build Container Image') {
            steps {
                echo 'Building container image...'
                dir('backend') {
                    script {
                        bat "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -f Dockerfile ."
                    }
                }
            }
        }

        stage('Deploy to OpenShift') {
            steps {
                echo 'Deploying to OpenShift...'
                script {
                    bat """
                        oc project ${OPENSHIFT_PROJECT} || oc new-project ${OPENSHIFT_PROJECT}
                        oc apply -f backend/openshift/deployment.yaml
                        oc apply -f backend/openshift/service.yaml
                        oc apply -f backend/openshift/route.yaml
                        oc set image deployment/${APP_NAME} ${APP_NAME}=${IMAGE_NAME}:${IMAGE_TAG}
                        oc rollout status deployment/${APP_NAME} --timeout=300s
                    """
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check logs for details.'
        }
        always {
            cleanWs()
        }
    }
}
