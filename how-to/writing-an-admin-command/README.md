# writing-an-admin-command

Ping/echo responses, cache clear from five to zero, and four processed payloads.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/writing-an-admin-command -am package
mvn -pl how-to/writing-an-admin-command exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/WritingAnAdminCommandExample.java).

## Flow Diagram

The following diagram illustrates the admin command architecture:

```mermaid
flowchart TD
    %% Command Sources
    programmatic["Programmatic Invocation<br>(AdminCommandRequest)"]
    cli["CLI Interface<br>(CliAdminCommandProcessor)"]
    
    %% Admin Infrastructure
    registry["AdminCommandRegistry<br>(Central Command Registry)"]
    processor["AdminCommandProcessor<br>(Command Dispatcher)"]
    
    %% Command Registrants
    eventProcessor["AdminCommandExampleProcessor<br>(Event Processor with Commands)"]
    customService["CustomAdminService<br>(Service with Commands)"]
    serverAdmin["MongooseServerAdmin<br>(Built-in Server Commands)"]
    
    %% Command Categories
    processorCommands["Processor Commands<br>• processor.ping<br>• processor.echo<br>• processor.status"]
    serviceCommands["Service Commands<br>• service.time<br>• service.cache.size<br>• service.cache.clear<br>• service.cache.add"]
    serverCommands["Server Commands<br>• server.services.list<br>• server.processors.list"]
    builtinCommands["Built-in Commands<br>• help<br>• commands<br>• eventSources"]
    
    %% Execution Context
    processorThread["Processor Agent Thread<br>(Async via Event Queue)"]
    callerThread["Caller Thread<br>(Direct Execution)"]
    
    %% Output Channels
    output["Command Output<br>(Consumer&lt;Object&gt; out)"]
    error["Error Output<br>(Consumer&lt;Object&gt; err)"]
    
    %% Flow connections
    programmatic --> registry
    cli --> registry
    registry --> processor
    
    %% Registration
    eventProcessor --> |"@ServiceRegistered"| registry
    customService --> |"@ServiceRegistered"| registry
    serverAdmin --> |"@ServiceRegistered"| registry
    
    %% Command routing
    processor --> processorCommands
    processor --> serviceCommands
    processor --> serverCommands
    processor --> builtinCommands
    
    %% Execution context routing
    processorCommands --> processorThread
    serviceCommands --> callerThread
    serverCommands --> callerThread
    builtinCommands --> callerThread
    
    %% Output routing
    processorThread --> output
    processorThread --> error
    callerThread --> output
    callerThread --> error
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef infrastructure fill:#fbf,stroke:#333,stroke-width:2px
    classDef registrant fill:#bfb,stroke:#333,stroke-width:2px
    classDef commands fill:#fffacd,stroke:#333,stroke-width:1px
    classDef execution fill:#e6ffe6,stroke:#333,stroke-width:2px
    classDef output fill:#fbb,stroke:#333,stroke-width:2px
    
    class programmatic,cli source
    class registry,processor infrastructure
    class eventProcessor,customService,serverAdmin registrant
    class processorCommands,serviceCommands,serverCommands,builtinCommands commands
    class processorThread,callerThread execution
    class output,error output
```

## Key Components

### AdminCommandRegistry
Central registry for registering and invoking admin commands. Services and processors inject this via `@ServiceRegistered` to register their commands.

### AdminCommandProcessor  
Service that routes commands through the event flow and hosts built-in commands (help, commands, eventSources).

### Command Function Signature
All admin commands implement:
See the linked Java source for the current implementation.

### Execution Context
- **Processor commands**: Executed asynchronously on the processor's agent thread via event queue
- **Service commands**: Executed directly in the caller thread
