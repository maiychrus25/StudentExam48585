.PHONY: build test lint

build:
	./gradlew assembleDebug
	@echo "Build succeeded"

test:
	./gradlew testVerificationUnitTest connectedVerificationAndroidTest

lint:
	./gradlew lintDebug lintVerification --warning-mode=fail
	node scripts/check-docs.js
