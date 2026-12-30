pipeline {
    agent any


    tools {
        maven 'Maven 3.10' 
    }
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Окружение для проверки конфигурации')
    }
    stages {
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }
        stage('Static Analysis') {
                    steps {
                        bat 'mvn checkstyle:check'
                    }
                }
        stage('Test') {
            steps {

                bat 'mvn test'
            }
        }
        
        stage('Package') {
            steps {

                bat 'mvn package -DskipTests'
            }
        }
        

        stage('Check JAR (Conditional)') {
            when {

                expression { env.JOB_NAME.contains('Bike') }
            }
            steps {

                bat 'dir target\\*.jar'
            }
        }
        stage('Check Configuration') {
            environment {
                ADMIN_TOKEN = credentials('bicycle-admin-token')
            }
            steps {
                echo "=== Monitoring: configuration and metrics check ==="
                bat "java -Dapp.config=config/${params.ENVIRONMENT}.properties -Dadmin.token=%ADMIN_TOKEN% -cp target/classes service.ConfigCheck"
            }
        }
    }
}