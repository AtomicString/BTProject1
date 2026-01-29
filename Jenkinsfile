pipeline {
  agent any

  environment {
    POSTGRES_USR = credentials('POSTGRES_USR')
    POSTGRES_PSW = credentials('POSTGRES_PSW')
    POSTGRES_DB = credentials('POSTGRES_DB')
    DOCKER_BUILDKIT = '1'
  }

  stages {
    stage('Checkout') {
      when { branch 'main' }
      steps {
        checkout scm
      }
    }

    stage('Maven Package') {
      steps {
        sh 'mvn clean package'
      }
    }

    stage('Docker Build') {
      steps {
        sh 'docker compose build --no-cache'
      }
    }

    stage('Deploy') {
      steps {
        sh 'docker compose down || true'
        sh 'docker compose up -d'
      }
    }

    stage('Verify') {
      steps {
        sh 'curl --fail http://localhost:8000 || echo "server not responding"'
      }
    }
  }
}