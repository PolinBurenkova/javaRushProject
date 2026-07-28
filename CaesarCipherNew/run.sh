#!/bin/bash

# Путь к Maven из IntelliJ
MAVEN_PATH="/d/JetBrains/IntelliJ IDEA 2025.3.4.0/plugins/maven/lib/maven3/bin/mvn.cmd"

# Путь к репозиторию без кириллицы
export MAVEN_OPTS="-Dmaven.local=D:/maven"

# Переходим в папку проекта
cd /d/javaRush/CaesarCipherNew

# Запускаем проект
"$MAVEN_PATH" clean javafx:run
