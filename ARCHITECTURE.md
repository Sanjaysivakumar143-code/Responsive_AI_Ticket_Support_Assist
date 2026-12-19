
Controller  →  Service  →  Repository  →  Database (H2)
                  ↓
             LLM Provider (abstraction: Mock or OpenAI-compatible)



Design Patterns Used
Strategy pattern — LlmProvider is the strategy interface; MockLlmProvider and OpenAiLlmProvider are interchangeable implementations. TicketAnalysisService depends only on the interface and never knows which concrete strategy is active.
Dependency Injection (Spring's core mechanism) — every collaborator (TicketRepository, LlmProvider, etc.) is injected via constructor, never instantiated with new inside business logic. This is what makes swapping providers a config change instead of a code change.
DTO pattern — CreateTicketRequest, TicketResponse, AnalysisResponse, ErrorResponse are all separate from the JPA entity (Ticket). The API's public shape can evolve independently of the database schema.
Repository pattern — TicketRepository abstracts persistence behind JpaRepository, so the service layer never writes SQL or JPQL directly (aside from the one custom filter query, if you added pagination).
Exception translation / Centralized exception handling — @RestControllerAdvice (GlobalExceptionHandler) converts internal exceptions (TicketNotFoundException, validation errors, type mismatches) into consistent HTTP responses in one place, rather than scattering try/catch blocks across controllers.
Fire-and-forget async dispatch — @Async on analyzeAsync() decouples ticket creation from ticket analysis; the caller do

