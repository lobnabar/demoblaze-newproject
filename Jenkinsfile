pipeline {
    agent any

    tools {
        // [الموضع 2]: الاسم اللي سميتيه بيه Maven جوه Manage Jenkins -> Tools
        maven 'MAVEN_HOME'
    }

    stages {
        stage('Checkout from GitHub') {
            steps {
                // [الموضع 1]: غيّري رابط مشروعك على GitHub واسم الـ branch لو مش main
                git branch: 'main', url: 'https://github.com/lobnabar/demoblaze-newproject.git'
            }
        }

        stage('Run Maven Selenium Tests') {
            steps {
                bat 'mvn clean test'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
        }
    }
}