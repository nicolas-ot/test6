# Environment

- **JDK**: Amazon Corretto 18
- **Build Tool**: Gradle Wrapper (v8.2) using Kotlin DSL

# Description

Based on the clarifications, my solution precomputes every value for every investor/funds for every date from the earliest transaction date until today.

This would ensure that every subsequent input to get the value of each investor for a certain date results in an O(1) time-complexity.

A trade-off for that is an O(n x m) space-complexity; n being the amount of investors/funds and m being the amount of days between the earliest transaction date and today.