scoreboard players add #epoch hc4.sys 1
execute as @a at @s run function hc4:scan/abilities
execute as @a[tag=hc4_measuring] run function hc4:lab/measure_tick

execute as @a[gamemode=survival] at @s run function hc4:v5/aura_player
