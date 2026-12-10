scoreboard players set #clock hc4.sys 0
function hc4:prob/update_difficulty
execute if score #enabled hc4.sys matches 1 as @a at @s run function hc4:scan/natural
execute as @a at @s run function hc4:scan/gear
execute if score #profile_revision hc4.sys matches 1.. as @a at @s as @e[type=minecraft:creeper,tag=hc4_managed,tag=hc5_ready,distance=..128,nbt={DeathTime:0s,ignited:0b}] unless score @s hc5.profile = #profile_revision hc4.sys run function hc4:profile/refresh
