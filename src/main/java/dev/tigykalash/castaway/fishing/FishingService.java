package dev.tigykalash.castaway.fishing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import dev.tigykalash.castaway.progress.FishingProgress;
import dev.tigykalash.castaway.progress.FishingProgressService;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class FishingService {
    private static final Map<UUID, FishingSession> ACTIVE_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, FishingControls> CONTROLS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> LAST_CAUGHT_FISH = new ConcurrentHashMap<>();
    private static final FishingControls NO_INPUT = new FishingControls(false, false);

    private FishingService() {
    }

    /**
     * Checks the actual fluid surface in the player's line of sight.
     * Both client and server use this check before allowing a rod cast.
     */
    public static Optional<BlockPos> aimedWaterBlock(Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(32.0));
        BlockHitResult hit = player.level().clip(new ClipContext(
                start,
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                player
        ));

        if (hit.getType() == HitResult.Type.BLOCK
                && player.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            return Optional.of(hit.getBlockPos());
        }
        return Optional.empty();
    }

    public static boolean isAimingAtWater(Player player) {
        return aimedWaterBlock(player).isPresent();
    }

    public static String spot(ServerPlayer player) {
        Optional<BlockPos> target = aimedWaterBlock(player);
        if (target.isEmpty()) return "Наведи прицел на воду, чтобы определить рыболовную точку.";
        FishingSpot spot = FishingSpot.detect(player, target.get());
        FishingConditions conditions = FishingConditions.detect(player, target.get());
        return "Точка: " + spot.displayName() + ". " + spot.description()
                + " Предпочтительные виды: " + spot.preferredSpecies() + ". "
                + conditions.description();
    }

    public static boolean hasActiveSession(ServerPlayer player) {
        return ACTIVE_SESSIONS.containsKey(player.getUUID());
    }

    public static Optional<FishingSession.State> state(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        return session == null ? Optional.empty() : Optional.of(session.state());
    }

    public static String cast(ServerPlayer player) {
        UUID playerId = player.getUUID();
        FishingSession current = ACTIVE_SESSIONS.get(playerId);
        if (current != null) {
            return "У тебя уже есть активная рыбалка. Используй /castaway fish status.";
        }

        ItemStack baitStack = player.getOffhandItem();
        BaitKind bait = BaitKind.from(baitStack.getItem()).orElse(BaitKind.NONE);
        BlockPos waterPos = aimedWaterBlock(player).orElse(player.blockPosition());
        FishingSpot spot = FishingSpot.detect(player, waterPos);
        FishingConditions conditions = FishingConditions.detect(player, waterPos);
        Optional<FishProfile> selectedFish = FishCatalog.selectFor(
                player, LAST_CAUGHT_FISH.get(playerId), bait, spot, conditions, waterPos
        );
        if (selectedFish.isEmpty()) {
            return "В этом водоёме сейчас не находится подходящей рыбы.";
        }

        FishProfile fish = selectedFish.get();
        FishingProgress progress = FishingProgressService.get(player);
        int rawBiteDelay = ThreadLocalRandom.current().nextInt(100, 181);
        int biteDelay = Math.max(35, (int) Math.round(rawBiteDelay * Math.pow(0.88, progress.rodLevel())
                * bait.biteDelayMultiplier() * progress.equippedRod().biteDelayMultiplier()
                * spot.biteDelayMultiplier() * conditions.biteDelayMultiplier()));
        if (bait != BaitKind.NONE) baitStack.shrink(1);
        ACTIVE_SESSIONS.put(playerId, new FishingSession(fish, biteDelay));
        CONTROLS.put(playerId, NO_INPUT);

        return "Заброс в точке «" + spot.displayName() + "». "
                + conditions.description() + " Жди поклёвки.";
    }

    /**
     * Called when a player clicks the rod while a custom fishing session is active.
     * Returning null from the item event lets vanilla retrieve its visible bobber.
     */
    public static String cancelByRodUse(ServerPlayer player) {
        UUID playerId = player.getUUID();
        FishingSession removed = ACTIVE_SESSIONS.remove(playerId);
        CONTROLS.remove(playerId);
        return removed == null
                ? "Активной рыбалки нет."
                : "Ты вытащил леску. Забрось удочку ещё раз, чтобы начать новую рыбалку.";
    }

    /**
     * Receives the key state from the client. The server validates the held rod
     * and owns every change to the fishing session.
     */
    public static void updateControls(ServerPlayer player, boolean reeling, boolean slack) {
        UUID playerId = player.getUUID();
        if (!ACTIVE_SESSIONS.containsKey(playerId)) {
            return;
        }

        boolean holdingRod = player.getMainHandItem().is(Items.FISHING_ROD)
                || player.getOffhandItem().is(Items.FISHING_ROD);
        if (!holdingRod) {
            CONTROLS.put(playerId, NO_INPUT);
            return;
        }

        // Slack has priority if both controls are pressed.
        CONTROLS.put(playerId, new FishingControls(reeling && !slack, slack));
    }

    public static String status(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        return session == null
                ? "Сейчас ты не рыбачишь. Наведи удочку на воду и нажми ПКМ."
                : describe(session);
    }

    public static String pool(ServerPlayer player) {
        Optional<BlockPos> target = aimedWaterBlock(player);
        var available = target.map(pos -> FishCatalog.availableFor(player, pos))
                .orElseGet(() -> FishCatalog.availableFor(player));
        if (available.isEmpty()) {
            return "В этом водоёме сейчас нет подходящих рыб.";
        }

        String names = available.stream()
                .map(profile -> profile.displayName() + " (" + profile.rarity().name().toLowerCase(java.util.Locale.ROOT) + ")")
                .collect(java.util.stream.Collectors.joining(", "));

        String spotLabel = target.map(pos -> " Точка: " + FishingSpot.detect(player, pos).displayName()
                + ". " + FishingConditions.detect(player, pos).description()).orElse("");
        return "В этом месте доступно видов: " + available.size() + " — " + names + spotLabel;
    }

    public static String reel(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return "Сначала забрось удочку.";
        }
        if (session.state() == FishingSession.State.WAITING_FOR_BITE) {
            return "Пока нет поклёвки. Подожди немного.";
        }
        if (session.state() == FishingSession.State.HOOKED) {
            session.beginReeling();
        }
        if (session.state() != FishingSession.State.REELING) {
            return "Сейчас вываживание невозможно.";
        }

        for (int tick = 0; tick < 8; tick++) {
            double resistance = ThreadLocalRandom.current().nextDouble(0.25, 0.8);
            FishingSession.State state = session.applyReelInput(0.55, resistance);
            if (state != FishingSession.State.REELING) {
                break;
            }
        }

        return finishOrDescribe(player, session);
    }

    public static String easeLine(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null || session.state() != FishingSession.State.REELING) {
            return "Сначала нужна поклёвка и начатое вываживание.";
        }

        session.easeLine(16.0);
        return String.format(
                java.util.Locale.ROOT,
                "Ты ослабил леску. Натяжение теперь %.0f%%.",
                session.lineTension()
        );
    }

    public static String cancel(ServerPlayer player) {
        UUID playerId = player.getUUID();
        FishingSession removed = ACTIVE_SESSIONS.remove(playerId);
        CONTROLS.remove(playerId);
        discardFishingHook(player);

        return removed == null ? "Активной рыбалки нет." : "Ты завершил рыбалку.";
    }

    public static String sell(ServerPlayer player) {
        int fishCount = 0;
        int emeraldReward = 0;

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!(stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH))) {
                continue;
            }

            Component customName = stack.get(DataComponents.CUSTOM_NAME);
            if (customName == null) {
                continue;
            }

            Optional<FishCatalog.CaughtFish> caughtFish = FishCatalog.parseCatchName(customName.getString());
            if (caughtFish.isEmpty()) {
                continue;
            }

            int count = stack.getCount();
            fishCount += count;
            emeraldReward += count * caughtFish.get().sellPrice();
            stack.shrink(count);
        }

        if (fishCount == 0) {
            return "В инвентаре нет улова из Castaway Fishing.";
        }

        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.EMERALD, emeraldReward),
                Prediction.SERVER_ONLY
        );
        FishingProgressService.recordEarnings(player, emeraldReward);
        return "Продано рыб: " + fishCount + ". Получено изумрудов: " + emeraldReward + ".";
    }

    public static void tick(MinecraftServer server) {
        for (Map.Entry<UUID, FishingSession> entry : ACTIVE_SESSIONS.entrySet()) {
            UUID playerId = entry.getKey();
            FishingSession session = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);

            if (player == null) {
                ACTIVE_SESSIONS.remove(playerId);
                CONTROLS.remove(playerId);
                continue;
            }

            boolean holdingRod = player.getMainHandItem().is(Items.FISHING_ROD)
                    || player.getOffhandItem().is(Items.FISHING_ROD);
            if (!holdingRod) {
                ACTIVE_SESSIONS.remove(playerId);
                CONTROLS.remove(playerId);
                discardFishingHook(player);
                player.sendSystemMessage(Component.literal("Рыбалка завершена: нужна удочка в руке."));
                continue;
            }

            if (session.state() == FishingSession.State.WAITING_FOR_BITE) {
                if (session.tickWaitingForBite()) {
                    player.sendSystemMessage(Component.literal(
                            "Поклёвка! Удерживай R для вываживания. F ослабляет леску."
                    ));
                }
                if (server.getTickCount() % 5 == 0) {
                    sendActionBar(player, describe(session));
                }
                continue;
            }

            FishingControls controls = CONTROLS.getOrDefault(playerId, NO_INPUT);

            if (session.state() == FishingSession.State.HOOKED && controls.reeling()) {
                session.beginReeling();
            }

            if (session.state() == FishingSession.State.REELING) {
                if (controls.slack()) {
                    session.easeLine(0.9);
                } else if (controls.reeling()) {
                    double resistance = fishResistance(server.getTickCount(), playerId);
                    FishingProgress progress = FishingProgressService.get(player);
                    double reelPower = Math.min(1.0, (0.62 + progress.reelLevel() * 0.08)
                            * progress.equippedRod().reelPowerMultiplier()
                            * progress.equippedReel().reelPowerMultiplier()
                            * progress.equippedLine().reelPowerMultiplier());
                    double lineStrength = Math.max(0.45, Math.min(1.0,
                            (1.0 - progress.lineLevel() * 0.15)
                                    * progress.equippedRod().lineTensionMultiplier()
                                    * progress.equippedReel().lineTensionMultiplier()
                                    * progress.equippedLine().lineTensionMultiplier()));
                    session.applyReelInput(reelPower, resistance, lineStrength);
                }

                if (session.state() == FishingSession.State.LANDED
                        || session.state() == FishingSession.State.ESCAPED) {
                    String result = finishOrDescribe(player, session);
                    player.sendSystemMessage(Component.literal(result));
                    sendActionBar(player, result);
                    CONTROLS.remove(playerId);
                    continue;
                }
            }

            if (server.getTickCount() % 2 == 0) {
                sendActionBar(player, describe(session));
            }
        }
    }

    private static void sendActionBar(ServerPlayer player, String message) {
        player.connection.send(new ClientboundSetActionBarTextPacket(Component.literal(message)));
    }

    private static double fishResistance(int serverTick, UUID playerId) {
        // Smooth resistance pulses create calmer moments and short fish surges.
        double phase = (serverTick + (playerId.hashCode() & 0x7fffffff) % 97) / 11.0;
        return 0.48 + Math.sin(phase) * 0.34;
    }

    private static String progressBar(double value) {
        int filled = (int) Math.round(Math.max(0.0, Math.min(100.0, value)) / 10.0);
        return "#".repeat(filled) + "-".repeat(10 - filled);
    }

    private static String describe(FishingSession session) {
        return switch (session.state()) {
            case WAITING_FOR_BITE -> {
                int total = Math.max(1, session.initialBiteDelayTicks());
                double progress = 100.0 * (total - session.biteTicksRemaining()) / total;
                yield "Ожидание поклёвки [" + progressBar(progress) + "] "
                        + Math.max(0, (session.biteTicksRemaining() + 19) / 20) + " сек.";
            }
            case HOOKED -> "ПОКЛЁВКА! Удерживай R — подтягивать, F — ослаблять.";
            case REELING -> String.format(
                    java.util.Locale.ROOT,
                    "Леска [%s] %.0f%% | Утомление [%s] %.0f%% | R / F",
                    progressBar(session.lineTension()),
                    session.lineTension(),
                    progressBar(100.0 - session.fishStamina()),
                    100.0 - session.fishStamina()
            );
            case LANDED -> "Рыба у берега!";
            case ESCAPED -> "Рыба сорвалась.";
        };
    }

    private static String finishOrDescribe(ServerPlayer player, FishingSession session) {
        switch (session.state()) {
            case LANDED -> {
                ItemStack catchStack = FishCatalog.createCatchStack(session.fish(), session.catchWeightKg());
                player.getInventory().placeItemBackInInventory(catchStack, Prediction.SERVER_ONLY);
                FishingProgressService.recordCatch(player, session.fish(), session.catchWeightKg());
                LAST_CAUGHT_FISH.put(player.getUUID(), session.fish().id());
                ACTIVE_SESSIONS.remove(player.getUUID());
                CONTROLS.remove(player.getUUID());
                discardFishingHook(player);

                return String.format(
                        java.util.Locale.ROOT,
                        "Поймана %s (%.2f кг, %s). Продать: /castaway fish sell.",
                        session.fish().displayName(),
                        session.catchWeightKg(),
                        session.fish().rarity().name().toLowerCase(java.util.Locale.ROOT)
                );
            }
            case ESCAPED -> {
                ACTIVE_SESSIONS.remove(player.getUUID());
                CONTROLS.remove(player.getUUID());
                discardFishingHook(player);
                return "Рыба сорвалась! Попробуй чередовать подтягивание и ослабление лески.";
            }
            default -> {
                return describe(session);
            }
        }
    }

    private static void discardFishingHook(ServerPlayer player) {
        FishingHook hook = player.fishing;
        if (hook != null) {
            hook.discard();
            player.fishing = null;
        }
    }

    private record FishingControls(boolean reeling, boolean slack) {
    }
}
