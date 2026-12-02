# Debugging individual integration tests

Each command runs a single integration test from the `testsuite` module against the `wildfly` target distribution.
The `groups` expression is `wildfly & <service tag>`, where the service tag comes from the test's service annotation
(`@KeycloakTest` -> `keycloak`, `@ActiveMQArtemisTest` -> `activemq-artemis`, `@KafkaTest` -> `kafka`,
`@InfinispanTest` -> `infinispan`, `@PostgreSqlTest` -> `postgresql`).

## Keycloak

### WildFlyKeycloakSamlAdapterIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildFlyKeycloakSamlAdapterIT
```

### WildFlyKeycloakSamlAdapterEjbIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildFlyKeycloakSamlAdapterEjbIT
```

### WildFlyBootableJarKeycloakSamlAdapterEjbHelmIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildFlyBootableJarKeycloakSamlAdapterEjbHelmIT
```

### WildflyWithElytronOidcClientIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildflyWithElytronOidcClientIT
```

### WildflyWithElytronOidcDynamicClientIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildflyWithElytronOidcDynamicClientIT
```

### WildflyBootableJarWithElytronOidcClientIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildflyBootableJarWithElytronOidcClientIT
```

## AMQ

### WildflyActiveMQArtemisSslIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & activemq-artemis" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyActiveMQArtemisSslIT
```

### WildflyActiveMQArtemisJmsBridgeIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & activemq-artemis" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyActiveMQArtemisJmsBridgeIT
```

### WildflyAmqpConnectorIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & activemq-artemis" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyAmqpConnectorIT
```

## Kafka

### WildflyBootableJarGloballySecuredKafkaIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & kafka" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyBootableJarGloballySecuredKafkaIT
```

### WildflyS2iPerConnectorSecuredKafkaIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & kafka" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyS2iPerConnectorSecuredKafkaIT
```

### WildflyMicroProfileReactiveMessagingSaslSslIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & kafka" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyMicroProfileReactiveMessagingSaslSslIT
```

### WildflyMicroProfileReactiveMessagingSaslPlaintextIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & kafka" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyMicroProfileReactiveMessagingSaslPlaintextIT
```

## Infinispan

### WildFlyInfinispanDistributedTimersIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & infinispan" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildFlyInfinispanDistributedTimersIT
```

### WildflyWebCacheOffloadToInfinispanIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & infinispan" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyWebCacheOffloadToInfinispanIT
```

### WildflyExternalizedToOperatorInfinispanSessionExpirationIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & infinispan" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyExternalizedToOperatorInfinispanSessionExpirationIT
```

## PostgreSQL

### WildflyPostgresqlTimerIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & postgresql" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyPostgresqlTimerIT
```

### WildflyPostgresqlTimerHelmIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & postgresql" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyPostgresqlTimerHelmIT
```

### WildflyPostgresqlTimerServiceFailsIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & postgresql" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyPostgresqlTimerServiceFailsIT
```

### WildflyPostgresqlTimerTerminatedIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & postgresql" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dmaven.failsafe.debug -Dit.test=WildflyPostgresqlTimerTerminatedIT
```
