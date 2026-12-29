tellraw @s {"text":"Castaway Archipelago: создаём гавань и три рыболовных острова...","color":"gold"}
fill ~-72 ~-8 ~-72 ~72 ~-8 ~72 minecraft:gravel
fill ~-72 ~-7 ~-72 ~72 ~-7 ~72 minecraft:water
fill ~-72 ~-6 ~-72 ~72 ~-6 ~72 minecraft:water
fill ~-72 ~-5 ~-72 ~72 ~-5 ~72 minecraft:water
fill ~-72 ~-4 ~-72 ~72 ~-4 ~72 minecraft:water
fill ~-72 ~-3 ~-72 ~72 ~-3 ~72 minecraft:water
fill ~-72 ~-2 ~-72 ~72 ~-2 ~72 minecraft:water
fill ~-72 ~-1 ~-72 ~72 ~-1 ~72 minecraft:water
fillbiome ~-15 ~-12 ~-15 ~15 ~12 ~15 minecraft:river
fillbiome ~-53 ~-12 ~-15 ~-23 ~12 ~15 minecraft:river
fillbiome ~23 ~-12 ~-15 ~53 ~12 ~15 minecraft:warm_ocean
fillbiome ~-15 ~-12 ~27 ~15 ~12 ~57 minecraft:deep_ocean
execute positioned ~ ~ ~ run function castaway_map:build/harbor
execute positioned ~-38 ~ ~8 run function castaway_map:build/river_island
execute positioned ~38 ~ ~8 run function castaway_map:build/reef_island
execute positioned ~ ~ ~42 run function castaway_map:build/deepwatch
setworldspawn ~ ~ ~
spawnpoint @s ~ ~ ~
tellraw @s {"text":"Архипелаг готов! Проверь зоны командой /castaway fish spot. Лавка: /castaway shop.","color":"green"}
