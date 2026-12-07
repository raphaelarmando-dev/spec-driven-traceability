# Contributing to Noisy Boy

Thanks for your interest. The project is in an early stage and has a single maintainer, so please open an issue to talk about a change before you start on a big one.

## Set up

1. Install the tools pinned in `mise.toml` (`mise install`): Java 25 and Node 26.
2. Enable the git hooks, once per clone:

   ```
   git config core.hooksPath .githooks
   ```

3. Check that everything works: `cd backend && ./mvnw verify` (on Windows, `mvnw.cmd verify`).

## How work is done

Work is spec-driven:

1. Every change starts from a task in [`specs/`](specs/README.md). If there is no task for it, write or update the spec first.
2. Create one branch per task, named `type/task-id-short-description`, for example `feat/task-012-read-front-matter`. Types: `feat`, `fix`, `test`, `docs`, `refactor`, `build`, `ci`, `chore`.
3. Write the tests together with the code. A test that checks an acceptance criterion carries its ID: `@Tag("REQ-001/AC-1")` in JUnit, `[REQ-001/AC-1]` in the Vitest test name.
4. Open a pull request against `main`. It is squash-merged, so each task becomes one commit.

## Commits and pull requests

- [Conventional Commits](https://www.conventionalcommits.org/), in English, first line up to about 72 characters, in the imperative: `feat(parser): read YAML front matter from specs`.
- A footer with the task: `Refs: TASK-012`.
- The pull request title is the commit subject. The body follows this model:

  ```
  What changed:
  - ...

  Why:
  - ...

  How to test:
  - ...

  Refs: TASK-012
  ```

- The CI must be green before the merge.
- Line endings are LF, enforced by `.gitattributes`.

## Tests and style

- Every new behavior comes with a test. Never delete or weaken a test just to make the suite pass.
- Backend tests that start Spring (`@SpringBootTest`) carry `@Tag("integration")`. The `pre-commit` hook skips them; `pre-push` and the CI run everything.
- Java formatting is checked by Spotless (`./mvnw spotless:apply` fixes it). Frontend code is checked by oxlint (`npm run lint`).
- Comments are short: name the thing or explain why. No decorative comments.

## Never commit

- Secrets, keys, tokens or passwords. The CI runs a secret scan on the whole history.
- Personal e-mail addresses.

## Security issues

Do not open a public issue for a vulnerability. Follow [SECURITY.md](SECURITY.md).

## License

By contributing, you agree that your contribution is licensed under the [Apache License 2.0](LICENSE).
