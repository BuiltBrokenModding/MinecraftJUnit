# Developer guide: setting up Maven publication signing

This guide documents the local OpenPGP signing setup for this project’s Maven publication. The build uses Gradle’s built-in Signing plugin with the keyring-file configuration supported by the project’s Gradle 4.10.3 wrapper. Signing produces detached `.asc` files for the publication POM and its main, sources, and Javadoc JARs.

## 1. Install GnuPG

On Windows, install Gpg4win and open a new PowerShell session. Confirm GnuPG is available:

```powershell
gpg --version
```

If the command is not found, use the full path to `gpg.exe` (Gpg4win installs it under `C:\Program Files\GnuPG\bin\gpg.exe`) or open a new terminal so the updated `PATH` is loaded.

## 2. Create a signing key

Start the interactive key generator:

```powershell
gpg --full-generate-key
```

For the key used by this project, the choices were:

1. Select **RSA and RSA**.
2. Set the key size to **4096 bits**.
3. Set an expiration of **2 years**; set a reminder to extend the key and refresh the published public key before it expires.
4. Use a durable name and email address you control. The user ID and email become public when the public key is distributed.
5. Protect the key with a strong passphrase. Do not share or commit the passphrase.

List the secret key and its full fingerprint:

```powershell
gpg --list-secret-keys --with-fingerprint --keyid-format LONG
```

The project’s configured key has fingerprint `14D9B53E76784A42E767DDB6DD8A190897840E92` and long key ID `DD8A190897840E92` (the short ID used in the local run configuration is `97840E92`). Always check the full fingerprint when identifying the key; never identify it by short key ID alone.

## 3. Publish and verify the public key

Publish only the public key to a keyserver recognized by Maven Central. For the project’s key, Ubuntu’s keyserver was used:

```powershell
gpg --keyserver hkps://keyserver.ubuntu.com --send-keys 14D9B53E76784A42E767DDB6DD8A190897840E92
```

After the keyserver has had time to synchronize, retrieve the key by its full fingerprint and check that the fingerprint matches:

```powershell
gpg --keyserver hkps://keyserver.ubuntu.com --recv-keys 14D9B53E76784A42E767DDB6DD8A190897840E92
gpg --list-keys --with-fingerprint 14D9B53E76784A42E767DDB6DD8A190897840E92
```

Do not export or upload the secret key in this step. Only the public key belongs on a keyserver.

## 4. Export a protected secret-keyring file

Gradle 4.10.3 uses a secret-keyring file for signing. Export the secret key to a separate file outside the repository. This example uses a per-user GnuPG directory on Windows:

```powershell
$keyring = Join-Path $env:APPDATA 'gnupg\maven-signing-secring.gpg'
gpg --output $keyring --export-secret-keys 14D9B53E76784A42E767DDB6DD8A190897840E92
```

The exported file contains private-key material, even when the key itself is passphrase-protected. Restrict access to it, keep a secure backup, and never place it in the repository, a public artifact, or a log. Set `SIGNING_SECRET_KEY_RING_FILE` in the local IntelliJ run configuration to the exact path produced by the command above.

Do **not** point Gradle at GnuPG’s `trustdb.gpg`. That is a trust database, not a secret-keyring. Export to a distinct file as shown above.

## 5. Configure Gradle’s signing inputs

The project’s `build.gradle` already applies the Signing plugin to the `mavenJava` publication. It reads these environment variables:

| Environment variable | Value |
| --- | --- |
| `SIGNING_KEY_ID` | Key ID; this setup uses `97840E92`. |
| `SIGNING_SECRET_KEY_RING_FILE` | Full path to the exported secret-keyring file. |
| `SIGNING_PASSWORD` | Passphrase chosen when the key was created. |

Supply the passphrase through a local protected environment or an approved secret manager. Do not put it in a checked-in file, command-line argument, or IntelliJ run-configuration XML. The local `Sign Maven Publication` run configuration stores only the key ID and keyring path; the passphrase must be supplied securely to the IDE/Gradle process environment.

The build requires signing when a non-snapshot publication is being published or when `signMavenJavaPublication` is run. Ordinary builds and snapshot versions do not require signing credentials.

## 6. Sign the publication

Use the repository wrapper and its supported Java 8 runtime. From the project root, run:

```powershell
.\gradlew.bat signMavenJavaPublication
```

Alternatively, run the IntelliJ **Sign Maven Publication** Gradle configuration after providing the passphrase securely to the IDE process. The task signs the `mavenJava` publication: the main JAR, sources JAR, Javadoc JAR, and generated POM. It creates detached `.asc` files alongside the publication files; it does not upload anything to Maven Central.

## 7. Verify every signature

Verify each signature with GnuPG. The script reads the project version and Minecraft version from `gradle.properties`, so it does not need editing for each release. Update the archive base name if `archivebase` in `gradle.properties` changes, and adjust the version yourself when verifying a snapshot build:

```powershell
$gpg = 'C:\Program Files\GnuPG\bin\gpg.exe'
$props = Get-Content gradle.properties | Where-Object { $_ -match '^\w+=' } |
    ForEach-Object { $name, $value = $_ -split '=', 2; @{ $name = $value } }
$version = ($props | Where-Object { $_.version }).version
$minecraft = ($props | Where-Object { $_.minecraftVersion }).minecraftVersion
$archive = ($props | Where-Object { $_.archivebase }).archivebase
$base = "build\libs\$archive-$minecraft-$version"
$files = @(
    'build\publications\mavenJava\pom-default.xml',
    "$base.jar",
    "$base-sources.jar",
    "$base-javadoc.jar"
)

foreach ($file in $files) {
    & $gpg --verify "$($file).asc" $file
    if ($LASTEXITCODE -ne 0) {
        throw "Signature verification failed for $file"
    }
}
```

Each verification should report a **Good signature** from the expected key. Confirm the full fingerprint is the project key’s fingerprint above; a matching name alone is not sufficient. In the initial local verification, GnuPG reported good signatures for the POM and all three JARs.

## Troubleshooting

### Gradle says it cannot read `maven-signing-sec.gpg.gpg`

The `SIGNING_SECRET_KEY_RING_FILE` value points to the wrong file. Export the secret key to a dedicated keyring file using step 4, then update the environment variable or active run configuration to that exported file. GnuPG’s `maven-signing-sec.gpg` cannot be used as a signing keyring.

### Gradle cannot unlock the secret key

Check that the configured keyring contains the expected key and that `SIGNING_PASSWORD` is the passphrase for that key. Do not paste the passphrase into logs or chat. If it has been exposed, change the key’s passphrase before using it again.

### No `.asc` files appear

Confirm that the `signMavenJavaPublication` task completed successfully, that the signing environment variables are present in the Gradle process (including when launched from the IDE), and that the task is targeting the `mavenJava` publication.

## Scope and next steps

This guide covers local signing and verification. It does not configure Central Portal credentials or automated CI publication. Keep the signing private key and passphrase in appropriately protected secrets if CI signing is added later; do not commit them to this repository.
