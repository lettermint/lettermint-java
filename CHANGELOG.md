# [2.0.0](https://github.com/lettermint/lettermint-java/compare/v1.2.0...v2.0.0) (2026-05-11)

### Features

* add Team API endpoints support ([#21](https://github.com/lettermint/lettermint-java/issues/21)) ([9ca8009](https://github.com/lettermint/lettermint-java/commit/9ca8009d7ba9a17addf34702376ff67a1986d00f))
* release SDK v2 ([a7436d5](https://github.com/lettermint/lettermint-java/commit/a7436d5c8acf9c8a5b0a37e05c11761c487ade8b))

### BREAKING CHANGES

* SDK v2 changes client structure, response types, and token configuration.

# [1.2.0](https://github.com/lettermint/lettermint-java/compare/v1.1.1...v1.2.0) (2026-03-27)

### Bug Fixes

* downgrade okhttp for compatibility ([ad246c9](https://github.com/lettermint/lettermint-java/commit/ad246c9ff0f2e7fad9b370d450d1bde2efb6b958))

### Features

* add contentType parameter to Attachment and EmailEndpoint.attach method ([bfcffe4](https://github.com/lettermint/lettermint-java/commit/bfcffe4e38927a54608cff4d58ef366fda1adcc9))

## [v3.4.0](https://github.com/lettermint/lettermint-java/compare/v3.3.0...v3.4.0) - 2026-12-02

### What's Changed

* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.22.4 to 2.23.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/78
* chore(deps): bump gradle-wrapper from 9.8.2 to 9.9.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/77
* chore(deps): bump gradle-wrapper from 9.9.0 to 9.9.1 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/79
* ci: add a ci job that sums up the pull request checks by @bjarn in https://github.com/lettermint/lettermint-java/pull/80
* chore(deps): bump gradle-wrapper from 9.9.1 to 9.9.2 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/83
* chore(deps): bump stefanzweifel/changelog-updater-action from 1.12.0 to 1.13.3 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/82
* chore(deps): bump actions/create-github-app-token from 3.3.0 to 3.4.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/81
* feat: update team API tokens by @bjarn in https://github.com/lettermint/lettermint-java/pull/84
* feat: upgrade and rotate the DKIM key of a domain by @bjarn in https://github.com/lettermint/lettermint-java/pull/85
* feat: manage a project's custom tracking domain by @bjarn in https://github.com/lettermint/lettermint-java/pull/86
* feat: support inbound malware quarantine, unmatched action and complaint rate by @bjarn in https://github.com/lettermint/lettermint-java/pull/88
* feat: manage the inbound rules of a route by @bjarn in https://github.com/lettermint/lettermint-java/pull/89

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v3.3.0...v3.4.0

## [v3.3.0](https://github.com/lettermint/lettermint-java/compare/v3.2.0...v3.3.0) - 2026-10-30

### What's Changed

* feat: add the inbound.rejected webhook event by @bjarn in https://github.com/lettermint/lettermint-java/pull/72
* chore(deps): bump gradle-wrapper from 9.8.1 to 9.8.2 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/73
* feat: manage project API tokens by @bjarn in https://github.com/lettermint/lettermint-java/pull/74
* feat: manage team API tokens by @bjarn in https://github.com/lettermint/lettermint-java/pull/75

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v3.2.0...v3.3.0

## [v3.2.0](https://github.com/lettermint/lettermint-java/compare/v3.1.0...v3.2.0) - 2026-10-23

### What's Changed

* chore(deps): bump gradle-wrapper from 9.6.1 to 9.8.1 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/62
* chore(deps): bump actions/create-github-app-token from 3.2.0 to 3.3.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/61
* feat: add messages resend by @bjarn in https://github.com/lettermint/lettermint-java/pull/63
* feat: add per-email idempotency keys to batch send by @bjarn in https://github.com/lettermint/lettermint-java/pull/64
* feat: add webhook delivery retry by @bjarn in https://github.com/lettermint/lettermint-java/pull/66
* feat: add team invites by @bjarn in https://github.com/lettermint/lettermint-java/pull/67
* feat: add team role management by @bjarn in https://github.com/lettermint/lettermint-java/pull/68
* feat: add team member removal and a project filter for the member list by @bjarn in https://github.com/lettermint/lettermint-java/pull/69
* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.22.3 to 2.22.4 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/71

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v3.1.0...v3.2.0

## [v3.1.0](https://github.com/lettermint/lettermint-java/compare/v3.0.0...v3.1.0) - 2026-10-11

### What's Changed

* feat: add analyticsPages, retryAfter on server errors and the latest API types by @bjarn in https://github.com/lettermint/lettermint-java/pull/60

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v3.0.0...v3.1.0

## [v3.0.0](https://github.com/lettermint/lettermint-java/compare/v2.7.0...v3.0.0) - 2026-10-04

### What's Changed

* feat(webhooks): support Basic Auth credentials and read flags by @bjarn in https://github.com/lettermint/lettermint-java/pull/58
* feat!: Lettermint Java SDK 3.0 by @bjarn in https://github.com/lettermint/lettermint-java/pull/59

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.7.0...v3.0.0

## [v2.7.0](https://github.com/lettermint/lettermint-java/compare/v2.6.0...v2.7.0) - 2026-10-01

### What's Changed

* Use the SDK release bot for changelog updates by @bjarn in https://github.com/lettermint/lettermint-java/pull/50
* chore(deps): bump actions/create-github-app-token from 2.2.2 to 3.2.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/51
* Read the release bot identity from GitHub by @bjarn in https://github.com/lettermint/lettermint-java/pull/52
* feat(api): add sandbox delivery contracts by @bjarn in https://github.com/lettermint/lettermint-java/pull/53
* feat(api): add analytics and project report forwarding by @bjarn in https://github.com/lettermint/lettermint-java/pull/54
* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.22.2 to 2.22.3 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/55
* fix(api): preserve cancellation ABI and expose inbound route domains by @bjarn in https://github.com/lettermint/lettermint-java/pull/57

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.6.0...v2.7.0

## [v2.6.0](https://github.com/lettermint/lettermint-java/compare/v2.5.0...v2.6.0) - 2026-09-14

### What's Changed

* feat: add typed message tags by @bjarn in https://github.com/lettermint/lettermint-java/pull/48
* chore: add all team as code owners by @bjarn in https://github.com/lettermint/lettermint-java/pull/49

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.5.0...v2.6.0

## [v2.5.0](https://github.com/lettermint/lettermint-java/compare/v2.4.0...v2.5.0) - 2026-09-05

### What's Changed

* feat(api): support quarantined inbound message processing by @bjarn in https://github.com/lettermint/lettermint-java/pull/47

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.4.0...v2.5.0

## [v2.4.0](https://github.com/lettermint/lettermint-java/compare/v2.3.0...v2.4.0) - 2026-08-27

### What's Changed

* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.22.1 to 2.22.2 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/42
* feat(api): support scheduled message delivery by @bjarn in https://github.com/lettermint/lettermint-java/pull/43
* Sync pom.xml jackson-databind with Gradle 2.22.2 by @bjarn in https://github.com/lettermint/lettermint-java/pull/46
* chore(deps): bump actions/setup-java from 5 to 6 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/44

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.3.0...v2.4.0

## [v2.3.0](https://github.com/lettermint/lettermint-java/compare/v2.2.0...v2.3.0) - 2026-08-19

### What's Changed

* feat(api): support message tags and disposable email suppression by @bjarn in https://github.com/lettermint/lettermint-java/pull/39

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.2.0...v2.3.0

## [v2.2.0](https://github.com/lettermint/lettermint-java/compare/v2.1.0...v2.2.0) - 2026-08-13

### What's Changed

* chore(deps): bump actions/checkout from 6 to 7 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/28
* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.21.3 to 2.22.0 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/24
* chore(deps): bump com.fasterxml.jackson.core:jackson-databind from 2.22.0 to 2.22.1 by @dependabot[bot] in https://github.com/lettermint/lettermint-java/pull/34
* feat(api): add team RBAC and fix email tags, settings, and batch headers by @bjarn in https://github.com/lettermint/lettermint-java/pull/36

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.1.0...v2.2.0

## [v2.1.0](https://github.com/lettermint/lettermint-java/compare/v1.1.1...v2.1.0) - 2026-07-07

### What's Changed

* chore: update README for v2 API by @bjarn in https://github.com/lettermint/lettermint-java/pull/25
* ci(release): publish Java SDK from GitHub releases by @bjarn in https://github.com/lettermint/lettermint-java/pull/33
* feat: add route settings, webhook auto-reply events, and blocked file types by @bjarn in https://github.com/lettermint/lettermint-java/pull/32

**Full Changelog**: https://github.com/lettermint/lettermint-java/compare/v2.0.0...v2.1.0

## [1.1.1](https://github.com/lettermint/lettermint-java/compare/v1.1.0...v1.1.1) (2026-03-18)

### Bug Fixes

* use okhttp-jvm artifact to resolve ClassNotFoundException for Maven consumers ([10f0588](https://github.com/lettermint/lettermint-java/commit/10f058870ceaf64b2fca4d5e847864b2a53e72b5))

# [1.1.0](https://github.com/lettermint/lettermint-java/compare/v1.0.2...v1.1.0) (2026-02-27)

### Features

* support multiple reply-to addresses in EmailEndpoint ([2787307](https://github.com/lettermint/lettermint-java/commit/2787307d9d8c89216dc5914a0781929f4fd5a08f))

## [1.0.2](https://github.com/lettermint/lettermint-java/compare/v1.0.1...v1.0.2) (2026-02-25)

### Bug Fixes

* naming in docs ([608ff3b](https://github.com/lettermint/lettermint-java/commit/608ff3b402731f01c836cf281f6a04c11ca74a62))
* rename routeId parameter to route ([fae9ec6](https://github.com/lettermint/lettermint-java/commit/fae9ec6de53d4d21af1d7101eff934d1af042ca8))

## [1.0.1](https://github.com/lettermint/lettermint-java/compare/v1.0.0...v1.0.1) (2026-01-29)

### Bug Fixes

* update release process to include manual OSSRH upload ([64c27ef](https://github.com/lettermint/lettermint-java/commit/64c27ef7d75939f4c78577d9d7014756085c3edd))

# 1.0.0 (2026-01-29)

### Features

* initial commit ([1d2c8b6](https://github.com/lettermint/lettermint-java/commit/1d2c8b617d9f7ebb0ac6f34833524d01ae1ef27d))
