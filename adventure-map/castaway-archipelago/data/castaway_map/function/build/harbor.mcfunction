# Main island: safe starting harbour, supply market and contract board.
fill ~-13 ~-6 ~-13 ~13 ~-6 ~13 minecraft:stone
fill ~-14 ~-5 ~-14 ~14 ~-5 ~14 minecraft:stone
fill ~-12 ~-4 ~-12 ~12 ~-4 ~12 minecraft:dirt
fill ~-10 ~-3 ~-10 ~10 ~-3 ~10 minecraft:dirt
fill ~-9 ~-2 ~-9 ~9 ~-2 ~9 minecraft:dirt
fill ~-10 ~-1 ~-10 ~10 ~-1 ~10 minecraft:sand
fill ~-7 ~-1 ~-7 ~7 ~-1 ~7 minecraft:grass_block
fill ~-8 ~0 ~-8 ~-2 ~3 ~-2 minecraft:spruce_planks
fill ~-7 ~1 ~-7 ~-3 ~2 ~-3 minecraft:air
fill ~-9 ~4 ~-9 ~-1 ~4 ~-1 minecraft:spruce_planks
fill ~-5 ~0 ~-2 ~-4 ~1 ~-2 minecraft:air
setblock ~-8 ~2 ~-5 minecraft:glass_pane
setblock ~-2 ~2 ~-5 minecraft:glass_pane
setblock ~-5 ~0 ~-6 minecraft:crafting_table
setblock ~-3 ~0 ~-6 minecraft:barrel
setblock ~-7 ~0 ~-3 minecraft:lantern
fill ~4 ~0 ~4 ~4 ~5 ~4 minecraft:oak_log
fill ~2 ~4 ~2 ~6 ~6 ~6 minecraft:oak_leaves
fill ~3 ~6 ~3 ~5 ~7 ~5 minecraft:oak_leaves
fill ~10 ~-1 ~-2 ~25 ~-1 ~2 minecraft:oak_planks
fill ~10 ~0 ~-2 ~10 ~0 ~2 minecraft:oak_fence
fill ~25 ~0 ~-2 ~25 ~0 ~2 minecraft:oak_fence
fill ~10 ~0 ~-2 ~25 ~0 ~-2 minecraft:oak_fence
fill ~10 ~0 ~2 ~25 ~0 ~2 minecraft:oak_fence
setblock ~13 ~0 ~0 minecraft:barrel
setblock ~18 ~0 ~0 minecraft:chest
setblock ~23 ~0 ~0 minecraft:lantern
setblock ~7 ~-1 ~-4 minecraft:campfire
setblock ~-10 ~-1 ~5 minecraft:hay_block

# Covered supply stall. Workstations and storage are interactive vanilla blocks.
fill ~2 ~0 ~-8 ~8 ~0 ~-2 minecraft:spruce_planks
fill ~2 ~1 ~-8 ~2 ~3 ~-8 minecraft:spruce_log
fill ~8 ~1 ~-8 ~8 ~3 ~-8 minecraft:spruce_log
fill ~2 ~1 ~-2 ~2 ~3 ~-2 minecraft:spruce_log
fill ~8 ~1 ~-2 ~8 ~3 ~-2 minecraft:spruce_log
fill ~1 ~4 ~-9 ~9 ~4 ~-1 minecraft:spruce_planks
setblock ~4 ~1 ~-6 minecraft:barrel
setblock ~6 ~1 ~-6 minecraft:smoker
setblock ~7 ~1 ~-4 minecraft:lectern
setblock ~2 ~4 ~-8 minecraft:lantern
setblock ~8 ~4 ~-2 minecraft:lantern

# Contract board landmark beside the central path.
fill ~-9 ~0 ~7 ~-3 ~0 ~7 minecraft:dark_oak_planks
fill ~-9 ~1 ~7 ~-9 ~3 ~7 minecraft:dark_oak_fence
fill ~-3 ~1 ~7 ~-3 ~3 ~7 minecraft:dark_oak_fence
fill ~-8 ~3 ~7 ~-4 ~3 ~7 minecraft:dark_oak_fence
setblock ~-7 ~1 ~7 minecraft:lectern
setblock ~-5 ~1 ~7 minecraft:bell

# Re-create the protected harbour merchant on map regeneration.
kill @e[type=minecraft:villager,tag=castaway_map_trader,distance=..16]
summon minecraft:villager ~5 ~1 ~-5 {VillagerData:{type:"minecraft:plains",profession:"minecraft:fisherman",level:5},Offers:{Recipes:[{buy:{id:"minecraft:emerald",count:3},sell:{id:"minecraft:wheat_seeds",count:8},maxUses:2147483647,rewardExp:0b,priceMultiplier:0.0f},{buy:{id:"minecraft:emerald",count:5},sell:{id:"minecraft:glow_berries",count:4},maxUses:2147483647,rewardExp:0b,priceMultiplier:0.0f},{buy:{id:"minecraft:emerald",count:3},sell:{id:"minecraft:kelp",count:8},maxUses:2147483647,rewardExp:0b,priceMultiplier:0.0f}]},NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:{text:"Harbour Trader",color:"gold"},CustomNameVisible:1b,Tags:["castaway_map_trader"]}
