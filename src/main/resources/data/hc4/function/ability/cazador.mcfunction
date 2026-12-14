particle minecraft:angry_villager ~ ~0.8 ~ 0.3 0.45 0.3 0.01 2 normal @a[distance=..48]
execute unless entity @s[tag=hc4_blast] if score @s hc4.warn matches ..0 if entity @a[distance=..32,gamemode=survival] run function hc4:skill/cazador_burst
execute unless entity @s[tag=hc4_blast] if score @s hc4.cd matches ..0 run function hc4:skill/cazador with storage hc4:variant_profiles abilities.cazador
