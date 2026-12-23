# Copy these commands into a PowerShell window. Never save a real API key in Git.
$env:AGENT_API_URL = "https://openrouter.ai/api/v1/chat/completions"
$env:AGENT_API_KEY = "replace-with-your-openrouter-key"
$env:AGENT_MODEL_NAME = "nvidia/nemotron-3.5-lightning:free"
$env:AGENT_CONNECT_TIMEOUT_MS = "5000"
$env:AGENT_READ_TIMEOUT_MS = "60000"

.\mvnw.cmd spring-boot:run
