scoreboard players set #tier hc4.sys 0
execute if entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,nbt={DeathTime:0s},sort=nearest,limit=1,distance=..20] run scoreboard players set #tier hc4.sys 1
execute if entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,nbt={DeathTime:0s},sort=nearest,limit=1,distance=..15] run scoreboard players set #tier hc4.sys 2
execute if entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,nbt={DeathTime:0s},sort=nearest,limit=1,distance=..10] run scoreboard players set #tier hc4.sys 3
execute if entity @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,nbt={DeathTime:0s},sort=nearest,limit=1,distance=..6] run scoreboard players set #tier hc4.sys 4
execute if score #tier hc4.sys matches 1 run effect give @s minecraft:slowness 1 0 true
execute if score #tier hc4.sys matches 2 run effect give @s minecraft:slowness 1 1 true
execute if score #tier hc4.sys matches 3 run effect give @s minecraft:slowness 1 2 true
execute if score #tier hc4.sys matches 4 run effect give @s minecraft:slowness 1 3 true
execute if score #tier hc4.sys matches 1 if score @s hc5.heart matches 41.. run scoreboard players set @s hc5.heart 40
execute if score #tier hc4.sys matches 2 if score @s hc5.heart matches 31.. run scoreboard players set @s hc5.heart 30
execute if score #tier hc4.sys matches 3 if score @s hc5.heart matches 21.. run scoreboard players set @s hc5.heart 20
execute if score #tier hc4.sys matches 4 if score @s hc5.heart matches 11.. run scoreboard players set @s hc5.heart 10
execute unless score @s hc5.heart matches 1.. run function hc4:v5/heartbeat
