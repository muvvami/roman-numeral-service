# AI Usage

I used AI assistance on this project and want to be upfront about how.

## Tool

**Claude Code** by Anthropic (model: `claude-sonnet-4-6`), running as a VS Code extension. I worked with it interactively throughout the project — not as a one-shot "write me this service" prompt, but as a back-and-forth coding assistant.

## Why I used it

I use AI the same way I use a good IDE or a reference doc — to reduce friction on the mechanical parts so I can focus on the parts that actually require judgment. Setting up a Spring Boot project, writing a Maven POM, and laying out a multi-stage Dockerfile are things I've done before. Generating those with AI and reviewing them is faster and more reliable than typing from memory. The time saved there went into verifying the algorithm, thinking through edge cases, and making the Docker setup production-defensible.

## How the work actually went

I read the assessment PDF first and mapped out everything before writing any code: the base requirement, all three extensions, the constraint on not using libraries for the conversion logic, the specific JSON shapes, the parallel processing requirement for Extension 2. That reading was mine — I used Claude to validate that I hadn't missed anything.

From there I worked through each piece conversationally, reviewing and questioning what came back rather than accepting it as-is.

**Conversion algorithm** — The greedy subtraction approach is straightforward once you understand why 13 entries are needed instead of just 7. The six subtractive combinations (CM, CD, XC, XL, IX, IV) each need their own entry in the table, otherwise you'd need conditional logic. I checked the lookup table against the [Wikipedia spec](https://en.wikipedia.org/wiki/Roman_numerals) and traced the boundary values (1, 4, 9, 40, 90, 400, 900, 3999) by hand before trusting the output.

**Range endpoint URL** — The spec says `GET /romannumeral?min=&max=` on the same path as the single query, not a sub-path like `/romannumeral/range`. I caught this and directed the controller to use Spring's `params`-based `@GetMapping` routing, which lets both handlers live at `/romannumeral` and dispatches based on which query parameters are present.

**Parallel ordering** — The range handler creates futures via `IntStream.rangeClosed` (ascending), then joins them in the same list order. Joining in creation order, not completion order, is what guarantees ascending output without a sort step. I confirmed this before shipping it.

**Error handling** — Three failure modes fall out of the spec: out-of-range input, non-integer input (type mismatch from Spring's binding), and missing parameters. I checked that the exception handler covers all three and returns plain text, not JSON — which the spec explicitly calls out for error responses.

**Tests** — The initial test draft was missing a few cases. I added: negative input, float input (e.g., `?query=3.14`), and a missing-parameter test for the single conversion endpoint. These are the kinds of inputs a real client might accidentally send.

**Docker hardening** — The first Dockerfile draft used `apk add maven`, which installs whatever Maven version Alpine happens to ship — not reproducible. I switched the build stage to the official `maven:3.9-eclipse-temurin-17` image. I also split `mvn dependency:go-offline` into its own layer before copying the source, so changing a `.java` file doesn't invalidate the dependency download layer. The non-root user and the JVM container flags (`-XX:+UseContainerSupport`, `-XX:MaxRAMPercentage=75.0`) were things I added after thinking about what a production deployment actually requires — the JVM without those flags reads host RAM instead of the container's cgroup limit and over-allocates heap.

**Spring Boot version bug I caught** — The initial POM had Spring Boot 3.3.4. The `logging.structured.format.console=ecs` property is only supported in 3.4+, so logs were coming out as plain text during local testing. I noticed this, tracked down the cause, and bumped the POM to 3.4.5.

## What AI produced vs. what I drove

AI produced first drafts of: the project scaffold, `pom.xml`, the converter, controller, DTOs, exception handler, `application.properties`, the Dockerfile structure, and most of the initial test cases.

I made all the technology decisions: Java over JavaScript, Spring Boot, `CompletableFuture` for parallel processing, Micrometer + Prometheus for metrics, ECS logging. I verified the conversion algorithm against the spec, fixed the range endpoint URL, hardened the Docker setup, and added the missing test cases.

Every file in this repo I can read line by line, explain the choices, and defend the tradeoffs. I reviewed everything before it went in.
