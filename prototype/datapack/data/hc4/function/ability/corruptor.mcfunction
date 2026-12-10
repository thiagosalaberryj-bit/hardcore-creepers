particle minecraft:dust{color:[0.58,0.08,0.7],scale:0.9} ~ ~0.8 ~ 0.3 0.45 0.3 0.01 3 normal @a[distance=..48]
execute if data entity @s active_effects[{id:"minecraft:poison"}] run effect clear @s minecraft:poison
