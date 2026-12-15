# Contributing to DigiLogBook

Thank you for helping improve this project! Every kind of fix is welcome: code bugs, wrong documentation, typos, and missing tests.

## 1. Pick something to work on

- Find a problem by using the app, comparing the docs against the code, or checking open issues.
- Before starting, check that nobody else is already working on it. If an issue exists, comment `"I'll take this"` and wait to be assigned. If none exists, open one using the issue template.
- Keep each pull request focused on one problem. Small PRs get reviewed faster.

## 2. Set up

1. Fork the repository and clone your fork.
2. Add the original repository as `upstream`:
   `git remote add upstream <original-repo-url>`
3. Follow the Installation steps in the [README](README.md) and verify the app runs.

## 3. Make your change

1. Update from upstream: `git fetch upstream` then
   `git switch -c yourname/short-description upstream/main`
2. Make the smallest change that fixes the problem. Do not reformat or rename unrelated code.
3. Fix the **root cause** of the problem, not just the symptom.
4. Run the app and try the feature you changed. Note the exact steps you used, because you will describe them in your pull request.

## 4. Commit

Write a short message in the imperative mood, such as `Fix search to ignore case`
or `Update installation steps in README`. Mention the issue number if there is one
(for example `Fixes #12`).

## 5. Open a pull request

1. Push your branch to your fork: `git push -u origin yourname/short-description`
2. Open a pull request against the `main` branch of the original repository.
3. Fill in the template: what was wrong, how you fixed it, and how you checked it.
4. Link the issue clearly:
   * Use `Fixes #<issue-number>` if this PR completely resolves the issue.
   * Use `Part of #<issue-number>` if the issue still has remaining work so GitHub does not close it early.
5. If you get stuck or want early feedback, open a Draft PR and tag a maintainer.

## After you open a pull request

A maintainer will review it. They may ask questions or request changes. Reply politely,
push new commits to the same branch, and be patient. Reviewers are volunteers.


## Timelines & Check-Ins

Because this repository is actively maintained, we use a lightweight workflow to keep issues moving smoothly:
* **Small fixes / bugs:** Please open a Pull Request (or share a quick status update) within **3–5 days** of being assigned.
* **Larger features / refactors:** Please open a **Draft PR** or check in within **7 days** so we know work is underway.
* If there is no activity after the timeline passes, we may check in or unassign the issue so others can pick it up. No hard feelings, just let us know if life gets busy!

## Be kind

Be respectful and assume good intentions, whether you are the author or the reviewer.