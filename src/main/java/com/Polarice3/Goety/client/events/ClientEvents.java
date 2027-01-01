package com.Polarice3.Goety.client.events;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.blocks.entities.IBarrack;
import com.Polarice3.Goety.api.blocks.entities.IOwnedBlock;
import com.Polarice3.Goety.api.blocks.entities.ITrainingBlock;
import com.Polarice3.Goety.api.blocks.entities.IWaystoneBlock;
import com.Polarice3.Goety.api.entities.IEnchanter;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.INotice;
import com.Polarice3.Goety.api.items.IPosHolder;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.client.audio.*;
import com.Polarice3.Goety.client.gui.overlay.SoulChangePopup;
import com.Polarice3.Goety.client.gui.screen.inventory.BrewRadialMenuScreen;
import com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen;
import com.Polarice3.Goety.client.gui.screen.inventory.TesseractRadialMenuScreen;
import com.Polarice3.Goety.client.render.*;
import com.Polarice3.Goety.client.render.item.CustomItemsRenderer;
import com.Polarice3.Goety.client.render.model.LichModeModel;
import com.Polarice3.Goety.common.blocks.SarcophagusBlock;
import com.Polarice3.Goety.common.blocks.entities.*;
import com.Polarice3.Goety.common.crafting.CauldronSusStewRecipe;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.GuardianServant;
import com.Polarice3.Goety.common.entities.ally.Leapleaf;
import com.Polarice3.Goety.common.entities.ally.golem.FlameConstruct;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.entities.ally.illager.StormCasterServant;
import com.Polarice3.Goety.common.entities.ally.illager.WindCallerServant;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.common.entities.hostile.BroodMother;
import com.Polarice3.Goety.common.entities.hostile.SkullLord;
import com.Polarice3.Goety.common.entities.hostile.Wight;
import com.Polarice3.Goety.common.entities.hostile.WitherNecromancer;
import com.Polarice3.Goety.common.entities.hostile.cultists.Crone;
import com.Polarice3.Goety.common.entities.hostile.cultists.Heresiarch;
import com.Polarice3.Goety.common.entities.hostile.ender.Endersent;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneGolem;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneMonstrosity;
import com.Polarice3.Goety.common.entities.hostile.illagers.StormCaster;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.neutral.ApostleShade;
import com.Polarice3.Goety.common.entities.neutral.CarrionFly;
import com.Polarice3.Goety.common.entities.neutral.InsectSwarm;
import com.Polarice3.Goety.common.entities.neutral.Wildfire;
import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import com.Polarice3.Goety.common.entities.projectiles.IceStorm;
import com.Polarice3.Goety.common.entities.projectiles.Ripple;
import com.Polarice3.Goety.common.entities.util.CameraShake;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.common.items.curios.GloveItem;
import com.Polarice3.Goety.common.items.curios.TargetingMonocleItem;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import com.Polarice3.Goety.common.items.magic.PatrolPlan;
import com.Polarice3.Goety.common.magic.spells.abyss.PrismaBeamSpell;
import com.Polarice3.Goety.common.magic.spells.abyss.WaterJetSpell;
import com.Polarice3.Goety.common.magic.spells.geomancy.BurrowingSpell;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.*;
import com.Polarice3.Goety.common.network.client.brew.CBrewBagKeyPacket;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModKeybindings;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.*;
import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (entity instanceof CorruptedBeam){
                soundHandler.play(new LoopSound(ModSounds.CORRUPT_BEAM_LOOP.get(), entity));
                soundHandler.play(new LoopSound(ModSounds.CORRUPT_BEAM_SOUL.get(), entity));
            }
            if (entity instanceof ApostleShade){
                soundHandler.play(new LoopSound(ModSounds.APOSTLE_SHADE.get(), entity));
            }
            if (entity instanceof Inferno){
                soundHandler.play(new LoopSound(ModSounds.INFERNO_LOOP.get(), entity));
            }
            if (entity instanceof Wildfire){
                soundHandler.play(new LoopSound(ModSounds.WILDFIRE_LOOP.get(), entity));
            }
            if (entity instanceof WindCallerServant || entity instanceof StormCaster || entity instanceof StormCasterServant){
                soundHandler.play(new LoopSound(ModSounds.FLIGHT.get(), 1.0F, 1.3F, entity));
            }
            if (entity instanceof InsectSwarm){
                soundHandler.play(new LoopSound(ModSounds.INSECT_SWARM.get(), entity));
            }
            if (entity instanceof CarrionFly){
                soundHandler.play(new LoopSound(ModSounds.FLY_LOOP.get(), 0.4F, 2.0F, entity));
            }
            if (entity instanceof Wight wight && !wight.isHallucination()){
                soundHandler.play(new WightLoopSound(wight));
            }
            if (entity instanceof IceStorm){
                soundHandler.play(new LoopSound(ModSounds.ICE_STORM_LOOP.get(), entity));
            }
            if (entity instanceof IEnchanter && entity instanceof LivingEntity livingEntity) {
                soundHandler.play(new EnchantBeamLoopSound(livingEntity));
            }
            if (entity instanceof FlameConstruct){
                soundHandler.play(new LoopSound(ModSounds.FLAME_CONSTRUCT_LOOP.get(), 0.15F, 1.0F, entity));
            }
        }
    }

    /**
     * Ripped from @BobMowzie's codes:<a href="https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/ClientEventHandler.java#L211">...</a>
     */
    @SubscribeEvent
    public static void onSetupCamera(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        float delta = Minecraft.getInstance().getFrameTime();
        if (player != null) {
            float ticksExistedDelta = player.tickCount + delta;
            if (MainConfig.CameraShake.get() && !Minecraft.getInstance().isPaused()) {
                float shakeAmplitude = 0;
                for (CameraShake cameraShake : player.level.getEntitiesOfClass(CameraShake.class, player.getBoundingBox().inflate(20))) {
                    if (cameraShake.distanceTo(player) < cameraShake.getRadius()) {
                        shakeAmplitude += cameraShake.getShakeAmount(player, delta);
                    }
                }
                if (shakeAmplitude > 1.0F) {
                    shakeAmplitude = 1.0F;
                }
                event.setPitch((float) (event.getPitch() + shakeAmplitude * Math.cos(ticksExistedDelta * 3.0D + 2.0D) * 25.0D));
                event.setYaw((float) (event.getYaw() + shakeAmplitude * Math.cos(ticksExistedDelta * 5.0D + 1.0D) * 25.0D));
                event.setRoll((float) (event.getRoll() + shakeAmplitude * Math.cos(ticksExistedDelta * 4.0D) * 25.0D));
            }
        }
    }

    public static float PARTIAL_TICK = 0;

    @SubscribeEvent
    public static void renderTick(TickEvent.RenderTickEvent event){
        if (event.phase == TickEvent.Phase.START){
            PARTIAL_TICK = event.renderTickTime;
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
        if (SEHelper.hasCamera(event.player)){
            event.player.turn(0.0F, 0.0F);
            event.player.xxa = 0.0F;
            event.player.zza = 0.0F;
            event.player.setJumping(false);
        }
    }

    @SubscribeEvent
    public static void onInputInteract(InputEvent.InteractionKeyMappingTriggered event){
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player != null){
            if (SEHelper.hasCamera(player)){
                if (event.isAttack() || event.isPickBlock() || event.isUseItem()){
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemUse(LivingEntityUseItemEvent.Start event){
        if (event.getEntity().level instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (WandUtil.getSpell(event.getEntity()) != null && event.getItem().getItem() instanceof IWand){
                ISpell spells = WandUtil.getSpell(event.getEntity());
                if (spells != null) {
                    if (spells.loopSound(event.getEntity()) != null) {
                        soundHandler.play(new ItemLoopSound(spells.loopSound(event.getEntity()), event.getEntity()));
                    } else if (spells instanceof PrismaBeamSpell){
                        soundHandler.play(new GuardianLaserSound(event.getEntity()));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event){
        Entity entity = event.getEntity();
        if (entity.level instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (entity instanceof SquallGolem squallGolem){
                if (squallGolem.noveltyTick == 1) {
                    soundHandler.play(new SummonNoveltySound(squallGolem, ModSounds.SQUALL_GOLEM_ALERT.get()));
                }
            }
            if (event.getEntity() instanceof Leapleaf leapleaf){
                if (leapleaf.noveltyTick == 1) {
                    soundHandler.play(new SummonNoveltySound(leapleaf, ModSounds.LEAPLEAF_ALERT.get()));
                }
            }
            if (event.getEntity() instanceof GuardianServant guardianServant){
                if (guardianServant.playAttackSound){
                    soundHandler.play(new GuardianAttackSound(guardianServant));
                    guardianServant.playAttackSound = false;
                }
            }
            if (MainConfig.BossMusic.get()) {
                if (entity instanceof LivingEntity livingEntity) {
                    if (entity instanceof Wight wight && !wight.isNoAi()) {
                        playPreBossMusic(ModSounds.ENDERMAN_THEME_PRE.get(), ModSounds.ARENA_END.get(), wight, 0.75F, 1.0F, 64, true);
                    }
                    if ((MiscCapHelper.getMobTarget(livingEntity) instanceof Player)
                            || (MiscCapHelper.getMobTarget(livingEntity) instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player)
                            || entity.getType().is(ModTags.EntityTypes.GLOBAL_MUSIC_BOSS)) {
                        if (entity instanceof Apostle apostle && !apostle.isNoAi()) {
                            playBossMusic(ModSounds.APOSTLE_THEME.get(), ModSounds.APOSTLE_THEME_POST.get(), apostle);
                        }
                        if (entity instanceof Vizier vizier && !vizier.isNoAi()) {
                            playBossMusic(ModSounds.VIZIER_THEME.get(), vizier);
                        }
                        if (entity instanceof HostileRedstoneMonstrosity rm && !rm.isNoAi()) {
                            playBossMusic(ModSounds.RM_THEME.get(), ModSounds.BOSS_POST_2.get(), rm, 0.75F, 1.0F);
                        }
                        if (entity instanceof EnderKeeper enderKeeper && !enderKeeper.isNoAi() && !enderKeeper.isIntro()) {
                            playBossMusic(ModSounds.ENDER_KEEPER_THEME.get(), ModSounds.ENDER_KEEPER_THEME_POST.get(), enderKeeper, 0.75F, 0.825F);
                        }
                        if (entity instanceof HostileRedstoneGolem rm && !rm.isNoAi()) {
                            playBossMusic(ModSounds.RG_THEME.get(), ModSounds.BOSS_POST_2.get(), rm, 0.75F, 1.0F);
                        }
                        if (entity instanceof Endersent endersent && !endersent.isNoAi()) {
                            playBossMusic(ModSounds.ENDERSENT_THEME.get(), ModSounds.ARENA_END.get(), endersent, 0.75F, 1.0F);
                        }
                        if (entity instanceof Wight wight && !wight.isNoAi()) {
                            playBossMusic(ModSounds.ENDERMAN_THEME.get(), ModSounds.ARENA_END.get(), wight, 0.75F, 1.0F);
                        }
                        if (entity instanceof Crone crone && !crone.isNoAi()) {
                            playBossMusic(ModSounds.CRONE_THEME.get(), ModSounds.CRONE_THEME_POST.get(), crone, 0.75F, 1.0F);
                        }
                        if (entity instanceof Heresiarch heresiarch && !heresiarch.isNoAi()) {
                            playBossMusic(ModSounds.HERESIARCH_THEME.get(), ModSounds.ARENA_END.get(), heresiarch, 0.75F, 1.0F);
                        }
                        if (entity instanceof SkullLord skullLord && !skullLord.isNoAi()) {
                            playBossMusic(ModSounds.SKULL_LORD_THEME.get(), ModSounds.ARENA_END.get(), skullLord, 0.75F, 1.0F);
                        }
                        if (entity instanceof WitherNecromancer necromancer && !necromancer.isNoAi()) {
                            playBossMusic(ModSounds.WITHER_NECROMANCER_THEME.get(), ModSounds.ARENA_END.get(), necromancer, 0.75F, 1.0F);
                        }
                        if (entity instanceof BroodMother broodMother && !broodMother.isNoAi()) {
                            playBossMusic(ModSounds.BROOD_MOTHER_THEME.get(), ModSounds.BROOD_MOTHER_THEME_POST.get(), broodMother, 0.75F, 1.0F);
                        }
                    }
                }
            }
        }
    }

    public static AbstractTickableSoundInstance PRE_BOSS_MUSIC;
    public static AbstractTickableSoundInstance BOSS_MUSIC;
    public static PostBossMusic POST_BOSS_MUSIC;

    public static void queuePostBossMusic(PostBossMusic music) {
        POST_BOSS_MUSIC = music;
        Minecraft.getInstance().getSoundManager().queueTickingSound(music);
    }

    private static boolean isStale(AbstractTickableSoundInstance music) {
        if (music == null) {
            return true;
        }
        if (music instanceof BossLoopMusic boss) {
            return boss.isStale();
        }
        if (music instanceof PreBossLoopMusic pre) {
            return pre.isStale();
        }
        return music.isStopped();
    }

    public static void stopBossMusic() {
        Minecraft minecraft = Minecraft.getInstance();
        if (PRE_BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(PRE_BOSS_MUSIC);
            PRE_BOSS_MUSIC = null;
        }
        if (BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(BOSS_MUSIC);
            BOSS_MUSIC = null;
        }
        if (POST_BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(POST_BOSS_MUSIC);
            POST_BOSS_MUSIC = null;
        }
    }

    private static void clearAbandonedBossMusic() {
        if (BOSS_MUSIC instanceof BossLoopMusic boss && boss.isAbandoned()) {
            BOSS_MUSIC = null;
        }
        if (PRE_BOSS_MUSIC instanceof PreBossLoopMusic pre && pre.isAbandoned()) {
            PRE_BOSS_MUSIC = null;
        }
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob){
        playPreBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F, 0);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, Mob mob, int withinRange){
        playPreBossMusic(soundEvent, ModSounds.BOSS_POST.get(), mob, 1.0F, 1.0F, withinRange);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, int withinRange){
        playPreBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F, withinRange);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch, int withinRange){
        playPreBossMusic(soundEvent, postBossMusic, mob, volume, pitch, withinRange, false);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch, int withinRange, boolean mustSee){
        if (MainConfig.BossMusic.get()) {
            clearAbandonedBossMusic();
            Minecraft minecraft = Minecraft.getInstance();
            boolean flag = true;
            if (mustSee) {
                Player player = Goety.PROXY.getPlayer();
                if (player != null) {
                    if (!MobUtil.hasVisualLineOfSight(player, mob)) {
                        flag = false;
                    }
                }
            }
            if (soundEvent != null && mob.isAlive()) {
                if (isStale(PRE_BOSS_MUSIC) && flag && PreBossLoopMusic.canPlayFor(mob)) {
                    PRE_BOSS_MUSIC = new PreBossLoopMusic(soundEvent, postBossMusic, mob, volume, pitch, withinRange, mustSee);
                }
            } else {
                PRE_BOSS_MUSIC = null;
            }
            if (PRE_BOSS_MUSIC != null && !minecraft.getSoundManager().isActive(PRE_BOSS_MUSIC)) {
                Minecraft.getInstance().getSoundManager().play(PRE_BOSS_MUSIC);
            }
        }
    }

    public static void playBossMusic(SoundEvent soundEvent, Mob mob){
        playBossMusic(soundEvent, mob, 1.0F, 1.0F);
    }

    public static void playBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob){
        playBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F);
    }

    public static void playBossMusic(SoundEvent soundEvent, Mob mob, float volume, float pitch){
        playBossMusic(soundEvent, ModSounds.BOSS_POST.get(), mob, volume, pitch);
    }

    public static void playBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch){
        if (MainConfig.BossMusic.get()) {
            clearAbandonedBossMusic();
            Minecraft minecraft = Minecraft.getInstance();
            if (soundEvent != null && mob.isAlive()) {
                if (isStale(BOSS_MUSIC)) {
                    BOSS_MUSIC = new BossLoopMusic(soundEvent, postBossMusic, mob, volume, pitch);
                }
            } else {
                BOSS_MUSIC = null;
            }
            if (BOSS_MUSIC != null && !minecraft.getSoundManager().isActive(BOSS_MUSIC)) {
                Minecraft.getInstance().getSoundManager().play(BOSS_MUSIC);
            }
        }
    }

    @SubscribeEvent
    public static void renderGlove(RenderArmEvent event){
        if (event.isCanceled() || !ItemConfig.FirstPersonGloves.get()){
            return;
        }

        Optional<SlotResult> slotResult = CuriosApi.getCuriosInventory(event.getPlayer()).map(inv -> inv.findFirstCurio(itemStack -> itemStack.getItem() instanceof GloveItem))
                .orElse(Optional.empty());
        if (slotResult.isPresent()) {
            ItemStack itemStack = slotResult.get().stack();
            if (slotResult.get().slotContext().visible()) {
                WearRenderer renderer = WearRenderer.getRenderer(itemStack);
                if (renderer != null) {
                    renderer.renderFirstPersonArm(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPlayer(), event.getArm(), itemStack.hasFoil());
                }
            }
        }
    }

    @SubscribeEvent
    public static void renderArm(RenderArmEvent event){
        final AbstractClientPlayer player = event.getPlayer();
        if (!player.isSpectator() && LichdomHelper.isInLichMode(player)){
            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            final int i = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(false));
            final ResourceLocation texture = Goety.location("textures/entity/lich.png");
            LichModeModel<?> lichModeModel = new LichModeModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayer.LICH));
            if (event.getArm() == HumanoidArm.RIGHT) {
                lichModeModel.rightArm.render(poseStack, event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(texture)), event.getPackedLight(), i);
                event.setCanceled(true);
            } else if (event.getArm() == HumanoidArm.LEFT) {
                lichModeModel.leftArm.render(poseStack, event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(texture)), event.getPackedLight(), i);
                event.setCanceled(true);
            }
            poseStack.popPose();
        }
        if (event.getPlayer().hasEffect(GoetyEffects.SHADOW_WALK.get())){
            if (event.getPlayer().getMainHandItem().isEmpty() && event.getArm() == event.getPlayer().getMainArm()){
                event.setCanceled(true);
            } else if (event.getPlayer().getOffhandItem().isEmpty() && event.getArm() != event.getPlayer().getMainArm()){
                event.setCanceled(true);
            }
        }
        if (SEHelper.hasCamera(event.getPlayer())){
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event){
        final AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            if (SEHelper.hasCamera(player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRenderPre(RenderPlayerEvent.Pre event) {
        final Player player = event.getEntity();
        if (player.hasEffect(GoetyEffects.SHADOW_WALK.get())){
            event.setCanceled(true);
        }
        if (player.isInvisible() && CuriosFinder.hasIllusionRobe(player)){
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderLichHUD(final RenderGuiOverlayEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        final Player player = minecraft.player;

        if (LichdomHelper.isLich(player)){
            if (event.getOverlay().id() == VanillaGuiOverlay.FOOD_LEVEL.id()){
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void renderTesseractHUD(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type() && Minecraft.getInstance().screen instanceof TesseractRadialMenuScreen) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderArcaAmount(final RenderGuiOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        final Player player = minecraft.player;

        if (player != null && event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id())) {
            HitResult hitResult = minecraft.hitResult;
            Font fontRenderer = minecraft.font;
            PoseStack poseStack = event.getGuiGraphics().pose();
            if (minecraft.level != null) {
                if (hitResult instanceof BlockHitResult blockRayTraceResult) {
                    BlockEntity blockEntity = minecraft.level.getBlockEntity(blockRayTraceResult.getBlockPos());
                    int width = minecraft.getWindow().getGuiScaledWidth();
                    int height = minecraft.getWindow().getGuiScaledHeight();
                    if (blockEntity instanceof ArcaBlockEntity arcaTile) {
                        if ((player.isShiftKeyDown() || player.isCrouching())) {
                            if (arcaTile.getPlayer() == player && SEHelper.getSEActive(player)) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                int SoulEnergy = SEHelper.getSESouls(player);
                                int SoulEnergyTotal = MainConfig.MaxArcaSouls.get();
                                String s = Component.translatable("tooltip.goety.blockSoul").getString() + SoulEnergy + "/" + SoulEnergyTotal;
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            } else if (arcaTile.getPlayer() != null) {
                                poseStack.pushPose();
                                poseStack.translate((float)(width / 2), (float)(height - 60), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + arcaTile.getPlayer().getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    } else if (blockEntity instanceof IOwnedBlock ownedBlock && ownedBlock.getPlayer() != null && ownedBlock.screenView()){
                        Player owner = ownedBlock.getPlayer();
                        if (owner != null) {
                            if (blockEntity instanceof ITrainingBlock trainingBlock) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 58), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();

                                if (owner == player) {
                                    if (trainingBlock.reachedLimit()) {
                                        poseStack.pushPose();
                                        poseStack.translate((float) (width / 2), (float) (height - 116), 0.0F);
                                        RenderSystem.enableBlend();
                                        RenderSystem.defaultBlendFunc();
                                        String s0 = Component.translatable("info.goety.summon.limit").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().drawString(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFF);
                                        RenderSystem.disableBlend();
                                        poseStack.popPose();
                                    }
                                    poseStack.pushPose();
                                    poseStack.translate((float) (width / 2), (float) (height - 100), 0.0F);
                                    RenderSystem.enableBlend();
                                    RenderSystem.defaultBlendFunc();
                                    String mode = Component.translatable("tooltip.goety.blockGuard").getString();
                                    if (!trainingBlock.isGuarding()) {
                                        mode = Component.translatable("tooltip.goety.blockFollow").getString();
                                    }
                                    int length = fontRenderer.width(mode);
                                    event.getGuiGraphics().drawString(fontRenderer, mode, (-length / 2), -4, 0xFFFFFF);
                                    RenderSystem.disableBlend();
                                    poseStack.popPose();
                                    if (trainingBlock.isSensorSensitive()) {
                                        poseStack.pushPose();
                                        poseStack.translate((float) (width / 2), (float) (height - 90), 0.0F);
                                        RenderSystem.enableBlend();
                                        RenderSystem.defaultBlendFunc();
                                        String s0 = Component.translatable("tooltip.goety.blockSense").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().drawString(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFF);
                                        RenderSystem.disableBlend();
                                        poseStack.popPose();
                                    }
                                    if (trainingBlock.isGrounding()) {
                                        poseStack.pushPose();
                                        poseStack.translate((float) (width / 2), (float) (height - 46), 0.0F);
                                        RenderSystem.enableBlend();
                                        RenderSystem.defaultBlendFunc();
                                        String s0 = Component.translatable("tooltip.goety.blockGrounded").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().drawString(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFF);
                                        RenderSystem.disableBlend();
                                        poseStack.popPose();
                                    }

                                    poseStack.pushPose();
                                    poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                    RenderSystem.enableBlend();
                                    RenderSystem.defaultBlendFunc();
                                    String s1 = Component.translatable("tooltip.goety.blockTrain").getString() + trainingBlock.amountTrainLeft() + "/" + trainingBlock.maxTrainAmount() + " " + trainingBlock.getTrainMob().getDescription().getString();
                                    int l1 = fontRenderer.width(s1);
                                    event.getGuiGraphics().drawString(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFF);
                                    RenderSystem.disableBlend();
                                    poseStack.popPose();

                                    poseStack.pushPose();
                                    int train = 64;
                                    train *= ((double) trainingBlock.getTrainingTime() / trainingBlock.getMaxTrainTime());
                                    event.getGuiGraphics().blit(Goety.location("textures/gui/train_bar.png"), ((width - 64) / 2), (height - 86), 0, 0, 64, 16, 64, 32);
                                    event.getGuiGraphics().blit(Goety.location("textures/gui/train_bar.png"), ((width - 64) / 2), (height - 86), 0, 16, train, 16, 64, 32);
                                    poseStack.popPose();
                                }
                            } else if (blockEntity instanceof IBarrack barrack) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 58), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();

                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s1 = Component.translatable("tooltip.goety.blockTrainType").getString() + Component.translatable(barrack.getCurrentMob()).getString();
                                int l1 = fontRenderer.width(s1);
                                event.getGuiGraphics().drawString(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();

                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 78), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s2 = Component.translatable("tooltip.goety.brew.capacity").getString() + barrack.getCurrentAmount() + "/" + barrack.trainLimit();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().drawString(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            } else if (blockEntity instanceof OminousIdolBlockEntity idol) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 58), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();

                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s2 = Component.translatable("tooltip.goety.idol.count").getString() + idol.getClientCount() + "/" + MainConfig.OminousIdolLimit.get();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().drawString(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            } else if (blockEntity instanceof OminousDecreeBlockEntity decree) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 58), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();

                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s2 = Component.translatable("tooltip.goety.decree.mode").getString() + Component.translatable("tooltip.goety.decree." + decree.getMode().getName().toLowerCase(Locale.ROOT)).getString();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().drawString(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 78), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s1 = Component.translatable("tooltip.goety.blockRange", decree.getRange()).getString();
                                int l1 = fontRenderer.width(s1);
                                event.getGuiGraphics().drawString(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                                if (decree.getEntityType() != null) {
                                    poseStack.pushPose();
                                    poseStack.translate((float) (width / 2), (float) (height - 88), 0.0F);
                                    RenderSystem.enableBlend();
                                    RenderSystem.defaultBlendFunc();
                                    String s3 = Component.translatable("tooltip.goety.decree.type").getString() + Component.translatable(decree.getEntityType().getDescriptionId()).getString();
                                    int l3 = fontRenderer.width(s3);
                                    event.getGuiGraphics().drawString(fontRenderer, s3, (-l3 / 2), -4, 0xFFFFFF);
                                    RenderSystem.disableBlend();
                                    poseStack.popPose();
                                }
                            } else if ((player.isShiftKeyDown() || player.isCrouching()) && ownedBlock.getPlayer() != null) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    } else if (blockEntity instanceof CursedCageBlockEntity cageBlockEntity){
                        if (player.isShiftKeyDown() || player.isCrouching() && !cageBlockEntity.getItem().isEmpty()){
                            poseStack.pushPose();
                            poseStack.translate((float)(width / 2), (float)(height - 68), 0.0F);
                            RenderSystem.enableBlend();
                            RenderSystem.defaultBlendFunc();
                            String s = Component.translatable("tooltip.goety.blockSoul").getString() + cageBlockEntity.getSouls();
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                            RenderSystem.disableBlend();
                            poseStack.popPose();
                        }
                    } else if (blockEntity instanceof BrewCauldronBlockEntity cauldronBlock){
                        if (player.isShiftKeyDown() || player.isCrouching()){
                            if (cauldronBlock.mode == BrewCauldronBlockEntity.Mode.BREWING){
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 60), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s1 = Component.translatable("tooltip.goety.brew.capacity").getString() + cauldronBlock.getCapacityUsed() + "/" + cauldronBlock.getCapacity();
                                int l2 = fontRenderer.width(s1);
                                event.getGuiGraphics().drawString(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            } else if (cauldronBlock.mode == BrewCauldronBlockEntity.Mode.CRAFTING || cauldronBlock.mode == BrewCauldronBlockEntity.Mode.CRAFTED) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 60), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s1 = Component.translatable("tooltip.goety.crafting").getString() + Component.translatable(cauldronBlock.getCraftedItem().getDescriptionId()).getString();
                                int l2 = fontRenderer.width(s1);
                                event.getGuiGraphics().drawString(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                            poseStack.pushPose();
                            poseStack.translate((float)(width / 2), (float)(height - 68), 0.0F);
                            RenderSystem.enableBlend();
                            RenderSystem.defaultBlendFunc();
                            String s = Component.translatable("tooltip.goety.blockSoulCost").getString() + (cauldronBlock.getBrewCost() - cauldronBlock.soulTime);
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                            RenderSystem.disableBlend();
                            poseStack.popPose();
                        }
                    } else if (blockEntity instanceof IWaystoneBlock waystoneBlock) {
                        GlobalPos globalPos = waystoneBlock.getPosition();
                        if ((player.isShiftKeyDown() || player.isCrouching()) && globalPos != null) {
                            poseStack.pushPose();
                            poseStack.translate((float) (width / 2), (float) (height - 60), 0.0F);
                            RenderSystem.enableBlend();
                            RenderSystem.defaultBlendFunc();
                            BlockPos blockPos = globalPos.pos();
                            String s1 = Component.translatable("tooltip.goety.arcaCoords", blockPos.getX(), blockPos.getY(), blockPos.getZ()).getString();
                            int l2 = fontRenderer.width(s1);
                            event.getGuiGraphics().drawString(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFF);
                            RenderSystem.disableBlend();
                            poseStack.popPose();
                            poseStack.pushPose();
                            poseStack.translate((float) (width / 2), (float) (height - 68), 0.0F);
                            RenderSystem.enableBlend();
                            RenderSystem.defaultBlendFunc();
                            String s = Component.translatable("tooltip.goety.arcaDimension", globalPos.dimension().location().toString()).getString();
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                            RenderSystem.disableBlend();
                            poseStack.popPose();
                            if (waystoneBlock.getSoulCost() > 0) {
                                poseStack.pushPose();
                                poseStack.translate((float) (width / 2), (float) (height - 76), 0.0F);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                String s0 = Component.translatable("tooltip.goety.blockSoulCost").getString() + waystoneBlock.getSoulCost();
                                int l0 = fontRenderer.width(s0);
                                event.getGuiGraphics().drawString(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFF);
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    } else if (blockEntity instanceof SculpturedStatueBlockEntity statueBlock) {
                        poseStack.pushPose();
                        poseStack.translate((float)(width / 2), (float)(height - 68), 0.0F);
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                        String s = statueBlock.getBlockState().getBlock().getName().getString();
                        int l = fontRenderer.width(s);
                        event.getGuiGraphics().drawString(fontRenderer, s, (-l / 2), -4, 0xFFFFFF);
                        RenderSystem.disableBlend();
                        poseStack.popPose();
                    }
                }
            }
        }
    }

    public static ColorUtil CUBE_COLOR = new ColorUtil(ChatFormatting.GOLD);
    public static ColorUtil CUBE_COLOR_2 = new ColorUtil(ChatFormatting.LIGHT_PURPLE);

    @SubscribeEvent
    public static void RenderWorldLast(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (level != null) {
            List<AbstractClientPlayer> players = level.players();
            if (player != null) {
                Level world = player.level;
                Map<BlockPos, ColorUtil> renderCubes = new HashMap<>();
                if (player.isHolding(itemStack -> itemStack.getItem() instanceof IShowOutlines)) {
                    for (InteractionHand hand : InteractionHand.values()) {
                        ItemStack stack = player.getItemInHand(hand);
                        if (stack.getItem() instanceof WaystoneItem) {
                            if (stack.getTag() != null) {
                                GlobalPos loc = WaystoneItem.getPosition(stack);
                                if (loc != null) {
                                    if (loc.dimension() == world.dimension()) {
                                        renderCubes.put(loc.pos(), CUBE_COLOR);
                                    }
                                }
                            }
                        }
                        if (stack.getItem() instanceof IPosHolder) {
                            if (stack.getTag() != null) {
                                GlobalPos loc = IPosHolder.getPosition(stack);
                                if (loc != null) {
                                    if (loc.dimension() == world.dimension()) {
                                        renderCubes.put(loc.pos(), CUBE_COLOR);
                                    }
                                }
                            }
                        }
                        if (stack.getItem() instanceof PatrolPlan) {
                            if (stack.getTag() != null) {
                                if (!PatrolPlan.getList(stack).isEmpty()) {
                                    for (GlobalPos pos : PatrolPlan.getList(stack)) {
                                        if (pos.dimension() == world.dimension()) {
                                            renderCubes.put(pos.pos(), CUBE_COLOR);
                                        }
                                    }
                                }
                            }
                        }
                        if (stack.getItem() instanceof ExcavationPlan) {
                            if (stack.getTag() != null) {
                                GlobalPos loc = ExcavationPlan.getPosition(stack);
                                if (loc != null) {
                                    if (loc.dimension() == world.dimension()) {
                                        List<BlockPos> list = new ArrayList<>();
                                        if (ExcavationPlan.getAreaRadius(stack.getTag()) > 0) {
                                            ExcavationPlan.ExcavationMode mode = ExcavationPlan.getMode(stack.getTag());
                                            int area = ExcavationPlan.sanitizeArea(ExcavationPlan.getAreaRadius(stack.getTag()), mode);
                                            int radius = area / 2;
                                            if (mode == ExcavationPlan.ExcavationMode.TUNNEL) {
                                                Direction direction = ExcavationPlan.getDirection(stack.getTag());
                                                if (direction == null || !direction.getAxis().isHorizontal()) {
                                                    direction = Direction.NORTH;
                                                }
                                                Direction side = direction.getClockWise();
                                                int height = Math.max(2, area);
                                                for (int i = -radius; i <= radius; ++i) {
                                                    for (int j = 0; j < height; ++j) {
                                                        list.add(loc.pos().relative(side, i).above(j));
                                                    }
                                                }
                                            } else {
                                                for (int i = -radius; i <= radius; ++i) {
                                                    for (int j = -radius; j <= radius; ++j) {
                                                        list.add(loc.pos().offset(i, 0, j));
                                                    }
                                                }
                                            }
                                        }
                                        if (!list.isEmpty()) {
                                            for (BlockPos blockPos : list) {
                                                if (BlockFinder.samePos(loc.pos(), blockPos)) {
                                                    renderCubes.put(blockPos, CUBE_COLOR);
                                                } else {
                                                    renderCubes.put(blockPos, CUBE_COLOR_2);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (!renderCubes.keySet().isEmpty()) {
                    PoseStack matrix = event.getPoseStack();
                    Vec3 view = minecraft.gameRenderer.getMainCamera().getPosition();
                    RenderBlockUtils.renderColourCubes(matrix, view, renderCubes, 1.0F, 1.0F);
                }
                for (Player player1 : players) {
                    if (player1.distanceToSqr(player) > 500.0F) {
                        continue;
                    }

                    if (player1.isUsingItem()) {
                        if (WandUtil.getSpell(player1) instanceof BurrowingSpell) {
                            BurrowingLaserRenderer.renderLaser(event, player1, minecraft.getFrameTime());
                        } else if (WandUtil.getSpell(player1) instanceof PrismaBeamSpell) {
                            PrismaBeamRenderer.renderLaser(event, player1, minecraft.getFrameTime());
                        } else if (WandUtil.getSpell(player1) instanceof WaterJetSpell) {
                            WaterJetRenderer.renderWaterJet(event, player1, minecraft.getFrameTime());
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void RenderRipple(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS && !RippleRenderer.QUEUE.isEmpty()) {
            Vec3 cam = event.getCamera().getPosition();
            float partialTicks = event.getPartialTick();
            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();

            for (RippleRenderer.Pass pass : RippleRenderer.Pass.values()) {
                RenderType type = switch (pass) {
                    case TRANSLUCENT -> ModRenderType.RIPPLE_TRANSLUCENT;
                    case ADDITIVE -> ModRenderType.RIPPLE_ADDITIVE;
                    case ELECTRIC -> ModRenderType.RIPPLE_ELECTRIC;
                };
                VertexConsumer consumer = buffers.getBuffer(type);
                for (Ripple ripple : RippleRenderer.QUEUE) {
                    if (!ripple.isRemoved()) {
                        RippleRenderer.drawRipple(ripple, partialTicks, poseStack, consumer, cam, pass);
                    }
                }
                buffers.endBatch(type);
            }
            RippleRenderer.QUEUE.clear();
        }
    }

    @SubscribeEvent
    public static void RenderFire(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE) {
            if (event.getPlayer().hasEffect(GoetyEffects.SOUL_BURN.get())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void RenderHealthBarPre(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id() != VanillaGuiOverlay.PLAYER_HEALTH.id()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null){
            return;
        }

        if (minecraft.gui instanceof ForgeGui gui) {
            if (!minecraft.options.hideGui && gui.shouldDrawSurvivalElements()
                    && (player.hasEffect(GoetyEffects.SPASMS.get())
                    || player.hasEffect(GoetyEffects.CURSED.get())
                    || player.hasEffect(GoetyEffects.ACID_VENOM.get())
                    || player.hasEffect(GoetyEffects.NECROSIS.get()))) {
                setHearts(event);
            }
        }

    }

    private static final ResourceLocation CUSTOM_HEARTS = Goety.location("textures/gui/custom_hearts.png");

    private static int lastHealth;
    private static int displayHealth;
    private static long lastHealthTime;
    private static long healthBlinkTime;

    private static void setHearts(RenderGuiOverlayEvent.Pre event) {
        Player player = Minecraft.getInstance().player;
        Minecraft mc = Minecraft.getInstance();
        if (player == null){
            return;
        }
        ForgeGui gui = (ForgeGui)mc.gui;
        GuiGraphics stack = event.getGuiGraphics();
        gui.setupOverlayRenderState(true, false);
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        event.setCanceled(true);
        RenderSystem.setShaderTexture(0, CUSTOM_HEARTS);
        RenderSystem.enableBlend();
        int health = Mth.ceil(player.getHealth());
        int tickCount = gui.getGuiTicks();
        boolean highlight = healthBlinkTime > (long)tickCount && (healthBlinkTime - (long)tickCount) / 3L % 2L == 1L;
        if (health < lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = (long)(tickCount + 20);
        } else if (health > lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = (long)(tickCount + 10);
        }

        if (Util.getMillis() - lastHealthTime > 1000L) {
            lastHealth = health;
            displayHealth = health;
            lastHealthTime = Util.getMillis();
        }

        lastHealth = health;
        int healthLast = displayHealth;
        float healthMax = (float) player.getAttributeValue(Attributes.MAX_HEALTH);
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        int healthRows = Mth.ceil((healthMax + (float)absorption) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (healthRows - 2), 3);
        Random random = new Random();
        random.setSeed((long)tickCount * 312871L);
        int left = width / 2 - 91;
        int top = height - gui.leftHeight;
        gui.leftHeight += healthRows * rowHeight;
        if (rowHeight != 10) {
            gui.leftHeight += 10 - rowHeight;
        }

        int regen = -1;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            regen = tickCount % Mth.ceil(healthMax + 5.0F);
        }

        int TOP = player.level().getLevelData().isHardcore() ? 9 : 0;
        if (highlight){
            TOP = player.level().getLevelData().isHardcore() ? 27 : 18;
        }
        int BACKGROUND = highlight ? 25 : 16;
        int heartX = 0;
        if (player.hasEffect(GoetyEffects.CURSED.get())){
            heartX = 52;
        } else if (player.hasEffect(GoetyEffects.ACID_VENOM.get())){
            heartX = 70;
        } else if (player.hasEffect(GoetyEffects.SPASMS.get())){
            heartX = 34;
        } else if (player.hasEffect(GoetyEffects.NECROSIS.get())){
            heartX = 88;
        }
        float absorptionRemaining = (float)absorption;

        for(int i = Mth.ceil((healthMax + (float)absorption) / 2.0F) - 1; i >= 0; --i) {
            int row = Mth.ceil((float)(i + 1) / 10.0F) - 1;
            int x = left + i % 10 * 8;
            int y = top - row * rowHeight;
            if (health <= 4) {
                y += random.nextInt(2);
            }

            if (i == regen) {
                y -= 2;
            }

            stack.blit(CUSTOM_HEARTS, x, y, BACKGROUND, 0, 9, 9);
            if (highlight) {
                if (i * 2 + 1 < healthLast) {
                    stack.blit(CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9);
                } else if (i * 2 + 1 == healthLast) {
                    stack.blit(CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9);
                }
            }

            if (absorptionRemaining > 0.0F) {
                if (absorptionRemaining == (float)absorption && (float)absorption % 2.0F == 1.0F) {
                    stack.blit(CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9);
                    --absorptionRemaining;
                } else {
                    stack.blit(CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9);
                    absorptionRemaining -= 2.0F;
                }
            } else if (i * 2 + 1 < health) {
                stack.blit(CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9);
            } else if (i * 2 + 1 == health) {
                stack.blit(CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9);
            }
        }

        RenderSystem.disableBlend();
        RenderSystem.setShaderTexture(0, CUSTOM_HEARTS);
    }

    private static final Map<String, Optional<ResourceLocation>> ICON_CACHE = new HashMap<>();

    @SubscribeEvent
    public static void renderNotice(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof INotice notice) {
            String id = notice.getNotice();
            if (id != null && !id.isEmpty() && Minecraft.renderNames()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player != null && !entity.isInvisibleTo(minecraft.player)) {
                    ResourceLocation texture = getIcon(id);
                    if (texture != null) {
                        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
                        if (dispatcher.distanceToSqr(entity) <= 4096.0D) {
                            PoseStack poseStack = event.getPoseStack();
                            poseStack.pushPose();
                            poseStack.translate(0.0D, entity.getBbHeight() + 0.8D, 0.0D);
                            poseStack.mulPose(dispatcher.cameraOrientation());
                            poseStack.scale(-0.025F, -0.025F, 0.025F);

                            Matrix4f pose = poseStack.last().pose();
                            VertexConsumer consumer = event.getMultiBufferSource().getBuffer(ModRenderType.entityIcon(texture));
                            consumer.vertex(pose, -5, 0, 0).uv(0, 0).endVertex();
                            consumer.vertex(pose, -5, 10, 0).uv(0, 1).endVertex();
                            consumer.vertex(pose, 5, 10, 0).uv(1, 1).endVertex();
                            consumer.vertex(pose, 5, 0, 0).uv(1, 0).endVertex();

                            poseStack.popPose();
                        }
                    }
                }
            }
        }
    }

    private static ResourceLocation getIcon(String id) {
        return ICON_CACHE.computeIfAbsent(id, key -> {
            ResourceLocation parsed = ResourceLocation.tryParse(key.indexOf(':') >= 0 ? key : Goety.MOD_ID + ":" + key);
            if (parsed == null) {
                Goety.LOGGER.warn("Invalid notice icon id: {}", key);
                return Optional.empty();
            }
            return Optional.of(new ResourceLocation(parsed.getNamespace(), "textures/gui/icons/" + parsed.getPath() + ".png"));
        }).orElse(null);
    }


    private static boolean prevJumpBindState = false;

    @SubscribeEvent
    public static void TickEvents(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START){
            CustomItemsRenderer.incrementTick();
        } else {
            Minecraft minecraft = Minecraft.getInstance();

            if (!minecraft.isPaused()) {
                SoulChangePopup.tick();
            }

            if (minecraft.player != null){
                Player player = minecraft.player;
                Wight wight = Wight.findWight(player);
                if (wight != null) {
                    if (MobUtil.isPlayerLookingTowards(player, minecraft.options.fov().get().floatValue(), wight) && MobUtil.hasVisualLineOfSight(player, wight)){
                        wight.lookTime += 1;

                        if (wight.lookTime >= MathHelper.secondsToTicks(3)){
                            if (wight.lookTime % 20 == 0 && wight.getRandom().nextInt(8) == 0) {
                                wight.lookTime = 0;
                                ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CTargetPlayerPacket(wight));
                            }
                        }
                    } else {
                        if (wight.lookTime > 0){
                            wight.lookTime -= 1;
                        }
                    }
                }
                if (minecraft.options.keyJump.isDown() && !prevJumpBindState && !player.isInWater() && SEHelper.getTicksInAir(player) > 2 && !player.isCreative() && !player.isSpectator() && !player.isPassenger()) {
                    ModNetwork.sendToServer(new CMultiJumpPacket());
                    SEHelper.doubleJump(player);
                }
                prevJumpBindState = minecraft.options.keyJump.isDown();
            }
        }
    }

    /**
     * From here, code is stolen from @Tfarcenim LockOnHandler codes: <a href="https://github.com/Tfarcenim/LockOn/blob/1.20.1/src/main/java/tfar/lockon/LockOnHandler.java">...</a>
     * */
    public static boolean lockedOn;
    public static Entity target;
    public static List<LivingEntity> targetList = new ArrayList<>();

    @SubscribeEvent
    public static void TargetMonocleEvents(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.START) {
            boolean leave = false;
            if (minecraft.player != null){
                if (CuriosFinder.hasCurio(minecraft.player, ModItems.TARGETING_MONOCLE.get())) {
                    ItemStack itemStack = CuriosFinder.findCurio(minecraft.player, ModItems.TARGETING_MONOCLE.get());
                    if (TargetingMonocleItem.isActive(itemStack)) {
                        if (!lockedOn) {
                            attemptEnterLockOn(Minecraft.getInstance().player);
                        }
                        if (!minecraft.player.isCrouching()) {
                            if (ModKeybindings.useCurios() != null) {
                                while (ModKeybindings.useCurios().consumeClick()) {
                                    tabToNextEnemy(Minecraft.getInstance().player);
                                }
                            }
                        }
                    } else {
                        leave = lockedOn;
                    }
                } else {
                    leave = lockedOn;
                }
            } else {
                leave = lockedOn;
            }
            if (leave) {
                leaveLockOn();
            }
            tickLockedOn();
        }
    }

    public static boolean handleKeyPress(Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (player != null && !minecraft.isPaused()) {
            if (target != null) {
                Vec3 targetPos = target.position().add(0, target.getBbHeight() / 2.0D, 0);
                Vec3 targetVec = targetPos.subtract(player.position().add(0, player.getEyeHeight(), 0)).normalize();
                double targetAngleX = Mth.wrapDegrees(Math.atan2(-targetVec.x, targetVec.z) * 180 / Math.PI);
                double targetAngleY = Math.atan2(targetVec.y , targetVec.horizontalDistance()) * 180 / Math.PI;
                double xRot = Mth.wrapDegrees(player.getXRot());
                double yRot = Mth.wrapDegrees(player.getYRot());
                double toTurnX = Mth.wrapDegrees(yRot - targetAngleX);
                double toTurnY = Mth.wrapDegrees(xRot + targetAngleY);

                player.turn(-toTurnX,-toTurnY);
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void logOff(ClientPlayerNetworkEvent.LoggingOut event) {
        leaveLockOn();
        SoulChangePopup.clear();
        stopBossMusic();
    }

    @SubscribeEvent
    public static void networkClone(ClientPlayerNetworkEvent.Clone event) {
        SoulChangePopup.clear();
        stopBossMusic();
    }

    @SubscribeEvent
    public static void onDying(LivingDeathEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            if (event.getEntity() == minecraft.player) {
                leaveLockOn();
            }
        }
    }

    private static void attemptEnterLockOn(Player player) {
        tabToNextEnemy(player);
        if (target != null) {
            lockedOn = true;
        }
    }

    private static void tickLockedOn() {
        targetList.removeIf(livingEntity -> !livingEntity.isAlive());
        if (target != null) {
            if (!target.isAlive()) {
                target = null;
                lockedOn = false;
            }
        }
    }

    private static final Predicate<LivingEntity> ENTITY_PREDICATE = entity -> entity.isAlive() && entity.attackable() && !isFriendly(entity);

    private static boolean isFriendly(LivingEntity entity) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            return MobUtil.areAllies(player, entity);
        }

        return false;
    }

    private static int cycle = -1;

    public static Entity findNearby(Player player) {
        int range = 16;
        final TargetingConditions selector = TargetingConditions.forCombat().range(range).selector(ENTITY_PREDICATE);
        List<LivingEntity> entities = player.level().getNearbyEntities(LivingEntity.class, selector, player, player.getBoundingBox().inflate(range)).stream().filter(player::hasLineOfSight).toList();
        if (lockedOn) {
            cycle++;
            for (LivingEntity entity : entities) {
                if (!targetList.contains(entity)) {
                    targetList.add(entity);
                    return entity;
                }
            }

            if (cycle >= targetList.size()) {
                cycle = 0;
            }
            return targetList.get(cycle);
        } else {
            if (!entities.isEmpty()) {
                LivingEntity first = entities.get(0);
                targetList.add(first);
                return entities.get(0);
            } else {
                return null;
            }
        }
    }

    private static void tabToNextEnemy(Player player) {
        if (target != findNearby(player)) {
            player.playSound(ModSounds.TOCK.get(), 1.0F, 1.0F);
        }
        target = findNearby(player);
    }

    private static void leaveLockOn() {
        target = null;
        lockedOn = false;
        targetList.clear();
    }
    /**
     * To Here
     * */

    @SubscribeEvent
    public static void FogEvents(ViewportEvent.RenderFog event){
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            Player player = minecraft.player;
            Wight wight = Wight.findWight(player, EntitySelector.ENTITY_STILL_ALIVE::test);
            if (wight != null) {
                final float f = minecraft.gameRenderer.getRenderDistance();
                event.setNearPlaneDistance(f * 0.05F);
                event.setFarPlaneDistance(Math.min(f, 192.0F) * 0.5F);
                event.setCanceled(true);
            }
        }
    }

    /**
     * From here, code is modified and based of @gigaherz ClientEvents codes: <a href="https://github.com/gigaherz/ToolBelt/blob/master/src/main/java/dev/gigaherz/toolbelt/client/ClientEvents.java">...</a>
     * */
    public static void wipeOpen() {
        if (ModKeybindings.wandCircle() != null) {
            while (ModKeybindings.wandCircle().consumeClick()) {
            }
        }
        if (ModKeybindings.brewCircle() != null) {
            while (ModKeybindings.brewCircle().consumeClick()) {
            }
        }
    }

    private static boolean toolMenuKeyWasDown = false;

    @SubscribeEvent
    public static void handleKeys(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.screen == null && ModKeybindings.wandCircle() != null && ModKeybindings.brewCircle() != null) {
            boolean toolMenuKeyIsDown = ModKeybindings.wandCircle().isDown() || ModKeybindings.brewCircle().isDown();
            boolean wandCircle = ModKeybindings.wandCircle().isDown();
            boolean brewCircle = ModKeybindings.brewCircle().isDown();
            if (toolMenuKeyIsDown && !toolMenuKeyWasDown) {
                if (wandCircle) {
                    while (ModKeybindings.wandCircle().consumeClick()) {
                        if (minecraft.screen == null && minecraft.player != null) {
                            if (TesseractRadialMenuScreen.canOpen(minecraft.player)) {
                                minecraft.setScreen(new TesseractRadialMenuScreen());
                            } else {
                                ItemStack inHand = WandUtil.findWand(minecraft.player);
                                if (!inHand.isEmpty() && ((TotemFinder.canOpenWandCircle(minecraft.player)))) {
                                    minecraft.setScreen(new FocusRadialMenuScreen());
                                }
                            }
                        }
                    }
                } else if (brewCircle){
                    while (ModKeybindings.brewCircle().consumeClick()) {
                        if (minecraft.screen == null && minecraft.player != null) {
                            if (CuriosFinder.hasBrewInBag(minecraft.player)) {
                                minecraft.setScreen(new BrewRadialMenuScreen());
                            }
                        }
                    }
                }
            }
            toolMenuKeyWasDown = toolMenuKeyIsDown;
        } else {
            toolMenuKeyWasDown = true;
        }
    }


    public static boolean isKeyDown0(KeyMapping keybind) {
        if (keybind.isUnbound()) {
            return false;
        }

        return switch (keybind.getKey().getType()) {
            case KEYSYM -> InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), keybind.getKey().getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), keybind.getKey().getValue()) == GLFW.GLFW_PRESS;
            default -> false;
        };
    }

    public static boolean isKeyDown(KeyMapping keybind) {
        if (keybind.isUnbound()) {
            return false;
        }

        return isKeyDown0(keybind) && keybind.getKeyConflictContext().isActive() && keybind.getKeyModifier().isActive(keybind.getKeyConflictContext());
    }

    @SubscribeEvent
    public static void updateInputEvent(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        Input input = event.getInput();
        if (player instanceof LocalPlayer localPlayer) {
            if (MainConfig.WheelGuiMovement.get()) {
                if (Minecraft.getInstance().screen instanceof FocusRadialMenuScreen || Minecraft.getInstance().screen instanceof BrewRadialMenuScreen || Minecraft.getInstance().screen instanceof TesseractRadialMenuScreen) {
                    Options settings = Minecraft.getInstance().options;
                    input.up = isKeyDown0(settings.keyUp);
                    input.down = isKeyDown0(settings.keyDown);
                    input.left = isKeyDown0(settings.keyLeft);
                    input.right = isKeyDown0(settings.keyRight);

                    input.forwardImpulse = input.up == input.down ? 0.0F : (input.up ? 1.0F : -1.0F);
                    input.leftImpulse = input.left == input.right ? 0.0F : (input.left ? 1.0F : -1.0F);
                    input.jumping = isKeyDown0(settings.keyJump);
                    input.shiftKeyDown = isKeyDown0(settings.keyShift);
                    if (localPlayer.isMovingSlowly()) {
                        input.leftImpulse = (float) ((double) input.leftImpulse * 0.3D);
                        input.forwardImpulse = (float) ((double) input.forwardImpulse * 0.3D);
                    }
                }
            }
            if (SpellConfig.FullStopCast.get()) {
                if (localPlayer.isUsingItem() && !localPlayer.isPassenger()) {
                    if (MobUtil.isSpellCasting(localPlayer)) {
                        input.leftImpulse = 0.0F;
                        input.forwardImpulse = 0.0F;
                        input.jumping = false;
                    }
                }
            }
        }
    }
    /**
     * To Here
     * */

    @SubscribeEvent
    public static void KeyInputs(InputEvent.Key event) {
        Minecraft MINECRAFT = Minecraft.getInstance();

        if (MainConfig.WheelGuiMovement.get()) {
            if (MINECRAFT.screen instanceof FocusRadialMenuScreen || MINECRAFT.screen instanceof BrewRadialMenuScreen || MINECRAFT.screen instanceof TesseractRadialMenuScreen) {
                InputConstants.Key inputconstants$key = InputConstants.getKey(event.getKey(), event.getScanCode());
                if (event.getAction() == 0) {
                    KeyMapping.set(inputconstants$key, false);
                    if (event.getKey() == 292) {
                        MINECRAFT.options.renderDebug = !MINECRAFT.options.renderDebug;
                        MINECRAFT.options.renderDebugCharts = MINECRAFT.options.renderDebug && Screen.hasShiftDown();
                        MINECRAFT.options.renderFpsChart = MINECRAFT.options.renderDebug && Screen.hasAltDown();
                    }
                } else {
                    if (event.getKey() == 293 && MINECRAFT.gameRenderer != null) {
                        MINECRAFT.gameRenderer.togglePostEffect();
                    }

                    boolean flag3 = InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 292);
                    if (event.getKey() == 256) {
                        boolean flag2 = InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 292);
                        MINECRAFT.pauseGame(flag2);
                    }

                    if (event.getKey() == 290) {
                        MINECRAFT.options.hideGui = !MINECRAFT.options.hideGui;
                    }

                    if (flag3) {
                        KeyMapping.set(inputconstants$key, false);
                    } else {
                        KeyMapping.set(inputconstants$key, true);
                        KeyMapping.click(inputconstants$key);
                    }

                    if (MINECRAFT.options.renderDebugCharts && event.getKey() >= 48 && event.getKey() <= 57) {
                        MINECRAFT.debugFpsMeterKeyPress(event.getKey() - 48);
                    }
                }
            }
        }
        if (ModKeybindings.focusBag() != null && ModKeybindings.focusBag().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CBagKeyPacket());
        }
        if (ModKeybindings.witchRobes() != null && ModKeybindings.witchRobes().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CWitchRobePacket());
        }
        if (ModKeybindings.ceaseFire() != null && ModKeybindings.ceaseFire().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CStopAttackPacket());
        }
        if (ModKeybindings.lichMagnet() != null && ModKeybindings.lichMagnet().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CMagnetPacket());
        }
        if (ModKeybindings.lichNightVision() != null && ModKeybindings.lichNightVision().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CSetLichNightVisionMode());
            if (MINECRAFT.player != null && MainConfig.LichNightVision.get()){
                if (LichdomHelper.isLich(MINECRAFT.player)){
                    MINECRAFT.player.playSound(SoundEvents.END_PORTAL_FRAME_FILL);
                }
            }
        }
        if (ModKeybindings.extractPotion() != null && ModKeybindings.extractPotion().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CExtractPotionKeyPacket());
        }
        if (ModKeybindings.brewBag() != null && ModKeybindings.brewBag().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CBrewBagKeyPacket());
        }
        if (ModKeybindings.ravagerRoar() != null && ModKeybindings.ravagerRoar().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CRavagerRoarPacket());
        }
        if (ModKeybindings.autonomous() != null && ModKeybindings.autonomous().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CAutoRideablePacket());
        }
        if (ModKeybindings.lichForm() != null && ModKeybindings.lichForm().isDown() && MINECRAFT.isWindowActive()){
            if (MINECRAFT.player != null){
                if (LichdomHelper.isLich(MINECRAFT.player)){
                    LichdomHelper.setLichMode(MINECRAFT.player, !LichdomHelper.isInLichMode(MINECRAFT.player));
                    if (!LichdomHelper.isInLichMode(MINECRAFT.player)) {
                        MINECRAFT.player.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED);
                    } else {
                        if (MINECRAFT.level != null) {
                            for (int i = 0; i < 5; ++i) {
                                double d0 = MINECRAFT.level.random.nextGaussian() * 0.02D;
                                double d1 = MINECRAFT.level.random.nextGaussian() * 0.02D;
                                double d2 = MINECRAFT.level.random.nextGaussian() * 0.02D;
                                MINECRAFT.level.addParticle(ParticleTypes.SCULK_SOUL, MINECRAFT.player.getRandomX(1.0D), MINECRAFT.player.getRandomY() + 1.0D, MINECRAFT.player.getRandomZ(1.0D), d0, d1, d2);
                            }
                        }
                        MINECRAFT.player.playSound(ModSounds.SOUL_EXPLODE.get(), 1.0F, 0.75F);
                    }
                    ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CSetLichMode());
                }
            }
        }
        if (ModKeybindings.lichLaugh() != null && ModKeybindings.lichLaugh().isDown() && MINECRAFT.isWindowActive()){
            if (MINECRAFT.player != null) {
                if (LichdomHelper.isLich(MINECRAFT.player)) {
                    if (LichdomHelper.isInLichMode(MINECRAFT.player)){
                        MINECRAFT.player.level.playLocalSound(MINECRAFT.player.getX(), MINECRAFT.player.getY(), MINECRAFT.player.getZ(), ModSounds.LICH_LAUGH.get(), MINECRAFT.player.getSoundSource(), 2.0F, MINECRAFT.player.getVoicePitch(), false);
                    }
                }
            }
        }
        if (ModKeybindings.useCurios() != null && ModKeybindings.useCurios().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CActivateCurioKeyPacket());
        }
        if (ModKeybindings.dismissTempServants() != null && ModKeybindings.dismissTempServants().isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CDismissServantsPacket());
        }
    }

    //Domestication Innovation work-a-round
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void InteractionKeyEvent(InputEvent.InteractionKeyMappingTriggered event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            if (event.isAttack()
                    && Minecraft.getInstance().hitResult instanceof EntityHitResult result
                    && result.getEntity() instanceof IOwned owned
                    && owned.getTrueOwner() == player) {
                MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
                ClientPacketListener listener = Minecraft.getInstance().getConnection();
                if (gameMode != null && listener != null) {
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem().onLeftClickEntity(stack, player, result.getEntity())) {
                        listener.send(ServerboundInteractPacket.createAttackPacket(result.getEntity(), player.isShiftKeyDown()));
                        if (gameMode.getPlayerMode() != GameType.SPECTATOR) {
                            player.attack(result.getEntity());
                        }
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends LivingEntity> void followBodyRotations(final T livingEntity, final HumanoidModel<T> model) {
        EntityRenderer<? super T> render = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(livingEntity);
        if (render instanceof LivingEntityRenderer) {
            LivingEntityRenderer<T, EntityModel<T>> livingRenderer = (LivingEntityRenderer<T, EntityModel<T>>) render;
            EntityModel<T> entityModel = livingRenderer.getModel();
            if (entityModel instanceof HumanoidModel<T> humanoidModel) {
                humanoidModel.copyPropertiesTo(model);
            }
        }
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        CrusherServant.invalidateRecipeCache();
        CauldronSusStewRecipe.invalidateFlowerCache();
    }

    //Stole and edited the code from @TeamLapen:https://github.com/TeamLapen/Vampirism/blob/version/1.20/1.20.1/latest/src/main/java/de/teamlapen/vampirism/client/gui/ScreenEventHandler.java
    //Changed it cause the .get(1) caused a IndexOutOfBoundsException lol.
    @SubscribeEvent
    public static void InitScreenEvent(ScreenEvent.Init event) {
        if (event.getScreen() instanceof InBedChatScreen) {
            Player player = event.getScreen().getMinecraft().player;
            if (player != null && player.isSleeping()) {
                boolean sarcophagus = player.getSleepingPos()
                        .map(pos -> player.level.getBlockState(pos).getBlock())
                        .filter(block -> block instanceof SarcophagusBlock)
                        .isPresent();
                if (sarcophagus) {
                    for (GuiEventListener eventListener : event.getScreen().children()) {
                        if (eventListener instanceof AbstractWidget widget) {
                            if (widget.getMessage().getContents() instanceof TranslatableContents contents && contents.getKey().equals("multiplayer.stopSleeping")) {
                                widget.setMessage(Component.translatable("info.goety.sarcophagus.stop_sleeping"));
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
}
