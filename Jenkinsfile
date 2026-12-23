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
        stage('Check Configuration'){   // ← вот здесь, в конце stages
            steps {
                bat "java -Dapp.config=config/${params.ENVIRONMENT}.properties -cp target/classes service.ConfigCheck"
            }
        }
    }
}