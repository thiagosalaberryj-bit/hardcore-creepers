particle minecraft:dust{color:[1.0,0.8,0.05],scale:0.9} ~ ~0.8 ~ 0.3 0.45 0.3 0.01 3 normal @a[distance=..48]
execute if data entity @s active_effects[{id:"minecraft:slowness"}] run effect clear @s minecraft:slowness
