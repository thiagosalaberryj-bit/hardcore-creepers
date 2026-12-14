scoreboard players add #clock hc4.sys 1
execute if score #clock hc4.sys matches 5 run function hc4:tick/five
execute if score #clock hc4.sys matches 10 run function hc4:tick/five
execute if score #clock hc4.sys matches 15 run function hc4:tick/five
execute if score #clock hc4.sys matches 20 run function hc4:tick/five
execute if score #clock hc4.sys matches 20.. run function hc4:tick/second

scoreboard players add #tick5 hc4.sys 1
execute unless score #core hc4.sys matches 1 as @a at @s as @e[type=minecraft:creeper,tag=hc5_ready,tag=!hc4_blast,distance=..128,nbt={DeathTime:0s}] at @s unless score @s hc5.tick = #tick5 hc4.sys run function hc4:v5/fallback_tick
