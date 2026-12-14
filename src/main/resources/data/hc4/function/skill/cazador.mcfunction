$execute unless entity @a[gamemode=survival,distance=..$(range)] run return 0
$execute if data storage hc4:variant_profiles abilities.cazador.weakness run effect give @a[gamemode=survival,distance=..$(range)] minecraft:weakness $(weaknessSeconds) $(weaknessAmplifier) true
$scoreboard players set @s hc4.cd $(cooldown)
