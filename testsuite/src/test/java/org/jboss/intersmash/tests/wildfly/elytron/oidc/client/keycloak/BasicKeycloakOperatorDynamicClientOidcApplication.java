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
package org.jboss.intersmash.tests.wildfly.elytron.oidc.client.keycloak;

import cz.xtf.core.openshift.OpenShifts;
import io.fabric8.kubernetes.api.model.Secret;
import io.fabric8.kubernetes.api.model.SecretBuilder;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.commons.io.FileUtils;
import org.jboss.intersmash.application.openshift.OpenShiftApplication;
import org.jboss.intersmash.application.openshift.PostgreSQLImageOpenShiftApplication;
import org.jboss.intersmash.application.operator.KeycloakOperatorApplication;
import org.jboss.intersmash.tests.wildfly.util.SimpleCommandLineBasedKeystoreGenerator;
import org.keycloak.k8s.v2beta1.Keycloak;
import org.keycloak.k8s.v2beta1.KeycloakBuilder;
import org.keycloak.k8s.v2beta1.KeycloakRealmImport;
import org.keycloak.k8s.v2beta1.KeycloakRealmImportBuilder;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.RealmBuilder;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.Clients;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.Components;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.ComponentsBuilder;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.RequiredActionsBuilder;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.Users;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.UsersBuilder;
import org.keycloak.k8s.v2beta1.keycloakrealmimportspec.realm.users.CredentialsBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.DbBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.HostnameBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.HttpBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.IngressBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.db.PasswordSecretBuilder;
import org.keycloak.k8s.v2beta1.keycloakspec.db.UsernameSecretBuilder;

/**
 * Deploys one basic Keycloak instance with a realm with users and a client.
 * This can be re-used and extended with other realms and/or clients for different applications.
 */
public class BasicKeycloakOperatorDynamicClientOidcApplication implements KeycloakOperatorApplication, OpenShiftApplication {

	/** Application name for the Keycloak service. */
	public static final String APP_NAME = "sso-basic-dc";
	// operator creates route which is prefixed by "keycloak" while APP_NAME is not used for route.
	/** Route name for the Keycloak service. */
	public static final String KEYCLOAK_ROUTE = APP_NAME;

	/** Name of the Keycloak realm for authentication. */
	protected static final String REALM_NAME = "basic-auth";
	/** Client ID for the WildFly Elytron OIDC service. */
	protected static final String WILDFLY_CLIENT_ELYTRON_NAME = "wildfly-basic-elytron-auth-service";
	/** Number of Keycloak instances to deploy. */
	protected static final long KEYCLOAK_INSTANCES = 1;
	/** Shared secret for OIDC client authentication. */
	protected static final String SSO_OIDC_CLIENT_SECRET = "3up7r37cr7doidccli7ntpa33word";

	/** The Keycloak instance custom resource. */
	protected final Keycloak keycloak;
	/** List of Keycloak realm import custom resources. */
	protected final List<KeycloakRealmImport> keycloakRealmImports = new ArrayList<>();
	/** List of Kubernetes secrets for certificates and credentials. */
	protected final List<Secret> secrets = new ArrayList<>();

	/** Username for the admin user with client registration permissions. */
	public static final String OIDC_USER_NAME = "admin";
	/** Password for the admin user with client registration permissions. */
	public static final String OIDC_USER_PASSWORD = "admin1234pa33word";

	/** Certificate name used for HTTPS encryption. */
	public static final String HTTPS_CERTIFICATE_NAME = APP_NAME;
	/** Keystore password for HTTPS certificates. */
	public static final String HTTPS_KEYSTORE_PASSWORD = "1234password";

	/** Username for test user with the correct role assignment. */
	protected static final String USER_NAME_WITH_CORRECT_ROLE = "user1";
	/** Password for test user with the correct role assignment. */
	protected static final String USER_PASSWORD_WITH_CORRECT_ROLE = "password1";
	/** Username for test user with incorrect role assignment. */
	protected static final String USER_NAME_WITH_WRONG_ROLE = "admin2";
	/** Password for test user with incorrect role assignment. */
	protected static final String USER_PASSWORD_WITH_WRONG_ROLE = "password2";

