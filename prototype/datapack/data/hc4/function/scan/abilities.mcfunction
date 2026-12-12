execute as @e[type=minecraft:creeper,tag=hc4_special,tag=!hc4_blast,distance=..128,nbt={DeathTime:0s}] at @s unless score @s hc4.stamp = #epoch hc4.sys run function hc4:ability/tick
execute as @e[type=minecraft:area_effect_cloud,distance=..128,tag=!hc4_cloud] at @s run function hc4:cloud/detect
execute if score #clock hc4.sys matches 20 as @e[type=minecraft:area_effect_cloud,distance=..128,tag=hc4_cloud] at @s unless score @s hc4.stamp = #epoch hc4.sys run function hc4:cloud/pulse with storage hc4:variant_profiles abilities.corruptor
