package io.aetherium.ai.memory;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
/** Development/test store. Process-local only; not durable or production-encrypted. */
public final class InMemoryScopedMemoryStore implements MemoryStore {
 private final Map<String,Map<String,String>> scopes=new ConcurrentHashMap<>();
 @Override public void put(String scope,String key,String value){
  validate(scope,"scope"); validate(key,"key"); if(value==null) throw new IllegalArgumentException("value required");
  scopes.computeIfAbsent(scope,k->new ConcurrentHashMap<>()).put(key,value);
 }
 @Override public Optional<String> get(String scope,String key){
  validate(scope,"scope"); validate(key,"key"); return Optional.ofNullable(scopes.getOrDefault(scope,Map.of()).get(key));
 }
 @Override public boolean delete(String scope,String key){
  validate(scope,"scope"); validate(key,"key"); Map<String,String> values=scopes.get(scope);
  if(values==null)return false; boolean removed=values.remove(key)!=null; if(values.isEmpty())scopes.remove(scope,values); return removed;
 }
 private static void validate(String value,String name){
  if(value==null||value.isBlank()||value.length()>256)throw new IllegalArgumentException(name+" invalid");
 }
}
