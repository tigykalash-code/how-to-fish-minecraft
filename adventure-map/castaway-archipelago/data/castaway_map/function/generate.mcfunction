tellraw @s {"text":"Castaway Archipelago: создаём морской архипелаг и навигацию...","color":"gold"}
# Ocean field: 181 x 181 blocks (32,761 blocks per layer, below the 32,768 fill limit).
fill ~-90 ~-8 ~-90 ~90 ~-8 ~90 minecraft:gravel
fill ~-90 ~-7 ~-90 ~90 ~-7 ~90 minecraft:water
fill ~-90 ~-6 ~-90 ~90 ~-6 ~90 minecraft:water
fill ~-90 ~-5 ~-90 ~90 ~-5 ~90 minecraft:water
fill ~-90 ~-4 ~-90 ~90 ~-4 ~90 minecraft:water
fill ~-90 ~-3 ~-90 ~90 ~-3 ~90 minecraft:water
fill ~-90 ~-2 ~-90 ~90 ~-2 ~90 minecraft:water
fill ~-90 ~-1 ~-90 ~90 ~-1 ~90 minecraft:water

# Fishing biomes around the islands.
fillbiome ~-15 ~-12 ~-15 ~15 ~12 ~15 minecraft:river
fillbiome ~-53 ~-12 ~-15 ~-23 ~12 ~15 minecraft:river
fillbiome ~23 ~-12 ~-15 ~53 ~12 ~15 minecraft:warm_ocean
fillbiome ~-15 ~-12 ~27 ~15 ~12 ~57 minecraft:deep_ocean
fillbiome ~-15 ~-12 ~-85 ~15 ~12 ~-55 minecraft:deep_ocean
fillbiome ~-82 ~-12 ~-61 ~-50 ~12 ~-29 minecraft:deep_ocean
fillbiome ~50 ~-12 ~-61 ~82 ~12 ~-29 minecraft:river

# Build all seven islands.
execute positioned ~ ~ ~ run function castaway_map:build/harbor
execute positioned ~-38 ~ ~8 run function castaway_map:build/river_island
execute positioned ~38 ~ ~8 run function castaway_map:build/reef_island
execute positioned ~ ~ ~42 run function castaway_map:build/deepwatch
execute positioned ~ ~ ~-70 run function castaway_map:build/lighthouse
execute positioned ~-66 ~ ~-45 run function castaway_map:build/shipwreck_cove
execute positioned ~66 ~ ~-45 run function castaway_map:build/mangrove_delta

# Spawn usable boats and visible navigation buoys between every island.
execute positioned ~ ~ ~ run function castaway_map:build/route_network

setworldspawn ~ ~ ~
spawnpoint @s ~ ~ ~
tellraw @s {"text":"Архипелаг готов: 7 островов, лодки на причалах и навигационные буи между островами.","color":"green"}
tellraw @s {"text":"Карта маршрутов: /castaway map. Рыбалка: /castaway fish spot. Лавка: /castaway shop. Контракты: /castaway quests.","color":"yellow"}
