# Security policy

## Supported versions

Noisy Boy is in pre-alpha and has no stable releases yet. Only the latest commit on `main` is supported.

## Reporting a vulnerability

Please do not open a public issue or pull request for a security problem.

Use GitHub's private reporting instead: go to the [Security tab](https://github.com/raphaelarmando-dev/spec-driven-traceability/security/advisories/new) of this repository and choose **Report a vulnerability**. Only the maintainer can see the report.

Please include:

- what the problem is and where it is (file, endpoint or command);
- the steps to reproduce it;
- the impact you expect.

## What to expect

This is a one-person project, so replies are best effort. I aim to acknowledge a report within a week and to tell you what I decided. Fixes land on `main` through the usual pull request flow, and credit is given if you want it.

## Scope

The tool runs locally and reads Markdown files from a git repository you point it at. Reports about the backend (`/api`), the packaged jar, the build and CI configuration, and the dependencies are all welcome.
