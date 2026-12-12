$execute unless entity @a[gamemode=survival,distance=..$(range)] run return 0
$execute if data storage hc4:variant_profiles abilities.emboscador.slowness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:slowness $(slownessSeconds) $(slownessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.emboscador.blindness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:blindness $(blindnessSeconds) $(blindnessAmplifier) true
$execute if data storage hc4:variant_profiles abilities.emboscador.poison run effect give @a[gamemode=survival,distance=..$(range)] minecraft:poison $(poisonSeconds) $(poisonAmplifier) true
playsound minecraft:entity.spider.ambient hostile @a[distance=..12,gamemode=survival] ~ ~ ~ 0.7 0.8
$scoreboard players set @s hc4.cd $(cooldown)
