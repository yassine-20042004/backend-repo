pipeline {
    agent any

    environment {
        IMAGE_NAME = "yassine-20042004/backend"
        IMAGE_TAG  = "release-${env.GIT_COMMIT}"
    }

    options {
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build & Test') {
            steps {
                sh 'mvn -B clean verify'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn -B sonar:sonar -Dsonar.projectKey=backend'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t $IMAGE_NAME:$IMAGE_TAG .'
            }
        }

        stage('Login Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                sh 'docker push $IMAGE_NAME:$IMAGE_TAG'
                script {
                    if (env.BRANCH_NAME == 'main') {
                        sh 'docker tag $IMAGE_NAME:$IMAGE_TAG $IMAGE_NAME:latest'
                        sh 'docker push $IMAGE_NAME:latest'
                    }
                }
            }
        }
    }

    post {
        always { cleanWs() }
        success {
            slackSend(
                channel: '#jenkins-builds',
                color: 'good',
                failOnError: false,
                message: "✅ Backend : image poussée ${env.IMAGE_NAME}:${env.IMAGE_TAG}"
            )
        }
        failure {
            slackSend(
                channel: '#jenkins-builds',
                color: 'danger',
                failOnError: false,
                message: "❌ Backend échoué : ${env.JOB_NAME} #${env.BUILD_NUMBER}"
            )
        }
    }
}