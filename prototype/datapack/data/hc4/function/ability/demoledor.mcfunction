particle minecraft:large_smoke ~ ~1.3 ~ 0.5 0.7 0.5 0.01 4 normal @a[distance=..48]
execute unless entity @s[tag=hc4_blast] if score @s hc4.warn matches ..0 if entity @a[distance=..32,gamemode=survival] run function hc4:skill/demoledor_warn
