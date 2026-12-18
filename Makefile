# G-Flow: solo Android. Antes: source /mnt/datos/g-flow-herramientas/env.sh
.DEFAULT_GOAL := help

.PHONY: help
help:
	@echo "Objetivos:"
	@echo "  android-debug         Compilar APK de depuración"
	@echo "  android-release       Compilar APK release (firmado con la clave de G-Flow)"
	@echo "  instalar              Instalar el APK release con adb"
	@echo "  test                  Ejecutar pruebas"
	@echo "  lint / format         Revisar o formatear con ktlint"
	@echo "  clean                 Limpiar"

.PHONY: android-debug android-release instalar
android-debug:
	./gradlew :androidApp:assembleDebug --no-daemon --max-workers=1

android-release:
	./gradlew :androidApp:assembleRelease --no-daemon --max-workers=1

instalar:
	adb install -r androidApp/build/outputs/apk/release/androidApp-release.apk

.PHONY: test lint format clean
test:
	./gradlew test

lint:
	./gradlew ktlintCheck

format:
	./gradlew ktlintFormat

clean:
	./gradlew clean