	/**
	 * Creates a new Keycloak instance
	 *
	 * @throws IOException if an I/O error occurs during certificate generation
	 */
	public BasicKeycloakOperatorDynamicClientOidcApplication() throws IOException {
		final String hostName = OpenShifts.master().generateHostname(APP_NAME);

		// Private Key + Self-signed certificate to encrypt traffic to the Keycloak service
		// https://www.keycloak.org/docs/latest/server_admin/index.html#loading-keys-from-a-java-keystore
		final SimpleCommandLineBasedKeystoreGenerator.CertificateInfo keycloakCertificate = SimpleCommandLineBasedKeystoreGenerator
				.generateCertificate(
						OpenShifts.master().generateHostname(APP_NAME),
						HTTPS_CERTIFICATE_NAME,
						HTTPS_KEYSTORE_PASSWORD,
						HTTPS_KEYSTORE_PASSWORD,
						Collections.emptyList());

		Secret httpsSecret = new SecretBuilder()
				.withNewMetadata()
				.withName(APP_NAME + "-keystore")
				.withLabels(Collections.singletonMap("app", APP_NAME))
				.endMetadata()
				.addToData(Map.of("tls.crt",
						Base64.getEncoder()
								.encodeToString(FileUtils.readFileToByteArray(keycloakCertificate.certificate.toFile()))))
				.addToData(Map.of("tls.key",
						Base64.getEncoder()
								.encodeToString(FileUtils.readFileToByteArray(keycloakCertificate.privatekey.toFile()))))
				.build();
		secrets.add(httpsSecret);

		keycloak = new KeycloakBuilder()
				.withNewMetadata()
				.withName(APP_NAME)
				.withLabels(Collections.singletonMap("app", APP_NAME))
				.endMetadata()
				.withNewSpec()
				.withInstances(KEYCLOAK_INSTANCES)
				.withDb(new DbBuilder()
						.withVendor("postgres")
						.withHost(KeycloakPostgresqlApplication.getServiceName())
						.withPort(KeycloakPostgresqlApplication.getServicePort())
						.withUsernameSecret(new UsernameSecretBuilder()
								.withName(KeycloakPostgresqlApplication.getServiceSecretName())
								.withKey(PostgreSQLImageOpenShiftApplication.POSTGRESQL_USER_KEY)
								.build())
						.withPasswordSecret(new PasswordSecretBuilder()
								.withName(KeycloakPostgresqlApplication.getServiceSecretName())
								.withKey(PostgreSQLImageOpenShiftApplication.POSTGRESQL_PASSWORD_KEY)
								.build())
						.withDatabase(KeycloakPostgresqlApplication.getServiceDbName())
						.build())
				.withHostname(new HostnameBuilder()
						.withHostname(hostName)
						.build())
				.withHttp(
						new HttpBuilder()
								.withTlsSecret(httpsSecret.getMetadata().getName())
								.build())
				// On OCP 4.12+ .spec.ingress.className must be set
				.withIngress(new IngressBuilder().withClassName("openshift-default").build())
				// The Intersmash Keycloak provisioner sets the keycloak image for the Keycloak CRs, when it is defined
				// via configuration properties. In such a case, as the Keycloak documentation recommends,
				// .spec.startOptimized must be set to false.
				.withStartOptimized(false)
				.endSpec()
				.build();

		keycloakRealmImports.add(
				new KeycloakRealmImportBuilder()
						.withNewMetadata()
						.withName(REALM_NAME)
						.withLabels(Collections.singletonMap("app", APP_NAME))
						.endMetadata()
						.withNewSpec()
						.withKeycloakCRName(keycloak.getMetadata().getName())
						.withRealm(new RealmBuilder()
								.withRequiredActions(
										new RequiredActionsBuilder().withAlias("CONFIGURE_TOTP").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("TERMS_AND_CONDITIONS").withEnabled(false)
												.build(),
										new RequiredActionsBuilder().withAlias("UPDATE_PASSWORD").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("UPDATE_PROFILE").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("VERIFY_EMAIL").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("delete_account").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("webauthn-register").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("webauthn-register-passwordless")
												.withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("VERIFY_PROFILE").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("delete_credential").withEnabled(false).build(),
										new RequiredActionsBuilder().withAlias("update_user_locale").withEnabled(false).build())
								.withId(REALM_NAME)
								.withRealm(REALM_NAME)
								.withEnabled(true)
								.withDisplayName(REALM_NAME)
								.withUsers(
										getUsers())
								.withClients(
										getClients())
								.withComponents(Map.of(CLIENT_REGISTRATION_POLICY_TYPE, getClientRegistrationPolicies()))
								.build())
						.endSpec()
						.build());
	}

