---
description: Check the dependencies, plan their upgrades, and queue them one after another
title: Plan dependency upgrades
cron: 0 7 * * *
workflow: Plan only
# Optional settings:
#   model: opus          leave out to use the project's
#   priority: low        of the task this makes; the items it plans have their own
---
Plan the upgrades of this project's dependencies. Change nothing in the repository: what you make
is a set of tasks in Grabbo's queue that other agents implement, one after another, as soon as
they are free.

1. **Find the dependencies.** Every manifest in the repository (package.json with its lockfile,
   Cargo.toml, pyproject.toml / requirements, go.mod, build.gradle(.kts) and version catalogs,
   pom.xml, Gemfile, and so on), and the version each dependency is on now. Include build tooling
   and plugins (Gradle, Kotlin, Node, compilers) and pinned versions in CI workflows and Dockerfiles.

2. **Find the latest versions.** Use the ecosystem's own tool where it has one (`bun outdated`,
   `npm outdated`, `cargo outdated`, `./gradlew dependencyUpdates` when the plugin is there),
   otherwise the registry (npm, crates.io, PyPI, Maven Central). Stable releases only: no alphas,
   betas, release candidates or milestones.

3. **Read what changed.** For every dependency that is behind, read the changelog or release notes
   from the version after the current one up to the latest (GitHub releases, CHANGELOG.md, the
   project's migration guide). Note breaking changes, deprecations that affect this code, new
   minimum versions (of the language, the runtime, other dependencies), and security fixes. Search
   this repository for the APIs a breaking change touches, so you know whether it applies here.

4. **Make the plan.** Group upgrades that are small and safe to do together (patch and minor
   releases without breaking changes, or a family of packages that release together) into one
   item. Give an upgrade that needs code changes, or that is risky, an item of its own. Order the
   items so that one an other depends on comes first, and say so in the later item.

5. **Queue it, in order.** First list this project's open tasks with Grabbo's tools
   (`list_tasks`), and leave out upgrades that a task already covers: update that task instead when
   its target version is now out of date. Then add one task per item with `create_task`, in the
   order of the plan, each with `queue: true` and `start: true` so an agent picks it up without
   waiting for anyone. Give each task `after`: the number of the task made for the item before it
   (and of an open upgrade task it builds on), so they run one after another: upgrades change the
   same build files, and side by side they would conflict. An upgrade that is risky outside the
   code, such as a database's major version that needs a data migration, or one that needs a
   decision from the user, goes to the backlog instead (`queue: false`): it may be merged and
   deployed without anyone looking. Say so in its description and in your summary. Write each for
   an agent that knows nothing of this session:
   - title: what is upgraded and to what, e.g. "Upgrade Ktor 2.3.12 → 3.1.0".
   - priority: high for security fixes, low for patch-only groups, normal otherwise. The order
     comes from `after`, so the priority only says how much it matters.
   - description: the dependencies and versions (from → to), what the changelogs say matters for
     this project with links to them, the code that has to change, and how to tell the upgrade
     worked (which builds and tests to run).

When nothing is behind, or every upgrade already has a task, add nothing and say so.

In your summary, give the plan as a table (order, item, upgrades, risk, task number) and name what
you left out and why.
