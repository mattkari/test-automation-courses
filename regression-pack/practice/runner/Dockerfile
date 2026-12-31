# A GitHub Actions runner in a container. The image has Java, Maven and the browsers already.
# The tag must be the Playwright version in pom.xml.
FROM mcr.microsoft.com/playwright/java:v1.66.1-noble

ARG RUNNER_VERSION=2.339.1
ARG RUNNER_SHA256=e281e58381a03c67a5f4387b0323ac57c879e24872a46e14570b1ef0690f49d0

RUN apt-get update && apt-get install -y --no-install-recommends curl git python3 \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /runner
RUN curl -fsSL -o /tmp/runner.tar.gz "https://github.com/actions/runner/releases/download/v${RUNNER_VERSION}/actions-runner-linux-arm64-${RUNNER_VERSION}.tar.gz" \
    && echo "${RUNNER_SHA256}  /tmp/runner.tar.gz" | sha256sum -c - \
    && tar xzf /tmp/runner.tar.gz && rm /tmp/runner.tar.gz \
    && ./bin/installdependencies.sh && rm -rf /var/lib/apt/lists/* \
    && chown -R pwuser:pwuser /runner
COPY start.sh /start.sh
USER pwuser
ENV HOME=/home/pwuser PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1
CMD ["sh", "/start.sh"]
