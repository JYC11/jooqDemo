.PHONY: jooq
jooq:
	rm -rf build/org/jooq/generated && ./gradlew generateJooq --stacktrace