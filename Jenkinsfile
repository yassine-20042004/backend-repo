pipeline {
    agent any

    tools {
        maven 'Maven'
    }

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
                script {
                    env.BUILT_IMAGE = docker.build("${env.IMAGE_NAME}:${env.IMAGE_TAG}")
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                script {
                    docker.withRegistry('https://registry-1.docker.io', 'dockerhub-creds') {
                        env.BUILT_IMAGE.push()
                        if (env.BRANCH_NAME == 'main') {
                            env.BUILT_IMAGE.push('latest')
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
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
