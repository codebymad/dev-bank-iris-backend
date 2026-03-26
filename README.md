# dev-bank-iris-orch

## It's just an Orchestrator

### It's Responsible for communication between HOST, LLM, TOOLS_LAYER

1. Start Ollama Service
2. Make sure the model is available (I'm using gemma3:1b) - so Orchestrator can Talk to LLM


# dev-bank-tools

## It's the heart, its has all data logic needed for orchestrator

### It's connected to all tools & data needed. like Bank DB, Machine Learning logic etc

---

### COMMUNICATION FLOW DESIGN

| Flow # | Communication From | To               |
|--------|--------------------|------------------|
| 1      | HOST               | ORCHESTRATOR     |
| 2      | ORCHESTRATOR       | TOOLS_LAYER      |
| 3      | ORCHESTRATOR       | LLM              |
| 4      | TOOLS_LAYER        | DB, ML, OTHER(S) |

* ORCHESTRATOR & TOOLS_LAYER is built on Java - Spring Boot
* ORCHESTRATOR communicates with LLM (currently using Spring AI - Ollama but not through API)
* LLM is used for NLP (Natural Language Processing) & Intent Recognization
* TOOLS_LAYER communicates with Banking DB, Machine Learning Tools, etc
* TOOLS_LAYER job is to provide data requested by orchestrator


```mermaid
flowchart LR

    Root["User"]

    Host["AI Bot(In a Host)"]

%%    subgraph ORCH[orchestrator module]
%%        direction TB
%%        A[Spring Boot App<br/>OrchestratorApplication]
%%        B[Controllers]
%%        C[Services]
%%%%        A --> B
%%%%        B --> C
%%    end'

    ORCH["Orchestrator"]
    
    NLP["LLM (For NLP)"]

    subgraph TOOLS["Tools Layer(Serve Bank Data)"]
        direction TB
%%        D[Databases]
%%        E[Machine Learning]
%%        F[Shared Clients]
%%        D --> E
%%        D --> F
    end

    Root -- asks --> Host
    Host -- response --> Root
    Host <-- api --> ORCH
    ORCH <-->|depends on| NLP
    ORCH <-->|depends on| TOOLS
```