	/** Component type of the Keycloak client registration policies. */
	private static final String CLIENT_REGISTRATION_POLICY_TYPE = "org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy";

	/** Protocol mapper types allowed by default by the Keycloak client registration policies. */
	private static final List<String> DEFAULT_ALLOWED_PROTOCOL_MAPPER_TYPES = List.of(
			"oidc-full-name-mapper", "oidc-sha256-pairwise-sub-mapper", "oidc-address-mapper",
			"saml-user-property-mapper", "oidc-usermodel-property-mapper", "saml-role-list-mapper",
			"saml-user-attribute-mapper", "oidc-usermodel-attribute-mapper");

	/**
	 * Defines the client registration policies of the realm.
	 *
	 * <h2>How the OIDC client is registered</h2>
	 * <p>
	 * No OIDC client is pre-configured in this realm (see {@link #getClients()}): the WildFly/JBoss EAP image
	 * registers it at startup when {@code OIDC_PROVIDER_URL}, {@code OIDC_USER_NAME} and {@code OIDC_USER_PASSWORD}
	 * are set. The {@code oidc-keycloak-hooks.sh} launch script in wildfly-cekit-modules first gets an access token
	 * for {@link #OIDC_USER_NAME} via the {@code admin-cli} client (password grant). It then {@code POST}s a client
	 * representation (redirect URIs, client id, secret) to {@code <realm>/clients-registrations/default} with
	 * {@code Authorization: Bearer <token>}. That makes the request <i>authenticated</i> for Keycloak, so the
	 * realm's <i>authenticated</i> client registration policies apply. The script doesn't set
	 * {@code fullScopeAllowed}, so the client gets the Keycloak default ({@code true}). The deployment's
	 * {@code web.xml} security constraints rely on the realm roles (e.g. {@code user}) carried in the access token,
	 * and a client gets realm roles into its tokens only through full scope (or explicit scope mappings, which the
	 * script doesn't create).
	 * </p>
	 *
	 * <h2>What changed in Keycloak</h2>
	 * <p>
	 * The fix for <b>CVE-2026-109081</b> ("Restrict defaultRoles and full scope via client registration policies")
	 * changed the default client registration policies:
	 * </p>
	 * <ul>
	 * <li>the existing <i>Full Scope Disabled</i> policy (provider id {@code scope}), until then applied only to
	 * <i>anonymous</i> registrations, is now added to the <i>authenticated</i> policies as well. Its
	 * {@code afterRegister} unconditionally calls {@code clientModel.setFullScopeAllowed(false)}, and updates trying
	 * to re-enable full scope are rejected with {@code 403};</li>
	 * <li>a new <i>Default Roles Disabled</i> policy (provider id {@code default-roles}) rejects registration requests
	 * that use the deprecated {@code defaultRoles} field.</li>
	 * </ul>
	 * <p>
	 * Upstream Keycloak <b>26.6.8</b> (backport, migrator {@code MigrateTo26_6_8}) and <b>26.8.2</b>
	 * ({@code MigrateTo26_8_2}) ship the change, and it is part of <b>27.0.0</b>. RHBK 26.6 images built on top of
	 * those sources (e.g. {@code rhbk/keycloak-rhel9:26.6-28}) include it too. Keycloak 26.4.x, 26.5.x, 26.6.0-26.6.7,
	 * 26.7.x and 26.8.0-26.8.1 are <i>not</i> affected. The migrator also adds the new policies to realms that already
	 * exist when the server is upgraded.
	 * </p>
	 * <p>
	 * As a result, the client the WildFly image registers gets {@code fullScopeAllowed=false}, the access token
	 * carries no realm roles, and every user, including {@link #USER_NAME_WITH_CORRECT_ROLE}, gets
	 * {@code 403 Forbidden} on the secured content.
	 * </p>
	 *
	 * <h2>Workaround applied here</h2>
	 * <p>
	 * {@code DefaultClientRegistrationPolicies.addDefaultPolicies(realm)} creates the default policies only when the
	 * realm has <i>no</i> component of type {@value #CLIENT_REGISTRATION_POLICY_TYPE}. Hence this method defines the
	 * same policies Keycloak 26.6.8+ would create by default, <b>minus</b> <i>Full Scope Disabled</i> for the
	 * <i>authenticated</i> sub-type. This is the remedy the Keycloak upgrade notes document: "Realm administrators who
	 * intentionally want Dynamic Client Registration to manage these settings can remove the corresponding
	 * policies". <i>Full Scope Disabled</i> stays in place for anonymous registrations.
	 * </p>
	 * <p>
	 * The realm import doesn't re-add the removed policy: {@code RealmManager.importRealm} runs realm migrators (and
	 * so {@code MigrateTo26_6_8.migrateRealm}, which adds missing policies) only when the imported representation
	 * sets {@code keycloakVersion}. <b>Don't</b> set {@code keycloakVersion} on this realm, or the workaround is undone.
	 * </p>
	 * <p>
	 * <b>Compatibility:</b> the <i>Default Roles Disabled</i> ({@code default-roles}) provider exists only in the
	 * Keycloak versions listed above. On older servers (e.g. 26.4.x) the client registration service fails with
	 * {@code Policy of type 'default-roles' not found}, so this realm definition requires a Keycloak version that
	 * includes the CVE-2026-109081 fix. In Keycloak 27.0.0, {@code default-roles} and {@code allowed-protocol-mappers}
	 * are retired (keycloak/keycloak#55463) and skipped during realm import, so they are harmless there.
	 * </p>
	 *
	 * <h2>Is this a bug?</h2>
	 * <ul>
	 * <li><b>Keycloak:</b> no. The change is an intentional security hardening, documented as a <i>breaking change</i>
	 * in the upgrade notes. Letting an authenticated DCR caller (who may hold only {@code create-client}) register a
	 * full-scope client lets that client mint tokens carrying any realm role of its users.</li>
	 * <li><b>WildFly/JBoss EAP:</b> not a bug in the strict sense, since the script still registers the client
	 * correctly. However, the image's OIDC auto-registration feature now produces clients whose tokens carry no
	 * realm roles, so role-based security silently stops working against patched Keycloak versions. That is worth
	 * documenting (or handling, e.g. by adding explicit role scope mappings through the Admin REST API) in
	 * wildfly-cekit-modules.</li>
	 * </ul>
	 *
	 * @see <a href="https://github.com/keycloak/keycloak/commit/8aabe42cb990">keycloak/keycloak 8aabe42 - Restrict
	 *      defaultRoles and full scope via client registration policies (#54887, CVE-2026-109081, main)</a>
	 * @see <a href="https://github.com/keycloak/keycloak/commit/b3525f710e4f">keycloak/keycloak b3525f7 - 26.6.8
	 *      backport of the above</a>
	 * @see <a href="https://github.com/keycloak/keycloak/issues/54702">keycloak/keycloak#54702</a>
	 * @see <a href="https://github.com/keycloak/keycloak/issues/55463">keycloak/keycloak#55463 - retired
	 *      client registration policies (27.0.0)</a>
	 * @see <a href="https://www.keycloak.org/securing-apps/client-registration">Keycloak - Client registration
	 *      service, client registration policies</a>
	 * @see <a href=
	 *      "https://github.com/wildfly/wildfly-cekit-modules/blob/main/jboss/container/wildfly/launch/oidc/added/oidc-keycloak-hooks.sh">
	 *      wildfly-cekit-modules - oidc-keycloak-hooks.sh</a>
	 *
	 * @return client registration policies for the Keycloak realm
	 */
	private static List<Components> getClientRegistrationPolicies() {
		final String anonymous = "anonymous";
		final String authenticated = "authenticated";
		List<Components> policies = new ArrayList<>();
		// anonymous only
		policies.add(clientRegistrationPolicy("Trusted Hosts", "trusted-hosts", anonymous,
				Map.of("host-sending-registration-request-must-match", List.of("true"),
						"client-uris-must-match", List.of("true"))));
		policies.add(clientRegistrationPolicy("Consent Required", "consent-required", anonymous, Map.of()));
		policies.add(clientRegistrationPolicy("Full Scope Disabled", "scope", anonymous, Map.of()));
		policies.add(clientRegistrationPolicy("Max Clients Limit", "max-clients", anonymous,
				Map.of("max-clients", List.of("200"))));
		// both anonymous and authenticated
		for (String subType : List.of(anonymous, authenticated)) {
			policies.add(clientRegistrationPolicy("Default Roles Disabled", "default-roles", subType, Map.of()));
			policies.add(clientRegistrationPolicy("Allowed Protocol Mapper Types", "allowed-protocol-mappers", subType,
					Map.of("allowed-protocol-mapper-types", DEFAULT_ALLOWED_PROTOCOL_MAPPER_TYPES)));
			policies.add(clientRegistrationPolicy("Allowed Client Scopes", "allowed-client-templates", subType,
					Map.of("allow-default-scopes", List.of("true"))));
			policies.add(clientRegistrationPolicy("Allowed Registration Web Origins", "registration-web-origins", subType,
					Map.of()));
		}
		return policies;
	}

