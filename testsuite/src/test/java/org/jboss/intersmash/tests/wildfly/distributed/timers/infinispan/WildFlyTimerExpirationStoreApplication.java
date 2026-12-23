/**
* Copyright (C) 2026 Red Hat, Inc.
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
package org.jboss.intersmash.tests.wildfly.distributed.timers.infinispan;

import cz.xtf.core.openshift.OpenShifts;
import io.fabric8.kubernetes.api.model.EnvVar;
import io.fabric8.kubernetes.api.model.EnvVarBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jboss.intersmash.IntersmashConfig;
import org.jboss.intersmash.application.input.BuildInput;
import org.jboss.intersmash.application.input.BuildInputBuilder;
import org.jboss.intersmash.application.openshift.WildflyImageOpenShiftApplication;
import org.jboss.intersmash.tests.wildfly.WildflyApplicationConfiguration;

/**
 * Set up a WildFly/JBoss EAP application that starts a configured server, which holds the timers execution metadata.
 */
public class WildFlyTimerExpirationStoreApplication
		implements WildflyImageOpenShiftApplication, WildflyApplicationConfiguration {

	public static final String NAME = "timer-expiration-store";
	private final BuildInput buildInput;
	final String applicationDir = "wildfly/timer-expiration-store";
	private final List<EnvVar> environmentVariables = new ArrayList<>();

	public WildFlyTimerExpirationStoreApplication() {

		// Set the build input
		buildInput = new BuildInputBuilder()
				.uri(IntersmashConfig.deploymentsRepositoryUrl())
				.ref(IntersmashConfig.deploymentsRepositoryRef())
				.build();

		// setup environment variables
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_SERVICE_HOST")
						.withValue(PostgresqlTimerExpirationStoreApplication.POSTGRESQL_NAME)
						.build());
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_SERVICE_PORT")
						.withValue("5432")
						.build());
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_DATABASE")
						.withValue(PostgresqlTimerExpirationStoreApplication.POSTGRESQL_DATABASE)
						.build());
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_USER")
						.withValue(PostgresqlTimerExpirationStoreApplication.POSTGRESQL_USER)
						.build());
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_PASSWORD")
						.withValue(PostgresqlTimerExpirationStoreApplication.POSTGRESQL_PASSWORD)
						.build());
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("POSTGRESQL_DRIVER_VERSION")
						.withValue(System.getProperty("org.jboss.eap.datasources.postgresql.driver.version"))
						.build());
		// doesn't have to form a cluster with the other application in the test
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("JBOSS_DEFAULT_MULTICAST_ADDRESS")
						.withValue("230.0.0.5")
						.build());

		// JGroups clustering needs this
		environmentVariables.add(
				new EnvVarBuilder()
						.withName("KUBERNETES_NAMESPACE")
						.withValue(OpenShifts.master().getNamespace())
						.build());

		// EJB Client credentials used by timer-expiration-store to access distributed-timers-infinispan
		environmentVariables.add(new EnvVarBuilder()
				.withName("TIMER_EXPIRATION_SECURITY_PRINCIPAL")
				.withValue(WildFlyDistributedTimersApplication.TIMER_EXPIRATION_SECURITY_PRINCIPAL).build());
		environmentVariables.add(new EnvVarBuilder()
				.withName("TIMER_EXPIRATION_SECURITY_CREDENTIALS")
				.withValue(WildFlyDistributedTimersApplication.TIMER_EXPIRATION_SECURITY_CREDENTIALS).build());

		// More env vars
		// TODO: this appears in many application descriptors that implement WildflyImageOpenShiftApplication and
		//  WildflyApplicationConfiguration, therefore it might be refactored into a unique interface method
		environmentVariables.add(
				new EnvVarBuilder().withName("MAVEN_S2I_ARTIFACT_DIRS")
						.withValue(applicationDir + "/target")
						.build());

		String mavenAdditionalArgs = generateAdditionalMavenArgs()
				.concat(" -pl " + applicationDir + " -am");

		Map<String, String> proxyEnvVars = configureMavenProxy(
				IntersmashConfig.mavenMirrorUrl(),
				IntersmashConfig.mavenMirrorId(),
				IntersmashConfig.mavenRepoUrl(),
				IntersmashConfig.mavenRepoId(),
				IntersmashConfig.mavenRepoUsername(),
				IntersmashConfig.mavenRepoPassword());
		proxyEnvVars.forEach((name, value) -> environmentVariables.add(
				new EnvVarBuilder().withName(name).withValue(value).build()));

		environmentVariables.add(
				new EnvVarBuilder().withName("MAVEN_ARGS_APPEND")
						.withValue(mavenAdditionalArgs)
						.build());

		environmentVariables.add(new EnvVarBuilder()
				.withName("SCRIPT_DEBUG")
				.withValue(IntersmashConfig.scriptDebug() != null ? IntersmashConfig.scriptDebug() : "false").build());
	}

	@Override
	public String getName() {
		return NAME;
	}

	@Override
	public BuildInput getBuildInput() {
		return buildInput;
	}

	@Override
	public List<EnvVar> getEnvVars() {
		return Collections.unmodifiableList(environmentVariables);
	}
}
