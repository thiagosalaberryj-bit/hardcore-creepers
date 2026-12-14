execute if score @s hc5.heart matches 1.. run scoreboard players remove @s hc5.heart 5
execute unless entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,distance=..20] run scoreboard players set @s hc5.heart 0
execute if entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,distance=..20] run function hc4:v5/aura_active