	private static Components clientRegistrationPolicy(String name, String providerId, String subType,
			Map<String, List<String>> config) {
		return new ComponentsBuilder()
				.withName(name)
				.withProviderId(providerId)
				.withSubType(subType)
				.withConfig(config)
				.build();
	}

	/**
	 * Defines users for the Keycloak realm.
	 * Specifically, this class also creates a used for registering OIDC clients that is assigned to the following roles:
	 * "create-client", "manage-realm", "manage-clients";
	 *
	 * @return users for the Keycloak realm
	 */
	private static Users[] getUsers() {
		return new Users[] { new UsersBuilder()
				.withUsername(OIDC_USER_NAME)
				.withEnabled(true)
				.withCredentials(new CredentialsBuilder()
						.withType("password")
						.withValue(OIDC_USER_PASSWORD)
						.build())
				.withRealmRoles("user", "admin")
				.withClientRoles(Map.of("realm-management", Arrays.asList("create-client")))
				.build(),
				new UsersBuilder()
						.withUsername(USER_NAME_WITH_CORRECT_ROLE)
						.withEnabled(true)
						.withCredentials(new CredentialsBuilder()
								.withType("password")
								.withValue(USER_PASSWORD_WITH_CORRECT_ROLE)
								.build())
						.withRealmRoles("user")
						.build(),
				new UsersBuilder()
						.withUsername(USER_NAME_WITH_WRONG_ROLE)
						.withEnabled(true)
						.withCredentials(new CredentialsBuilder()
								.withType("password")
								.withValue(USER_PASSWORD_WITH_WRONG_ROLE)
								.build())
						.withRealmRoles("admin")
						.build() };
	}

	/**
	 * Return the list of pre-configured OIDC Clients: we don't have any in this class
	 * @return the list of pre-configured OIDC Clients
	 */
	protected Clients getClients() {
		return null;
	}

	/**
	 * Get the Keycloak realm imports for this application.
	 *
	 * @return the list of Keycloak realm imports
	 */
	@Override
	public List<KeycloakRealmImport> getKeycloakRealmImports() {
		return keycloakRealmImports;
	}

	/**
	 * Get the Keycloak instance for this application.
	 *
	 * @return the Keycloak instance
	 */
	@Override
	public Keycloak getKeycloak() {
		return this.keycloak;
	}

	/**
	 * Get the application name.
	 *
	 * @return the application name
	 */
	@Override
	public String getName() {
		return APP_NAME;
	}

	/**
	 * Get a route to Keycloak.
	 *
	 * @return route to Keycloak
	 */
	public static String getRoute() {
		return OpenShifts.master().generateHostname(KEYCLOAK_ROUTE);
	}

	/**
	 * Get the Kubernetes secrets for this application.
	 *
	 * @return unmodifiable list of Kubernetes secrets
	 */
	@Override
	public List<Secret> getSecrets() {
		return Collections.unmodifiableList(secrets);
	}
}
