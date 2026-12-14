package io.aetherium.ai.api;
import java.util.Map;
import java.util.Objects;
public record ToolResult(boolean success,String output,Map<String,String> metadata) {
 public ToolResult { output=Objects.requireNonNullElse(output,""); metadata=Map.copyOf(Objects.requireNonNull(metadata)); }
 public static ToolResult success(String output){return new ToolResult(true,output,Map.of());}
 public static ToolResult failure(String reason){return new ToolResult(false,reason,Map.of());}
}
