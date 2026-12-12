# AI Usage Disclosure

## Relevant Information

As required
by Section 2.2.3 of
the [SU AI Guidelines](https://www.uni-sofia.bg/index.php/bul/content/download/363037/2325667/version/3/file/%D0%9D%D0%B0%D1%81%D0%BE%D0%BA%D0%B8+%D0%B7%D0%B0+%D0%B8%D0%B7%D0%BF%D0%BE%D0%BB%D0%B7%D0%B2%D0%B0%D0%BD%D0%B5+%D0%BD%D0%B0+%D0%A1%D0%98%D0%98+%D0%B2+%D0%A1%D0%A3+23.09.2026.pdf)
from September 23, 2026:

- **AI system:** GitHub Copilot, version 1.0.117.
- **Model:** Auto mode, which selects the model dynamically. The specific model name
  and model version were not exposed in this environment.
- **Purpose:** Review the implementation against the assignment specification, discuss
  object-oriented design and testing, and help identify implementation issues.
- **Nature and scope of generated or transformed content:** Copilot implemented a separation of `VibeOrchestrator`
  functionality into fleet, router,
  analyzer, and policy components; converted `EligibilityPolicy` methods to static
  methods and updated their callers; created test-class skeletons; and drafted unit tests. It also provided information
  for this disclosure.