package com.acme.gym;
import com.acme.gym.host.GymServerMain;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
class GymServerTest {
 @TempDir Path temp;
 @Test @Timeout(60) void startExportWhileRunningAndCleanStop() throws Exception {
  Path run=temp.resolve("fresh-run");
  var json=new ObjectMapper();
  byte[] expectedBytes;
  try (var input=getClass().getResourceAsStream("/gym/expected-output.txt")) { expectedBytes=input.readAllBytes(); }
  String endpoint;
  try(var session=new GymServerMain(run)) {
   endpoint=json.readTree(run.resolve("ready.json").toFile()).path("url").asText();
   long deadline=System.nanoTime()+Duration.ofSeconds(20).toNanos();
   while(!Files.exists(run.resolve("output.txt")) || Files.readAllLines(run.resolve("output.txt")).size()<7) {
    assertTrue(System.nanoTime()<deadline,"seven decisions before deadline"); Thread.sleep(10);
   }
   var actual=Files.readAllLines(run.resolve("output.txt"));
   assertEquals(7,actual.size());
   assertArrayEquals(expectedBytes, Files.readAllBytes(run.resolve("output.txt")), "all seven decisions match the story byte for byte");
   String audit;
   do {
    audit=Files.readString(GymServerMain.export(run));
    if(audit.lines().filter(l->l.startsWith("eventLogRecord:")).count()>=14)break;
    assertTrue(System.nanoTime()<deadline,"complete live export before deadline");Thread.sleep(10);
   }while(true);
   assertEquals(14,audit.lines().filter(l->l.startsWith("eventLogRecord:")).count(),"one control and thirteen business records");
   assertTrue(audit.contains("already inside") == false,"export includes the version's second-tap evidence");
   var records=java.util.Arrays.stream(audit.split("(?m)^eventLogRecord:")).skip(1).toList();
   assertTrue(records.get(1).contains("Join[memberId=m1, name=Ana]"), "m1 is Ana");
   assertTrue(records.get(2).contains("Join[memberId=m2, name=Ben]"), "m2 is Ben");
   assertTrue(records.get(9).contains("Enter[memberId=m1]"), "record 9 is Ana's second tap");
   assertTrue(records.get(10).contains("Enter[memberId=m2]"), "record 10 is Ben's entry");
   assertTrue(session.isRunning(),"export must not stop the server");
   assertThrows(FileAlreadyExistsException.class,()->new GymServerMain(run),"never reuse pointer state without a membership checkpoint");
  }
  assertEquals("complete\n",Files.readString(run.resolve("stopped.txt")));
  assertFalse(Files.exists(run.resolve("registry/gym-demo")),"registry must disappear after clean stop");
  assertThrows(IllegalStateException.class,()->GymServerMain.export(run),"no stale live export");
  try(var client=java.net.http.HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build()) {
   var request=java.net.http.HttpRequest.newBuilder(java.net.URI.create(endpoint+"/api/audit/files")).timeout(Duration.ofSeconds(2)).GET().build();
   assertThrows(java.io.IOException.class,()->client.send(request,java.net.http.HttpResponse.BodyHandlers.ofString()),"stop must close the admin listener, not just its registry entry");
  }
 }
}
