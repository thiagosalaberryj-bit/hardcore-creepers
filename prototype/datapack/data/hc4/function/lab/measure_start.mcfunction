scoreboard players set @s hc4.damage 0
scoreboard players set @s hc4.deaths 0
execute store result score @s hc4.before run data get entity @s Health 10
scoreboard players set @s hc4.cd 0
tag @s add hc4_measuring
tellraw @s {"text":"Medicion iniciada. No te muevas, no bloquees y no uses curacion. Resultado en 5 segundos (100 ticks).","color":"gold"}
