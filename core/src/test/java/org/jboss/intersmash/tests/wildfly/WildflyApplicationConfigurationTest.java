/**
* Copyright (C) 2025 Red Hat, Inc.
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*         http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/
package org.jboss.intersmash.tests.wildfly;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;
import uk.org.webcompere.systemstubs.properties.SystemProperties;

/**
 * Verifies {@link WildflyApplicationConfiguration} functionality, based on
 * documented WildFly application configuration properties.
 */
@ExtendWith(SystemStubsExtension.class)
public class WildflyApplicationConfigurationTest {
	@SystemStub
	private SystemProperties systemProperties;

	/**
	 * Check that all relevant system properties can be read via
	 * {@link WildflyApplicationConfiguration}.
	 */
	@Test
	void allPropertiesCanBeReadSuccessfully() {
		// Arrange
		systemProperties.set("wildfly-maven-plugin.groupId", "org.wildfly.plugins");
		systemProperties.set("wildfly-maven-plugin.artifactId", "wildfly-maven-plugin");
		systemProperties.set("wildfly-maven-plugin.version", "4.2.2.Final");
		systemProperties.set("wildfly.ee-feature-pack.location", "org.wildfly:wildfly-ee-galleon-pack:30.0.0.Final");
		systemProperties.set("wildfly.feature-pack.location", "org.wildfly:wildfly-galleon-pack:30.0.0.Final");
		systemProperties.set("wildfly.cloud-feature-pack.location",
				"org.wildfly.cloud:wildfly-cloud-galleon-pack:5.0.1.Final");
		systemProperties.set("wildfly.datasources-feature-pack.location",
				"org.wildfly:wildfly-datasources-galleon-pack:6.0.0.Final");
		systemProperties.set("keycloak-saml-adapter-galleon-pack.version", "22.0.3");
		systemProperties.set("wildfly.ee-channel.groupId", "wildfly.ee-channel.groupId.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.ee-channel.artifactId", "wildfly.ee-channel.artifactId.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.ee-channel.version", "wildfly.ee-channel.version.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.xp-channel.groupId", "org.jboss.eap.channels");
		systemProperties.set("wildfly.xp-channel.artifactId", "eap-xp-7.0");
		systemProperties.set("wildfly.xp-channel.version", "1.0.0.Beta-redhat-00008");

		// Act
		WildflyApplicationConfiguration app = new WildflyApplicationConfiguration() {
		};

		// Assert
		Assertions.assertEquals(System.getProperty("wildfly-maven-plugin.groupId"), app.wildflyMavenPluginGroupId());
		Assertions.assertEquals(System.getProperty("wildfly-maven-plugin.artifactId"),
				app.wildflyMavenPluginArtifactId());
		Assertions.assertEquals(System.getProperty("wildfly-maven-plugin.version"), app.wildflyMavenPluginVersion());
		Assertions.assertEquals(System.getProperty("wildfly.ee-feature-pack.location"), app.eeFeaturePackLocation());
		Assertions.assertEquals(System.getProperty("wildfly.feature-pack.location"), app.featurePackLocation());
		Assertions.assertEquals(System.getProperty("wildfly.cloud-feature-pack.location"),
				app.cloudFeaturePackLocation());
		Assertions.assertEquals(System.getProperty("wildfly.datasources-feature-pack.location"),
				app.datasourcesFeaturePackLocation());
		Assertions.assertEquals(System.getProperty("keycloak-saml-adapter-galleon-pack.version"),
				app.keycloakSamlAdapterFeaturePackVersion());
		Assertions.assertEquals(System.getProperty("wildfly.ee-channel.groupId"), app.eeChannelGroupId());
		Assertions.assertEquals(System.getProperty("wildfly.ee-channel.artifactId"), app.eeChannelArtifactId());
		Assertions.assertEquals(System.getProperty("wildfly.ee-channel.version"), app.eeChannelVersion());
		Assertions.assertEquals(System.getProperty("wildfly.xp-channel.groupId"), app.xpChannelGroupId());
		Assertions.assertEquals(System.getProperty("wildfly.xp-channel.artifactId"), app.xpChannelArtifactId());
		Assertions.assertEquals(System.getProperty("wildfly.xp-channel.version"), app.xpChannelVersion());
		Assertions.assertEquals(System.getProperty("bom.wildfly-ee.version"), app.bomsEeServerVersion());
	}

