package io.aetherium.ai.engine;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
/** Thread-safe registry; only trusted bootstrap code should register tools. */
public final class ToolRegistry {
 private final Map<String,AgentTool> tools=new ConcurrentHashMap<>();
 public void register(AgentTool tool){
  if(tool==null||tool.id()==null||tool.id().isBlank()) throw new IllegalArgumentException("Tool ID required");
  if(tools.putIfAbsent(tool.id(),tool)!=null) throw new IllegalStateException("Duplicate tool: "+tool.id());
 }
 public Optional<AgentTool> find(String id){return Optional.ofNullable(tools.get(id));}
 public boolean contains(String id){return tools.containsKey(id);}
}
