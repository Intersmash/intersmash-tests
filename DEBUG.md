# Debugging individual integration tests

Each command runs a single integration test from the `testsuite` module against the `wildfly` target distribution.
The `groups` expression is `wildfly & <service tag>`, where the service tag comes from the test's service annotation
(`@KeycloakTest` -> `keycloak`, `@ActiveMQArtemisTest` -> `activemq-artemis`, `@KafkaTest` -> `kafka`,
`@InfinispanTest` -> `infinispan`, `@PostgreSqlTest` -> `postgresql`).

## Running against EAP or XP bits

The commands below target the community `wildfly` distribution. To run the same test against EAP or XP bits, change
the following in the command:

- replace `-Dgroups="wildfly & <service tag>"` with, for eap and xp respectively: 
  * `-Dgroups="eap & <service tag>"`
  * `-Dgroups="eap-xp & <service tag>"`
- `<service tag>` can be one of:
  * `postgresql`
  * `infinispan`
  * `keycloak`
  * `activemq-artemis`
  * `kafka`
- replace `-Pwildfly-target-distribution.wildfly` profile with one of:
 * `-Pwildfly-target-distribution.jboss-eap`
 * `-Pwildfly-target-distribution.jboss-eap-xp`
 * `-Pwildfly-target-distribution.jboss-eap-xp.merged-channel`
- append the `-D` parameters listed below
- if a parameter is already present in the command (e.g. `-Dbom.wildfly-ee.version`), replace it instead of duplicating it

### Making the EAP or XP bits available to the OpenShift builds

The OpenShift builds need to resolve the EAP or XP bits from a Maven repository. Pick the option below that matches
where your bits are.

#### Bits in a remote Maven repository

If the EAP or XP bits are in a remote Maven repository that the OpenShift builds aren't configured to use, pass the
following parameters. They add the repository to the `settings.xml` used during the OpenShift builds:

```bash
    -Dintersmash.maven.proxy.url=<REMOTE_MAVEN_REPOSITORY_URL> \
    -Dintersmash.maven.proxy.username=<REMOTE_MAVEN_REPOSITORY_USERNAME> \
    -Dintersmash.maven.proxy.password=<REMOTE_MAVEN_REPOSITORY_ACCESS_TOKEN>
```

#### Bits in your local Maven repository (CRC)