	/**
	 * <p>Verify that the value for the Maven additional arguments environment variable
	 * (MAVEN_ARGS_APPEND) that should be passed to a s2i build is generated
	 * properly.</p>
	 * <p>When used with <a href="https://github.com/Intersmash/intersmash-applications/">intersmash-applications</a>,
	 * this method takes care of properly setting properties in
	 * <a href="https://github.com/Intersmash/intersmash-applications/blob/main/wildfly/pom.xml">wildfly/pom.xml</a>.</p>
	 */
	@Test
	void generatedMavenArgsAppendValueIncludesAllSystemProperties() {
		// Arrange
		systemProperties.set("wildfly-maven-plugin.groupId", "org.wildfly.plugins");
		systemProperties.set("wildfly-maven-plugin.artifactId", "wildfly-maven-plugin");
		systemProperties.set("wildfly-maven-plugin.version", "4.2.2.Final");
		systemProperties.set("wildfly.ee-feature-pack.location", "org.wildfly:wildfly-ee-galleon-pack:30.0.0.Final");
		systemProperties.set("wildfly.feature-pack.location", "org.wildfly:wildfly-galleon-pack:30.0.0.Final");
		systemProperties.set("wildfly.cloud-feature-pack.location",
				"org.wildfly.cloud:wildfly-cloud-galleon-pack:5.0.1.Final");
		systemProperties.set("wildfly.datasources-feature-pack.location",
				"org.wildfly:wildfly-datasources-galleon-pack:6.0.0.Final");
		systemProperties.set("keycloak-saml-adapter-galleon-pack.version", "22.0.3");
		systemProperties.set("wildfly.ee-channel.groupId", "wildfly.ee-channel.groupId.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.ee-channel.artifactId", "wildfly.ee-channel.artifactId.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.ee-channel.version", "wildfly.ee-channel.version.NONE_FOR_WILDFLY");
		systemProperties.set("wildfly.xp-channel.groupId", "org.jboss.eap.channels");
		systemProperties.set("wildfly.xp-channel.artifactId", "eap-xp-7.0");
		systemProperties.set("wildfly.xp-channel.version", "1.0.0.Beta-redhat-00008");
		systemProperties.set("bom.wildfly-ee.groupId", "org.jboss.bom");
		systemProperties.set("bom.wildfly-ee.artifactId", "jboss-eap-ee");
		systemProperties.set("bom.wildfly-ee.version", "30.0.0.Final");
		systemProperties.set("bom.wildfly-ejb-client.groupId", "org.jboss.eap");
		systemProperties.set("bom.wildfly-ejb-client.artifactId", "wildfly-ejb-client-bom");
		systemProperties.set("bom.wildfly-ejb-client.version", "30.0.0.Final");
		systemProperties.set("bom.wildfly-microprofile.groupId", "org.jboss.bom");
		systemProperties.set("bom.wildfly-microprofile.artifactId", "jboss-eap-xp-microprofile");
		systemProperties.set("bom.wildfly-microprofile.version", "5.0.2.GA-redhat-00003");
		systemProperties.set("maven.wagon.http.ssl.insecure", "true");
		systemProperties.set("maven.resolver.transport", "wagon");

		// Act
		WildflyApplicationConfiguration app = new WildflyApplicationConfiguration() {
		};
		final String mavenArgs = app.generateAdditionalMavenArgs();

		// Assert
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dwildfly-maven-plugin.groupId=%s", app.wildflyMavenPluginGroupId())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dwildfly-maven-plugin.artifactId=%s", app.wildflyMavenPluginArtifactId())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dwildfly-maven-plugin.version=%s", app.wildflyMavenPluginVersion())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dwildfly.ee-feature-pack.location=%s", app.eeFeaturePackLocation())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.feature-pack.location=%s", app.featurePackLocation())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dwildfly.cloud-feature-pack.location=%s", app.cloudFeaturePackLocation())));
		Assertions.assertTrue(mavenArgs.contains(String.format(" -Dwildfly.datasources-feature-pack.location=%s",
				app.datasourcesFeaturePackLocation())));
		Assertions.assertTrue(mavenArgs.contains(String.format(" -Dkeycloak-saml-adapter-galleon-pack.version=%s",
				app.keycloakSamlAdapterFeaturePackVersion())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.ee-channel.groupId=%s", app.eeChannelGroupId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.ee-channel.artifactId=%s", app.eeChannelArtifactId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.ee-channel.version=%s", app.eeChannelVersion())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.xp-channel.groupId=%s", app.xpChannelGroupId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.xp-channel.artifactId=%s", app.xpChannelArtifactId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dwildfly.xp-channel.version=%s", app.xpChannelVersion())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dbom.wildfly-ee.groupId=%s", app.bomsEeGroupId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dbom.wildfly-ee.artifactId=%s", app.bomsEeArtifactId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dbom.wildfly-ee.version=%s", app.bomsEeServerVersion())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dbom.wildfly-ejb-client.groupId=%s", app.bomsEjbClientGroupId())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dbom.wildfly-ejb-client.artifactId=%s", app.bomsEjbClientArtifactId())));
		Assertions.assertTrue(
				mavenArgs.contains(String.format(" -Dbom.wildfly-ejb-client.version=%s", app.bomsEjbClientVersion())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dbom.wildfly-microprofile.groupId=%s", app.bomsMicroprofileGroupId())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dbom.wildfly-microprofile.artifactId=%s", app.bomsMicroprofileArtifactId())));
		Assertions.assertTrue(mavenArgs
				.contains(String.format(" -Dbom.wildfly-microprofile.version=%s", app.bomsMicroprofileVersion())));
		Assertions.assertTrue(mavenArgs.contains("-Dmaven.wagon.http.ssl.insecure=true"));
		Assertions.assertTrue(mavenArgs.contains("-Dmaven.resolver.transport=wagon"));
	}

	@Test
	void configureMavenProxyWithNullUrl() {
		WildflyApplicationConfiguration app = new WildflyApplicationConfiguration() {
		};
		Map<String, String> envVars = new LinkedHashMap<>();
		String result = app.configureMavenProxy(envVars, null, null, null);
		Assertions.assertEquals("", result);
		Assertions.assertTrue(envVars.isEmpty());
	}

	@Test
	void configureMavenProxyWithUrlOnly() {
		WildflyApplicationConfiguration app = new WildflyApplicationConfiguration() {
		};
		Map<String, String> envVars = new LinkedHashMap<>();
		String result = app.configureMavenProxy(envVars, "https://proxy.example.com", null, null);
		Assertions.assertEquals(" -Dinsecure.repositories=WARN", result);
		Assertions.assertEquals(2, envVars.size());
		Assertions.assertEquals("https://proxy.example.com", envVars.get("MAVEN_MIRROR_URL"));
		Assertions.assertEquals("eap-qe-maven-proxy-repository", envVars.get("MAVEN_MIRROR_ID"));
	}

	@Test
	void configureMavenProxyWithUrlAndCredentials() {
		WildflyApplicationConfiguration app = new WildflyApplicationConfiguration() {
		};
		Map<String, String> envVars = new LinkedHashMap<>();
		String result = app.configureMavenProxy(envVars, "https://proxy.example.com", "user", "pass");
		Assertions.assertEquals(" -Dinsecure.repositories=WARN", result);
		Assertions.assertEquals(6, envVars.size());
		Assertions.assertEquals("https://proxy.example.com", envVars.get("MAVEN_MIRROR_URL"));
		Assertions.assertEquals("eap-qe-maven-proxy-repository", envVars.get("MAVEN_MIRROR_ID"));
		Assertions.assertEquals("https://proxy.example.com", envVars.get("MAVEN_REPO_URL"));
		Assertions.assertEquals("eap-qe-maven-proxy-repository", envVars.get("MAVEN_REPO_ID"));
		Assertions.assertEquals("user", envVars.get("MAVEN_REPO_USERNAME"));
		Assertions.assertEquals("pass", envVars.get("MAVEN_REPO_PASSWORD"));
	}
}
