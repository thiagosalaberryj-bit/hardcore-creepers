execute at @s as @e[type=minecraft:creeper,tag=hc4_test,distance=..128] run data merge entity @s {DeathLootTable:"minecraft:empty"}
execute at @s run kill @e[type=minecraft:creeper,tag=hc4_test,distance=..128]
execute at @s run kill @e[type=minecraft:area_effect_cloud,tag=hc4_cloud,distance=..128]
tag @s remove hc4_measuring
tellraw @s {"text":"Entidades de prueba cercanas retiradas.","color":"green"}
