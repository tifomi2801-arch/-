package trainer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public class Trainer implements ClientModInitializer {
 private boolean enabled, held, driving;
 private void release(Minecraft c) {
  if (!driving) return;
  c.options.keyUp.setDown(false); c.options.keyDown.setDown(false); c.options.keyJump.setDown(false); driving=false;
 }
 public void onInitializeClient() { ClientTickEvents.END_CLIENT_TICK.register(this::tick); }
 private void tick(Minecraft c) {
  if(c.player==null || c.level==null || c.gameMode==null || c.screen!=null || !c.isLocalServer()) { release(c); enabled=false; return; }
  boolean pressed=GLFW.glfwGetKey(c.getWindow().handle(), GLFW.GLFW_KEY_F)==GLFW.GLFW_PRESS;
  if(pressed&&!held) { enabled=!enabled; c.player.displayClientMessage(Component.literal("PvP Trainer: "+(enabled?"ON":"OFF")),true); }
  held=pressed;
  if(!enabled) { release(c); return; }
  Player target=null; double best=36;
  for(Player p:c.level.players()) { if(p==c.player||!p.isAlive()||p.isSpectator()||p.isCreative()) continue; double d=c.player.distanceToSqr(p); if(d<best){best=d;target=p;} }
  if(target==null){release(c);return;}
  double x=target.getX()-c.player.getX(), z=target.getZ()-c.player.getZ(), y=target.getEyeY()-c.player.getEyeY();
  double horizontal=Math.hypot(x,z);
  c.player.setYRot((float)Math.toDegrees(Math.atan2(-x,z))); c.player.setXRot((float)-Math.toDegrees(Math.atan2(y,horizontal)));
  driving=true;
  c.options.keyUp.setDown(horizontal>2.9); c.options.keyDown.setDown(horizontal<2.6); c.options.keyJump.setDown(c.player.onGround());
  if(best<=9 && c.player.hasLineOfSight(target) && c.player.getAttackStrengthScale(0.5f)>=0.95f){ c.gameMode.attack(c.player,target); c.player.swing(InteractionHand.MAIN_HAND); }
 }
}
