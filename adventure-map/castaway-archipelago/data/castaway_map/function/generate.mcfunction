tellraw @s {"text":"Castaway Archipelago: создаём расширенный архипелаг...","color":"gold"}
# Ocean field: 173 x 173 blocks (29,929 blocks per layer, below the fill limit).
fill ~-86 ~-8 ~-86 ~86 ~-8 ~86 minecraft:gravel
fill ~-86 ~-7 ~-86 ~86 ~-7 ~86 minecraft:water
fill ~-86 ~-6 ~-86 ~86 ~-6 ~86 minecraft:water
fill ~-86 ~-5 ~-86 ~86 ~-5 ~86 minecraft:water
fill ~-86 ~-4 ~-86 ~86 ~-4 ~86 minecraft:water
fill ~-86 ~-3 ~-86 ~86 ~-3 ~86 minecraft:water
fill ~-86 ~-2 ~-86 ~86 ~-2 ~86 minecraft:water
fill ~-86 ~-1 ~-86 ~86 ~-1 ~86 minecraft:water

# Fishing biomes around the islands.
fillbiome ~-15 ~-12 ~-15 ~15 ~12 ~15 minecraft:river
fillbiome ~-53 ~-12 ~-15 ~-23 ~12 ~15 minecraft:river
fillbiome ~23 ~-12 ~-15 ~53 ~12 ~15 minecraft:warm_ocean
fillbiome ~-15 ~-12 ~27 ~15 ~12 ~57 minecraft:deep_ocean
fillbiome ~-15 ~-12 ~-85 ~15 ~12 ~-55 minecraft:deep_ocean
fillbiome ~-82 ~-12 ~-61 ~-50 ~12 ~-29 minecraft:deep_ocean
fillbiome ~50 ~-12 ~-61 ~82 ~12 ~-29 minecraft:river

# Starting harbour and the first generation of island destinations.
execute positioned ~ ~ ~ run function castaway_map:build/harbor
execute positioned ~-38 ~ ~8 run function castaway_map:build/river_island
execute positioned ~38 ~ ~8 run function castaway_map:build/reef_island
execute positioned ~ ~ ~42 run function castaway_map:build/deepwatch
execute positioned ~ ~ ~-70 run function castaway_map:build/lighthouse
execute positioned ~-66 ~ ~-45 run function castaway_map:build/shipwreck_cove
execute positioned ~66 ~ ~-45 run function castaway_map:build/mangrove_delta

setworldspawn ~ ~ ~
spawnpoint @s ~ ~ ~
tellraw @s {"text":"Архипелаг готов: 7 островов, гавань, маяк, затонувший корабль и мангровая протока. Причалы отмечают места отправления.","color":"green"}
tellraw @s {"text":"Рыболовные зоны: /castaway fish spot. Лавка: /castaway shop. Контракты: /castaway quests.","color":"yellow"}
