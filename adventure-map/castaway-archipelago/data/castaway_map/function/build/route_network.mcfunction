# Rebuild only our own dock boats when this map is generated again.
kill @e[tag=castaway_route_boat]

# Wooden boats are placed in the water just beyond each dock.
summon minecraft:oak_boat ~28 ~-1 ~0 {CustomName:{text:"Harbour Skiff",color:"gold"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_harbour"]}
summon minecraft:birch_boat ~-17 ~-1 ~8 {CustomName:{text:"Riverwood Skiff",color:"green"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_riverwood"]}
summon minecraft:jungle_boat ~17 ~-1 ~8 {CustomName:{text:"Coral Shelf Skiff",color:"aqua"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_coral"]}
summon minecraft:spruce_boat ~20 ~-1 ~42 {CustomName:{text:"Deepwatch Skiff",color:"dark_aqua"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_deepwatch"]}
summon minecraft:oak_boat ~25 ~-1 ~-70 {CustomName:{text:"Lighthouse Skiff",color:"red"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_lighthouse"]}
summon minecraft:dark_oak_boat ~-86 ~-1 ~-45 {CustomName:{text:"Wreck Cove Skiff",color:"light_purple"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_wreck"]}
summon minecraft:mangrove_boat ~89 ~-1 ~-45 {CustomName:{text:"Mangrove Skiff",color:"green"},CustomNameVisible:1b,Tags:["castaway_route_boat","castaway_dock_mangrove"]}

# Navigation buoys: sea lantern at waterline, iron-bar mast, colored cap and lantern.
# Harbour -> Riverwood (green route).
setblock ~-12 ~-1 ~3 minecraft:sea_lantern
fill ~-12 ~0 ~3 ~-12 ~1 ~3 minecraft:iron_bars
setblock ~-12 ~2 ~3 minecraft:lime_wool
setblock ~-12 ~3 ~3 minecraft:lantern
setblock ~-24 ~-1 ~5 minecraft:sea_lantern
fill ~-24 ~0 ~5 ~-24 ~1 ~5 minecraft:iron_bars
setblock ~-24 ~2 ~5 minecraft:lime_wool
setblock ~-24 ~3 ~5 minecraft:lantern

# Harbour -> Coral Shelf (cyan route).
setblock ~12 ~-1 ~3 minecraft:sea_lantern
fill ~12 ~0 ~3 ~12 ~1 ~3 minecraft:iron_bars
setblock ~12 ~2 ~3 minecraft:light_blue_wool
setblock ~12 ~3 ~3 minecraft:lantern
setblock ~24 ~-1 ~5 minecraft:sea_lantern
fill ~24 ~0 ~5 ~24 ~1 ~5 minecraft:iron_bars
setblock ~24 ~2 ~5 minecraft:light_blue_wool
setblock ~24 ~3 ~5 minecraft:lantern

# Harbour -> Deepwatch (blue route).
setblock ~0 ~-1 ~14 minecraft:sea_lantern
fill ~0 ~0 ~14 ~0 ~1 ~14 minecraft:iron_bars
setblock ~0 ~2 ~14 minecraft:blue_wool
setblock ~0 ~3 ~14 minecraft:lantern
setblock ~0 ~-1 ~28 minecraft:sea_lantern
fill ~0 ~0 ~28 ~0 ~1 ~28 minecraft:iron_bars
setblock ~0 ~2 ~28 minecraft:blue_wool
setblock ~0 ~3 ~28 minecraft:lantern

# Harbour -> Lighthouse Isle (red route).
setblock ~0 ~-1 ~-18 minecraft:sea_lantern
fill ~0 ~0 ~-18 ~0 ~1 ~-18 minecraft:iron_bars
setblock ~0 ~2 ~-18 minecraft:red_wool
setblock ~0 ~3 ~-18 minecraft:lantern
setblock ~0 ~-1 ~-38 minecraft:sea_lantern
fill ~0 ~0 ~-38 ~0 ~1 ~-38 minecraft:iron_bars
setblock ~0 ~2 ~-38 minecraft:red_wool
setblock ~0 ~3 ~-38 minecraft:lantern
setblock ~0 ~-1 ~-54 minecraft:sea_lantern
fill ~0 ~0 ~-54 ~0 ~1 ~-54 minecraft:iron_bars
setblock ~0 ~2 ~-54 minecraft:red_wool
setblock ~0 ~3 ~-54 minecraft:lantern

# Harbour -> Shipwreck Cove (purple route).
setblock ~-18 ~-1 ~-12 minecraft:sea_lantern
fill ~-18 ~0 ~-12 ~-18 ~1 ~-12 minecraft:iron_bars
setblock ~-18 ~2 ~-12 minecraft:purple_wool
setblock ~-18 ~3 ~-12 minecraft:lantern
setblock ~-36 ~-1 ~-24 minecraft:sea_lantern
fill ~-36 ~0 ~-24 ~-36 ~1 ~-24 minecraft:iron_bars
setblock ~-36 ~2 ~-24 minecraft:purple_wool
setblock ~-36 ~3 ~-24 minecraft:lantern
setblock ~-50 ~-1 ~-34 minecraft:sea_lantern
fill ~-50 ~0 ~-34 ~-50 ~1 ~-34 minecraft:iron_bars
setblock ~-50 ~2 ~-34 minecraft:purple_wool
setblock ~-50 ~3 ~-34 minecraft:lantern

# Harbour -> Mangrove Delta (lime route).
setblock ~18 ~-1 ~-12 minecraft:sea_lantern
fill ~18 ~0 ~-12 ~18 ~1 ~-12 minecraft:iron_bars
setblock ~18 ~2 ~-12 minecraft:lime_wool
setblock ~18 ~3 ~-12 minecraft:lantern
setblock ~36 ~-1 ~-24 minecraft:sea_lantern
fill ~36 ~0 ~-24 ~36 ~1 ~-24 minecraft:iron_bars
setblock ~36 ~2 ~-24 minecraft:lime_wool
setblock ~36 ~3 ~-24 minecraft:lantern
setblock ~50 ~-1 ~-34 minecraft:sea_lantern
fill ~50 ~0 ~-34 ~50 ~1 ~-34 minecraft:iron_bars
setblock ~50 ~2 ~-34 minecraft:lime_wool
setblock ~50 ~3 ~-34 minecraft:lantern
