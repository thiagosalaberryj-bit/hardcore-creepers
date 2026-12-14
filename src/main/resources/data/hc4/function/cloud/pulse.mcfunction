scoreboard players operation @s hc4.stamp = #epoch hc4.sys
particle minecraft:dust{color:[0.5,0.06,0.65],scale:1.1} ~ ~0.5 ~ 3 0.6 3 0.01 35 normal @a[distance=..48]
$execute if data storage hc4:variant_profiles abilities.corruptor.slowness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:slowness $(slownessSeconds) $(slownessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.corruptor.weakness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:weakness $(weaknessSeconds) $(weaknessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.corruptor.hunger run effect give @a[gamemode=survival,distance=..$(range)] minecraft:hunger $(hungerSeconds) $(hungerAmplifier) true
$execute if data storage hc4:variant_profiles abilities.corruptor.nausea run effect give @a[gamemode=survival,distance=..$(range)] minecraft:nausea $(nauseaSeconds) $(nauseaAmplifier) true
$execute if data storage hc4:variant_profiles abilities.corruptor.wither run effect give @a[gamemode=survival,distance=..$(range)] minecraft:wither $(witherSeconds) $(witherAmplifier) true
