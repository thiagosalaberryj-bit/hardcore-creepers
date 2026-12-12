particle minecraft:dust{color:[0.1,0.5,0.12],scale:0.9} ~ ~0.8 ~ 0.3 0.45 0.3 0.01 3 normal @a[distance=..48]
execute unless entity @s[tag=hc4_blast] if score @s hc4.cd matches ..0 run function hc4:skill/emboscador with storage hc4:variant_profiles abilities.emboscador
