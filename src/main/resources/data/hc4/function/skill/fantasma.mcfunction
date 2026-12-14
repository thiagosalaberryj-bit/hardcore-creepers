$execute unless entity @a[gamemode=survival,distance=..$(range)] run return 0
$execute if data storage hc4:variant_profiles abilities.fantasma.darkness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:darkness $(darknessSeconds) $(darknessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.fantasma.blindness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:blindness $(blindnessSeconds) $(blindnessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.fantasma.slowness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:slowness $(slownessSeconds) $(slownessAmplifier) true
$scoreboard players set @s hc4.cd $(cooldown)
