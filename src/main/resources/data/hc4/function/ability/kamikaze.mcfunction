particle minecraft:flame ~ ~0.8 ~ 0.3 0.6 0.3 0.01 4 normal @a[distance=..48]
execute unless entity @s[tag=hc4_blast] if score @s hc4.warn matches ..0 if entity @a[distance=..24,gamemode=survival] run function hc4:skill/kamikaze_warn
execute unless entity @s[tag=hc4_blast] if score @s hc4.cd matches ..0 run function hc4:skill/kamikaze with storage hc4:variant_profiles abilities.kamikaze
