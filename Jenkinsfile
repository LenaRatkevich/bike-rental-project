pipeline {
    agent any

    // Указываем Jenkins, какой Maven использовать (имя должно совпадать с тем, что в Global Tool Configuration)
    tools {
        maven 'Maven 3.10' 
    }

    stages {
        stage('Build') {
            steps {
                // Компиляция кода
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
                // Запуск тестов
                bat 'mvn test'
            }
        }
        
        stage('Package') {
            steps {
                // Упаковка в JAR, пропуская тесты (они уже прошли в этапе Test)
                bat 'mvn package -DskipTests'
            }
        }
        
        // === ИНДИВИДУАЛЬНОЕ ЗАДАНИЕ (Вариант 8) ===
        stage('Check JAR (Conditional)') {
            when {
                // Условие: выполнять, только если имя задания содержит "BikeRental"
                expression { env.JOB_NAME.contains('Bike') }
            }
            steps {
                // Выводим список файлов в target, чтобы убедиться, что JAR создан
                bat 'dir target\\*.jar'
            }
        }
    }
}