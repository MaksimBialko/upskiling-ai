Goal: Confirm the local machine and access rights are sufficient before any tooling changes or coding begin.

Checklist:

java -version → JDK version compatible with target Spring Boot version installed and on PATH
./gradlew -v (or gradle -v) → Gradle wrapper present/working
node -v and npm -v → Node LTS and npm available
git --version → Git installed, user name/email configured (git config --global user.name/email)
IDE available (IntelliJ IDEA or equivalent) with Java + Gradle + JS/TS plugin support
Network/VPN access to https://ai-proxy.lab.epam.com/anthropic confirmed (e.g., curl -I or ping through VPN client)
A valid DIAL API key obtained and confirmed to work with a trivial request (can be deferred to Step 5 if key provisioning takes time, but access request should be filed now)
Access to the Jira project/story confirmed (able to comment/update)
Definition of Done:

A short written note (can be a scratch file or Jira comment) listing: tool, version found, status (OK / missing / wrong version), and access confirmations (VPN, DIAL key request filed).
No tool installs or code written yet — this step is discovery only.