# Omnixys Test Common

Shared test utilities for Omnixys Spring Boot services.

## Features

- TestContextFactory for creating ContextSnapshot fixtures
- TestSecurityFactory for security context setup
- KafkaTestUtils for Kafka test helpers
- CacheTestUtils for cache test helpers
- AbstractIntegrationTest base class

## Installation

```xml
<dependency>
    <groupId>com.omnixys</groupId>
    <artifactId>test-common</artifactId>
    <version>1.0.0</version>
    <scope>test</scope>
</dependency>
```

## Usage

```java
class MyServiceTest extends AbstractIntegrationTest {
    @Test
    void testWithContext() {
        var ctx = TestContextFactory.create("req-123");
        // use ctx in test
    }
}
```