If the EAP or XP bits are in your local Maven repository (`~/.m2/repository`), you can serve them to your local **CRC**
OpenShift cluster with [Reposilite](https://reposilite.com/):

```bash
# make sure your PC is reachable from CRC
crc config set host-network-access true

mkdir -p /home/<USER>/.m2/reposilite-data
mkdir -p /home/<USER>/.m2/snapshots
mkdir -p /home/<USER>/.m2/private
# Fix SELinux
chcon -R -t container_file_t /home/<USER>/.m2/repository

podman run --rm -it --name reposilite \
  --network host \
  --userns=keep-id:uid=977,gid=977 \
  -e REPOSILITE_OPTS="--token admin:secret" \
  -v /home/<USER>/.m2/reposilite-data:/app/data:Z \
  -v /home/<USER>/.m2/repository:/app/data/repositories/releases:z \
  -v /home/<USER>/.m2/snapshots:/app/data/repositories/snapshots:z \
  -v /home/<USER>/.m2/private:/app/data/repositories/private:z \
  dzikoysk/reposilite:3.6.9
```

and add the following property to your maven command:

```bash
    -Dintersmash.maven.proxy.url=http://host.crc.testing:8080/releases/
```

Replace `<USER>` with your local username.

### EAP 8.2 (`eap82`)

Profile: `-Pwildfly-target-distribution.jboss-eap`

```bash
    -Pwildfly-target-distribution.jboss-eap \
    -Dwildfly.feature-pack.location=org.jboss.eap:wildfly-ee-galleon-pack:8.2.0.Beta-redhat-00009 \
    -Dwildfly.ee-feature-pack.location=org.jboss.eap:wildfly-ee-galleon-pack:8.2.0.Beta-redhat-00009 \
    -Dwildfly.cloud-feature-pack.location=org.jboss.eap.cloud:eap-cloud-galleon-pack:3.0.0.Beta-redhat-00060 \
    -Dwildfly.datasources-feature-pack.location=org.jboss.eap:eap-datasources-galleon-pack:8.2.0.Beta-redhat-00058 \
    -Dwildfly.ee-channel.groupId=org.jboss.eap.channels \
    -Dwildfly.ee-channel.artifactId=eap-8.2 \
    -Dwildfly.ee-channel.version=1.0.0.Beta-redhat-00012 \
    -Dwildfly-maven-plugin.groupId=org.jboss.eap.plugins \
    -Dwildfly-maven-plugin.artifactId=eap-maven-plugin \
    -Dwildfly-maven-plugin.version=3.0.0.Beta-redhat-00058 \
    -Dbom.wildfly-ee.groupId=org.jboss.bom \
    -Dbom.wildfly-ee.artifactId=jboss-eap-ee \
    -Dbom.wildfly-ee.version=8.2.0.Beta-redhat-00047 \
    -Dbom.wildfly-ejb-client.groupId=org.jboss.eap \
    -Dbom.wildfly-ejb-client.artifactId=wildfly-ejb-client-bom \
    -Dbom.wildfly-ejb-client.version=8.2.0.Beta-redhat-00047 \
    -Dkeycloak-saml-adapter-galleon-pack.version=26.6.4.redhat-00011
```

### EAP XP 7 (`xp7`)

Profile: `-Pwildfly-target-distribution.jboss-eap-xp.merged-channel` (the EE channel is the unified
`eap-8.2-plus-eap-xp-7.0` one; use `-Pwildfly-target-distribution.jboss-eap-xp` for builds with separate EAP and XP
channels)

```bash
    -Pwildfly-target-distribution.jboss-eap-xp \
    -Dwildfly.feature-pack.location=org.jboss.eap.xp:wildfly-galleon-pack:7.0.0.Beta-redhat-00009 \
    -Dwildfly.ee-feature-pack.location=org.jboss.eap:wildfly-ee-galleon-pack:8.2.0.Beta-redhat-00009 \
    -Dwildfly.cloud-feature-pack.location=org.jboss.eap.xp.cloud:eap-xp-cloud-galleon-pack:3.0.0.Beta-redhat-00022 \
    -Dwildfly.datasources-feature-pack.location=org.jboss.eap:eap-datasources-galleon-pack:8.2.0.Beta-redhat-00057 \
    -Dwildfly.ee-channel.groupId=org.jboss.eap.channels \
    -Dwildfly.ee-channel.artifactId=eap-8.2-plus-eap-xp-7.0 \
    -Dwildfly.ee-channel.version=1.0.0.Beta-redhat-00008 \
    -Dwildfly.xp-channel.groupId=org.jboss.eap.channels \
    -Dwildfly.xp-channel.artifactId=eap-xp-7.0 \
    -Dwildfly.xp-channel.version=1.0.0.Beta-redhat-00008 \
    -Dwildfly-maven-plugin.groupId=org.jboss.eap.plugins \
    -Dwildfly-maven-plugin.artifactId=eap-maven-plugin \
    -Dwildfly-maven-plugin.version=3.0.0.Beta-redhat-00058 \
    -Dbom.wildfly-ee.groupId=org.jboss.bom \
    -Dbom.wildfly-ee.artifactId=jboss-eap-ee \
    -Dbom.wildfly-ee.version=8.2.0.Beta-redhat-00046 \
    -Dbom.wildfly-ejb-client.groupId=org.jboss.eap \
    -Dbom.wildfly-ejb-client.artifactId=wildfly-ejb-client-bom \
    -Dbom.wildfly-ejb-client.version=8.2.0.Beta-redhat-00046 \
    -Dbom.wildfly-microprofile.groupId=org.jboss.bom \
    -Dbom.wildfly-microprofile.artifactId=jboss-eap-expansion \
    -Dbom.wildfly-microprofile.version=7.0.0.Beta-redhat-00011 \
    -Dkeycloak-saml-adapter-galleon-pack.version=26.6.4.redhat-00010
```

### JDK 21 vs JDK 25

The EAP 8.2 and XP 7 values above are the same for both JDKs. The JDK only changes the images used for the
OpenShift deployments (`BUILDER_IMAGE`, `RUNTIME_IMAGE`, `BOOTABLE_JAR_IMAGE` in the generated YAMLs). The pipeline
writes them to `test.properties` as `intersmash.wildfly.image`, `intersmash.wildfly.runtime.image` and
`intersmash.bootable.jar.image`, so set them there (or pass them as `-D` parameters) to switch JDK. Also run Maven
with the matching JDK (`JAVA_HOME`).

JDK 21:

```properties
intersmash.wildfly.image=registry.redhat.io/jboss-eap-8-tech-preview/eap82-openjdk21-builder-openshift-rhel9:1.0.0-9
intersmash.wildfly.runtime.image=registry.redhat.io/jboss-eap-8-tech-preview/eap82-openjdk21-runtime-openshift-rhel9:1.0.0-8
intersmash.bootable.jar.image=registry.access.redhat.com/ubi10/openjdk-21:latest
```

JDK 25:

```properties
intersmash.wildfly.image=registry.redhat.io/jboss-eap-8-tech-preview/eap82-openjdk25-builder-openshift-rhel9:1.0.0-9
intersmash.wildfly.runtime.image=registry.redhat.io/jboss-eap-8-tech-preview/eap82-openjdk25-runtime-openshift-rhel9:1.0.0-8
intersmash.bootable.jar.image=registry.access.redhat.com/ubi10/openjdk-25:latest
```

### Example

`WildflyPostgresqlTimerIT` against EAP 8.2:

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="eap & postgresql" \
    -Pwildfly-target-distribution.jboss-eap \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dwildfly.feature-pack.location=org.jboss.eap:wildfly-ee-galleon-pack:8.2.0.Beta-redhat-00009 \
    -Dwildfly.ee-feature-pack.location=org.jboss.eap:wildfly-ee-galleon-pack:8.2.0.Beta-redhat-00009 \
    -Dwildfly.cloud-feature-pack.location=org.jboss.eap.cloud:eap-cloud-galleon-pack:3.0.0.Beta-redhat-00060 \
    -Dwildfly.datasources-feature-pack.location=org.jboss.eap:eap-datasources-galleon-pack:8.2.0.Beta-redhat-00058 \
    -Dwildfly.ee-channel.groupId=org.jboss.eap.channels \
    -Dwildfly.ee-channel.artifactId=eap-8.2 \
    -Dwildfly.ee-channel.version=1.0.0.Beta-redhat-00012 \
    -Dwildfly-maven-plugin.groupId=org.jboss.eap.plugins \
    -Dwildfly-maven-plugin.artifactId=eap-maven-plugin \
    -Dwildfly-maven-plugin.version=3.0.0.Beta-redhat-00058 \
    -Dbom.wildfly-ee.groupId=org.jboss.bom \
    -Dbom.wildfly-ee.artifactId=jboss-eap-ee \
    -Dbom.wildfly-ee.version=8.2.0.Beta-redhat-00047 \
    -Dbom.wildfly-ejb-client.groupId=org.jboss.eap \
    -Dbom.wildfly-ejb-client.artifactId=wildfly-ejb-client-bom \
    -Dbom.wildfly-ejb-client.version=8.2.0.Beta-redhat-00047 \
    -Dkeycloak-saml-adapter-galleon-pack.version=26.6.4.redhat-00011 \
    -Dmaven.failsafe.debug -Dit.test=WildflyPostgresqlTimerIT
```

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
    -Dmaven.failsafe.debug -Dit.test=WildFlyKeycloakSamlAdapterIT \
    -Dmaven.intersmash-applications.additional.profiles=workaround-wildfly-cekit-modules-issues-440
```

The following error lead to filing https://github.com/wildfly/wildfly-cekit-modules/issues/440:
```
java.lang.AssertionError: The page the client was redirected to, isn't the one expected
Expected: a string containing "profile.jsp" ignoring case
     but: was "http://keycloak-saml-adapter-keycloak.apps-crc.testing:80/saml"
```

> **Note:** Requires workaround `workaround-wildfly-cekit-modules-issues-440` for issue https://github.com/wildfly/wildfly-cekit-modules/issues/440

### WildFlyKeycloakSamlAdapterEjbIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildFlyKeycloakSamlAdapterEjbIT \
    -Dmaven.intersmash-applications.additional.profiles=workaround-wildfly-cekit-modules-issues-440
```

> **Note:** Requires workaround `workaround-wildfly-cekit-modules-issues-440` for issue https://github.com/wildfly/wildfly-cekit-modules/issues/440

### WildFlyBootableJarKeycloakSamlAdapterEjbHelmIT

```bash
mvn verify -pl testsuite -amd --batch-mode -fn -Dinsecure.repositories=WARN \
    -Dorg.jboss.eap.datasources.postgresql.driver.version=42.5.1 \
    -Dgroups="wildfly & keycloak" \
    -Pwildfly-target-distribution.wildfly \
    -Dintersmash.deployments.repository.url=https://github.com/Intersmash/intersmash-applications.git \
    -Dintersmash.deployments.repository.ref=issues-115 \
    -Dbom.wildfly-ee.version=42.0.0.Final \
    -Dmaven.failsafe.debug -Dit.test=WildFlyBootableJarKeycloakSamlAdapterEjbHelmIT \
    -Dmaven.intersmash-applications.additional.profiles=workaround-wildfly-cekit-modules-issues-440
```

> **Note:** Requires workaround `workaround-wildfly-cekit-modules-issues-440` for issue https://github.com/wildfly/wildfly-cekit-modules/issues/440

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
