# Your own runner

The demo shop is behind Cloudflare. On 31 December 2026 it answered a GitHub-hosted machine with status 403 and a bot check, so all 25 scenarios failed there. The same pack passed on a Raspberry Pi at home. We do not try to trick the bot check. The jobs run on a machine that the shop accepts.

```
sh runner/install.sh OWNER/REPOSITORY
```

This is for a 64-bit ARM machine with Docker. For another machine, change the download and its checksum in `Dockerfile`.

**Only with a private repository.** A runner executes what a pull request brings. GitHub advises against self-hosted runners for public repositories, and `install.sh` stops if the repository is public.

The container has no folders of the machine and no Docker socket, and it does not run as root. It can still reach your home network. Remove it like this:

```
docker rm -f regression-pack-runner && docker volume rm regression-pack-runner
```

Then delete the runner in the repository: Settings, Actions, Runners.
